package io.github.rosemoe.sora.langs.scala;

import android.util.Log;

import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.commentRule.BetterCommentHelper;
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
import ir.ninjacoder.ghostide.core.utils.ObjectUtils;

public class ScalaCodeAnalyzer implements CodeAnalyzer {
  private BasicSyntaxScalaAnalyzer basicAnalyzer;
  private RainbowBracketHelper rainbowBracketHelper;
  private CodeEditor editor;
  private BetterCommentHelper commentCompat;

  public ScalaCodeAnalyzer(CodeEditor editor) {
    this.editor = editor;
    commentCompat = new BetterCommentHelper();
  }

  @Override
  public void analyze(
      CharSequence content,
      TextAnalyzeResult result,
      TextAnalyzer.AnalyzeThread.Delegate delegate) {
    try {
      basicAnalyzer = new BasicSyntaxScalaAnalyzer(editor);
      rainbowBracketHelper = new RainbowBracketHelper(content);
      CodePointCharStream stream = CharStreams.fromReader(new StringReader(content.toString()));
      ScalaLexer lexer = new ScalaLexer(stream);
      var classNamePrevious = false;
      Token token, preToken = null;
      ScalaAutoComplete autoComplete = new ScalaAutoComplete();
      autoComplete.setKeywords(ScalaLanguage.keywords);
      ScalaAutoComplete.Identifiers identifiers = new ScalaAutoComplete.Identifiers();
      identifiers.begin();
      boolean first = true;
      Stack<BlockLine> stack = new Stack<>();
      int type, previous = -1;
      int lastLine = 1;
      int line, column;

      while (delegate.shouldAnalyze()) {
        token = lexer.nextToken();
        if (token == null) break;
        if (token.getType() == ScalaLexer.EOF) {
          lastLine = token.getLine() - 1;
          break;
        }
        line = token.getLine() - 1;
        type = token.getType();
        column = token.getCharPositionInLine();

        switch (type) {
          case ScalaLexer.WS:
          case ScalaLexer.NEWLINE:
            if (first) {
              result.addNormalIfNull();
            }
            break;

          case ScalaLexer.Paren:
            {
              String tokenText = token.getText();
              if (tokenText.equals(")") || tokenText.equals("]") || tokenText.equals("}")) {
                rainbowBracketHelper.handleCloseBracket(
                    result, line, column, EditorColorScheme.htmlblockhash);
              } else if (tokenText.equals("(") || tokenText.equals("[") || tokenText.equals("{")) {
                rainbowBracketHelper.handleOpenBracket(
                    result, line, column, EditorColorScheme.htmlblockhash);
              }
              break;
            }

          case ScalaLexer.Delim:
            {
              String delimText = token.getText();
              if (delimText.equals(",") || delimText.equals(";")) {
                result.addIfNeeded(line, column, EditorColorScheme.OPERATOR);
              } else if (delimText.equals(".")) {
                result.addIfNeeded(
                    line,
                    column,
                    TextStyle.makeStyle(
                        EditorColorScheme.AUTO_COMP_PANEL_CORNER, 0, true, false, false));
                if (previous == ScalaLexer.Id) {
                  result.addIfNeeded(line, column + 1, EditorColorScheme.javafield);
                }
              }
              break;
            }

            // Operators
          case ScalaLexer.T__8: // =>
            result.addIfNeeded(line, column, EditorColorScheme.OPERATOR);
            break;
          case ScalaLexer.T__0: // -
          case ScalaLexer.T__35: // +
          case ScalaLexer.T__36: // ~
          case ScalaLexer.T__37: // !
          case ScalaLexer.T__33: // =
          case ScalaLexer.T__42: // |
          case ScalaLexer.T__43: // @
            result.addIfNeeded(line, column, EditorColorScheme.OPERATOR);
            break;

            // Arrows and comparisons
          case ScalaLexer.T__40: // <-
          case ScalaLexer.T__44: // >:
          case ScalaLexer.T__45: // <:
          case ScalaLexer.T__46: // <%
            result.addIfNeeded(
                line, column, TextStyle.makeStyle(EditorColorScheme.jsattr, 0, true, false, false));
            break;

            // Comments
          case ScalaLexer.COMMENT:
          case ScalaLexer.LINE_COMMENT:
           commentCompat.processCommentBlock(result,line,column,token.getText());
            classNamePrevious = false;
            result.addIfNeeded(
                line,
                column,
                TextStyle.makeStyle(EditorColorScheme.COMMENT, 0, false, true, false));
            break;

            // Keywords - modifiers
          case ScalaLexer.T__15: // val
          case ScalaLexer.T__47: // var
          case ScalaLexer.T__55: // def
          case ScalaLexer.T__56: // class
          case ScalaLexer.T__57: // object
          case ScalaLexer.T__58: // trait
          case ScalaLexer.T__14: // type
          case ScalaLexer.T__48: // override
          case ScalaLexer.T__49: // abstract
          case ScalaLexer.T__50: // final
          case ScalaLexer.T__51: // sealed
          case ScalaLexer.T__21: // implicit
          case ScalaLexer.T__39: // lazy
          case ScalaLexer.T__52: // private
          case ScalaLexer.T__53: // protected
          case ScalaLexer.T__59: // extends
          case ScalaLexer.T__16: // with
          case ScalaLexer.T__11: // forSome
          case ScalaLexer.T__60: // package
          case ScalaLexer.T__54: // import
          case ScalaLexer.T__38: // new
          case ScalaLexer.T__32: // return
          case ScalaLexer.T__31: // throw
          case ScalaLexer.T__30: // yield
          case ScalaLexer.T__4: // this
          case ScalaLexer.T__5: // super
          case ScalaLexer.T__1: // null
          case ScalaLexer.T__22: // if
          case ScalaLexer.T__23: // else
          case ScalaLexer.T__24: // while
          case ScalaLexer.T__28: // do
          case ScalaLexer.T__29: // for
          case ScalaLexer.T__25: // try
          case ScalaLexer.T__26: // catch
          case ScalaLexer.T__27: // finally
          case ScalaLexer.T__34: // match
          case ScalaLexer.T__41: // case
            result.addIfNeeded(
                line,
                column,
                TextStyle.makeStyle(EditorColorScheme.jskeyword, 0, true, false, false));
            break;

            // Literals
          case ScalaLexer.BooleanLiteral:
          case ScalaLexer.CharacterLiteral:
          case ScalaLexer.IntegerLiteral:
          case ScalaLexer.FloatingPointLiteral:
          case ScalaLexer.SymbolLiteral:
            classNamePrevious = false;
            result.addIfNeeded(
                line,
                column,
                TextStyle.makeStyle(EditorColorScheme.javaoprator, 0, true, false, false));
            break;

          case ScalaLexer.StringLiteral:
            result.addIfNeeded(line, column, EditorColorScheme.javastring);
            break;

          case ScalaLexer.Id:
            {
              identifiers.addIdentifier(token.getText());
              int mycolor = EditorColorScheme.TEXT_NORMAL;

              if (previous == ScalaLexer.T__54 || previous == ScalaLexer.T__60) {
                // import / package - namespace
                mycolor = EditorColorScheme.jsattr;
              }
              if (previous == ScalaLexer.T__56
                  || previous == ScalaLexer.T__57
                  || previous == ScalaLexer.T__58) {
                // class / object / trait name
                mycolor = EditorColorScheme.javatype;
              }
              if (previous == ScalaLexer.T__55) {
                // function name
                mycolor = EditorColorScheme.javakeywordoprator;
              }
              if (previous == ScalaLexer.T__15 || previous == ScalaLexer.T__47) {
                // val / var
                mycolor = EditorColorScheme.javatype;
              }
              if (previous == ScalaLexer.Id) {
                mycolor = EditorColorScheme.javakeywordoprator;
              }

              if (ObjectUtils.getNextLexer(lexer, '(')) {
                mycolor = EditorColorScheme.tsattr;
              }
              if (ObjectUtils.getNextLexer(lexer, '.')) {
                mycolor = EditorColorScheme.tscolormatch1;
              }
              if (ObjectUtils.getNextLexer(lexer, ':')) {
                mycolor = EditorColorScheme.jskeyword;
              }
              if(previous == ScalaLexer.T__41) {
              	mycolor = EditorColorScheme.tscolormatch1;
              }
              if(previous == ScalaLexer.T__27){
                mycolor = EditorColorScheme.tscolormatch2;
              }

              // Capitalized identifier = type/class name
              if (Character.isUpperCase(token.getText().charAt(0))) {
                mycolor = EditorColorScheme.javatype;
              }

              result.addIfNeeded(line, column, mycolor);
              break;
            }

          case ScalaLexer.Varid:
            {
              identifiers.addIdentifier(token.getText());
              result.addIfNeeded(line, column, EditorColorScheme.TEXT_NORMAL);
              break;
            }

          default:
            result.addIfNeeded(line, column, EditorColorScheme.TEXT_NORMAL);
            classNamePrevious = false;
            break;
        }
        if (type != ScalaLexer.WS && type != ScalaLexer.NEWLINE) {
          previous = type;
        }
        preToken = token;
        first = false;
      }
      result.determine(lastLine);
      identifiers.finish();
      result.setExtra(identifiers);
      basicAnalyzer.analyze(content, result, delegate);
    } catch (IOException e) {
      e.printStackTrace();
      Log.e("ScalaCodeAnalyzer", e.getMessage());
    }
  }
}
