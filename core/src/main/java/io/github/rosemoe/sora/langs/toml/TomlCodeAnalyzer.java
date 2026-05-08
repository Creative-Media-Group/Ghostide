package io.github.rosemoe.sora.langs.toml;

import android.util.Log;

import io.github.rosemoe.sora.langs.internal.Identifiers;
import io.github.rosemoe.sora.widget.CodeEditor;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CodePointCharStream;
import org.antlr.v4.runtime.Token;

import java.io.IOException;
import java.io.StringReader;
import java.util.Stack;

import io.github.rosemoe.sora.data.BlockLine;
import io.github.rosemoe.sora.data.RainbowBracketHelper;
import io.github.rosemoe.sora.interfaces.CodeAnalyzer;
import io.github.rosemoe.sora.text.TextAnalyzeResult;
import io.github.rosemoe.sora.text.TextAnalyzer;
import io.github.rosemoe.sora.text.TextStyle;
import io.github.rosemoe.sora.widget.EditorColorScheme;

public class TomlCodeAnalyzer implements CodeAnalyzer {
  private CodeEditor editor;
  private RainbowBracketHelper br;

  public TomlCodeAnalyzer(CodeEditor editor) {
    this.editor = editor;
  }

  @Override
  public void analyze(
      CharSequence content,
      TextAnalyzeResult result,
      TextAnalyzer.AnalyzeThread.Delegate delegate) {
    try {
      br = new RainbowBracketHelper(content);
      CodePointCharStream stream = CharStreams.fromReader(new StringReader(content.toString()));
      TomlLexer lexer = new TomlLexer(stream);
      Token token, preToken = null;
      boolean first = true;
      var ind = new Identifiers();
      ind.begin();
      Stack<BlockLine> stack = new Stack<>();
      int type, previous = -1;
      int lastLine = 1;
      int line, column;
      var prevIsTableHeader = false;

      while (delegate.shouldAnalyze()) {
        token = lexer.nextToken();
        if (token == null) break;
        if (token.getType() == TomlLexer.EOF) {
          lastLine = token.getLine() - 1;
          break;
        }
        line = token.getLine() - 1;
        type = token.getType();
        column = token.getCharPositionInLine();

        switch (type) {
          case TomlLexer.WS:
          case TomlLexer.NL:
            if (first) {
              result.addNormalIfNull();
            }
            break;

            // براکت‌های بسته - Rainbow
          case TomlLexer.R_BRACKET:
          case TomlLexer.DOUBLE_R_BRACKET:
          case TomlLexer.R_BRACE:
            br.handleCloseBracket(result, line, column, EditorColorScheme.htmlblockhash);
            prevIsTableHeader = false;
            break;

            // براکت‌های باز - Rainbow
          case TomlLexer.L_BRACKET:
          case TomlLexer.L_BRACE:
            br.handleOpenBracket(result, line, column, EditorColorScheme.htmlblockhash);
            if (type == TomlLexer.L_BRACKET) {
              prevIsTableHeader = true;
            }
            break;

          case TomlLexer.DOUBLE_L_BRACKET:
            br.handleCustom(result, line, column, EditorColorScheme.htmlblockhash);
            result.addIfNeeded(
                line,
                column,
                TextStyle.makeStyle(EditorColorScheme.htmlblockhash, 0, true, false, false));
            prevIsTableHeader = true;
            break;

            // جداکننده‌ها و عملگرها
          case TomlLexer.EQUALS:
          case TomlLexer.DOT:
          case TomlLexer.COMMA:
            br.handleCustom(result, line, column, EditorColorScheme.htmlsymbol);
            break;

            // کامنت
          case TomlLexer.COMMENT:
            prevIsTableHeader = false;
            result.addIfNeeded(
                line,
                column,
                TextStyle.makeStyle(EditorColorScheme.COMMENT, 0, false, true, false));
            break;

            // کلید بدون کوتیشن - context-aware
          case TomlLexer.UNQUOTED_KEY:
            {
              int mycolor = EditorColorScheme.TEXT_NORMAL;
              ind.addIdentifier(token.getText());
              if (prevIsTableHeader) {
                mycolor = EditorColorScheme.javatype;
                prevIsTableHeader = false;
              }
              else if (previous == TomlLexer.EQUALS) {
                mycolor = EditorColorScheme.jsfun;
              }
              else if (previous == TomlLexer.COMMA || previous == TomlLexer.L_BRACE) {
                mycolor = EditorColorScheme.javafield;
              }
              else {
                mycolor = EditorColorScheme.javakeywordoprator;
              }

              result.addIfNeeded(line, column, TextStyle.makeStyle(mycolor, 0, true, false, false));
              break;
            }

            // رشته‌ها و مقادیر
          case TomlLexer.BASIC_STRING:
          case TomlLexer.LITERAL_STRING:
          case TomlLexer.ML_BASIC_STRING:
          case TomlLexer.ML_LITERAL_STRING:
            result.addIfNeeded(line, column, EditorColorScheme.javastring);
            break;

            // بولین
          case TomlLexer.BOOLEAN:
            result.addIfNeeded(
                line,
                column,
                TextStyle.makeStyle(EditorColorScheme.jsoprator, 0, true, false, false));
            break;

            // اعداد
          case TomlLexer.FLOAT:
          case TomlLexer.INF:
          case TomlLexer.NAN:
          case TomlLexer.DEC_INT:
          case TomlLexer.HEX_INT:
          case TomlLexer.OCT_INT:
          case TomlLexer.BIN_INT:
            result.addIfNeeded(
                line,
                column,
                TextStyle.makeStyle(EditorColorScheme.javaoprator, 0, true, false, false));
            break;

            // تاریخ و زمان
          case TomlLexer.OFFSET_DATE_TIME:
          case TomlLexer.LOCAL_DATE_TIME:
          case TomlLexer.LOCAL_DATE:
          case TomlLexer.LOCAL_TIME:
            result.addIfNeeded(
                line,
                column,
                TextStyle.makeStyle(EditorColorScheme.javafun, 0, true, false, false));
            break;

          default:
            result.addIfNeeded(line, column, EditorColorScheme.TEXT_NORMAL);
            prevIsTableHeader = false;
            break;
        }

        if (type != TomlLexer.WS && type != TomlLexer.NL) {
          previous = type;
        }
        preToken = token;
        first = false;
      }
      var error = new BasicSyntaxTomlAnalyzer(editor);
      error.analyze(content, result, delegate);
      result.setExtra(ind);
      result.determine(lastLine);
      ind.finish();

    } catch (IOException e) {
      e.printStackTrace();
      Log.e("TOML", e.getMessage());
    }
  }
}
