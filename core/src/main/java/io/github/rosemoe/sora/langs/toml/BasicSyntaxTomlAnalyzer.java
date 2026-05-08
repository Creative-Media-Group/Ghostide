package io.github.rosemoe.sora.langs.toml;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

import io.github.rosemoe.sora.interfaces.CodeAnalyzer;
import io.github.rosemoe.sora.text.TextAnalyzeResult;
import io.github.rosemoe.sora.text.TextAnalyzer;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.diagnostics.*;

import java.util.*;

public class BasicSyntaxTomlAnalyzer implements CodeAnalyzer {

  private CodeEditor editor;
  private List<Diagnostic> diagnostics = new ArrayList<>();
  private CharSequence currentContent;

  public BasicSyntaxTomlAnalyzer(CodeEditor editor) {
    this.editor = editor;
  }

  @Override
  public void analyze(
      CharSequence content,
      TextAnalyzeResult colors,
      TextAnalyzer.AnalyzeThread.Delegate delegate) {

    this.currentContent = content;

    if (editor != null) {
      editor.clearDiagnostics();
    }
    diagnostics.clear();

    try {
      CharStream input = CharStreams.fromString(content.toString());
      TomlLexer lexer = new TomlLexer(input);
      CommonTokenStream tokens = new CommonTokenStream(lexer);
      TomlParser parser = new TomlParser(tokens);
      parser.removeErrorListeners();
      parser.addErrorListener(
          new BaseErrorListener() {
            @Override
            public void syntaxError(
                Recognizer<?, ?> recognizer,
                Object offendingSymbol,
                int line,
                int charPositionInLine,
                String msg,
                RecognitionException e) {

              if (editor != null) {
                line = line - 1;
                try {
                  int startIndex = getCharIndex(line, charPositionInLine, content);
                  int endIndex = startIndex + 1;

                  Diagnostic diagnostic =
                      new Diagnostic(
                          startIndex, endIndex, "`Error` " + msg, DiagnosticsState.ERROR);
                  editor.addDiagnostic(diagnostic);
                  if (editor != null) editor.showCurrentDiagnostic();
                } catch (Exception ex) {
                  // ignore
                }
              }
            }
          });

      TomlParserBaseListener listener = new TomlParserBaseListener();

      ParseTreeWalker walker = new ParseTreeWalker();
      walker.walk(listener, parser.document());

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private int calculateVisualColumn(CharSequence content, int line, int characterColumn) {
    String text = content.toString();
    String[] lines = text.split("\n", -1);

    if (line >= lines.length) return characterColumn;

    String targetLine = lines[line];
    int visualColumn = 0;
    int tabWidth = editor != null ? editor.getTabWidth() : 4;

    for (int i = 0; i < Math.min(characterColumn, targetLine.length()); i++) {
      char c = targetLine.charAt(i);
      if (c == '\t') {
        visualColumn += tabWidth - (visualColumn % tabWidth);
      } else {
        visualColumn++;
      }
    }

    return visualColumn;
  }

  private int getCharIndex(int line, int column, CharSequence content) {
    String text = content.toString();
    String[] lines = text.split("\n", -1);

    int index = 0;
    for (int i = 0; i < line; i++) {
      if (i < lines.length) {
        index += lines[i].length() + 1;
      }
    }

    if (line < lines.length) {
      index += Math.min(column, lines[line].length());
    }
    return Math.min(index, text.length());
  }
}
