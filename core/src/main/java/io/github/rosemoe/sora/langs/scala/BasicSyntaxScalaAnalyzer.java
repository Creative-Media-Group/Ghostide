package io.github.rosemoe.sora.langs.scala;

import io.github.rosemoe.sora.widget.CodeEditor;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

import io.github.rosemoe.sora.interfaces.CodeAnalyzer;
import io.github.rosemoe.sora.text.TextAnalyzeResult;
import io.github.rosemoe.sora.text.TextAnalyzer;
import io.github.rosemoe.sora.diagnostics.*;

import java.util.*;

public class BasicSyntaxScalaAnalyzer implements CodeAnalyzer {

  private CodeEditor editor;
  private List<Diagnostic> diagnostics = new ArrayList<>();
  private Map<String, VarPosition> variables = new HashMap<>();
  private Set<String> usedVariables = new HashSet<>();
  private Map<String, FuncPosition> functions = new HashMap<>();
  private Set<String> calledFunctions = new HashSet<>();
  private CharSequence currentContent;

  private static class VarPosition {
    int line;
    int characterColumn;
    int visualColumn;
    int length;
    int startIndex;
    int endIndex;

    VarPosition(
        int line, int characterColumn, int visualColumn, int length, int startIndex, int endIndex) {
      this.line = line;
      this.characterColumn = characterColumn;
      this.visualColumn = visualColumn;
      this.length = length;
      this.startIndex = startIndex;
      this.endIndex = endIndex;
    }
  }

  private static class FuncPosition {
    int line;
    int characterColumn;
    int visualColumn;
    int length;
    int startIndex;
    int endIndex;

    FuncPosition(
        int line, int characterColumn, int visualColumn, int length, int startIndex, int endIndex) {
      this.line = line;
      this.characterColumn = characterColumn;
      this.visualColumn = visualColumn;
      this.length = length;
      this.startIndex = startIndex;
      this.endIndex = endIndex;
    }
  }

  public BasicSyntaxScalaAnalyzer(CodeEditor editor) {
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
    variables.clear();
    usedVariables.clear();
    functions.clear();
    calledFunctions.clear();

    ScalaAutoComplete autoComplete = new ScalaAutoComplete();

    try {
      CharStream input = CharStreams.fromString(content.toString());
      ScalaLexer lexer = new ScalaLexer(input);
      CommonTokenStream tokens = new CommonTokenStream(lexer);
      ScalaParser parser = new ScalaParser(tokens);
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

      ScalaBaseListener listener =
          new ScalaBaseListener() {

            @Override
            public void enterPatDef(ScalaParser.PatDefContext ctx) {
              try {
                // val/var pattern definitions - extract variable name from pattern2
                if (ctx.pattern2() != null && !ctx.pattern2().isEmpty()) {
                  String varName = ctx.pattern2(0).getText();
                  if (varName != null && !varName.equals("_")) {
                    int line = ctx.getStart().getLine() - 1;
                    int characterColumn = ctx.getStart().getCharPositionInLine();
                    int visualColumn = calculateVisualColumn(content, line, characterColumn);
                    int length = varName.length();
                    int startIndex = getCharIndex(line, characterColumn, content);
                    int endIndex = startIndex + length;

                    variables.put(
                        varName,
                        new VarPosition(
                            line, characterColumn, visualColumn, length, startIndex, endIndex));
                    autoComplete.addVariable(varName, "val/var");
                  }
                }
              } catch (Exception e) {
                // ignore
              }
            }

            @Override
            public void enterVarDef(ScalaParser.VarDefContext ctx) {
              try {
                if (ctx.ids() != null) {
                  String varName = ctx.ids().getText();
                  int line = ctx.getStart().getLine() - 1;
                  int characterColumn = ctx.getStart().getCharPositionInLine();
                  int visualColumn = calculateVisualColumn(content, line, characterColumn);
                  int length = varName.length();
                  int startIndex = getCharIndex(line, characterColumn, content);
                  int endIndex = startIndex + length;

                  variables.put(
                      varName,
                      new VarPosition(
                          line, characterColumn, visualColumn, length, startIndex, endIndex));
                  autoComplete.addVariable(varName, "var");
                }
              } catch (Exception e) {
                // ignore
              }
            }

            @Override
            public void enterFunDef(ScalaParser.FunDefContext ctx) {
              try {
                if (ctx.funSig() != null && ctx.funSig().Id() != null) {
                  String funcName = ctx.funSig().Id().getText();
                  int line = ctx.getStart().getLine() - 1;
                  int characterColumn = ctx.getStart().getCharPositionInLine();
                  int visualColumn = calculateVisualColumn(content, line, characterColumn);
                  int length = funcName.length();
                  int startIndex = getCharIndex(line, characterColumn, content);
                  int endIndex = startIndex + length;

                  functions.put(
                      funcName,
                      new FuncPosition(
                          line, characterColumn, visualColumn, length, startIndex, endIndex));
                  autoComplete.addFunction(funcName, "Unit");
                }
              } catch (Exception e) {
                // ignore
              }
            }

            @Override
            public void enterClassDef(ScalaParser.ClassDefContext ctx) {
              try {
                if (ctx.Id() != null) {
                  String className = ctx.Id().getText();
                  int line = ctx.getStart().getLine() - 1;
                  int characterColumn = ctx.getStart().getCharPositionInLine();
                  int visualColumn = calculateVisualColumn(content, line, characterColumn);
                  int length = className.length();
                  int startIndex = getCharIndex(line, characterColumn, content);
                  int endIndex = startIndex + length;

                  functions.put(
                      className,
                      new FuncPosition(
                          line, characterColumn, visualColumn, length, startIndex, endIndex));
                  autoComplete.addFunction(className, "class");
                }
              } catch (Exception e) {
                // ignore
              }
            }

            @Override
            public void enterObjectDef(ScalaParser.ObjectDefContext ctx) {
              try {
                if (ctx.Id() != null) {
                  String objectName = ctx.Id().getText();
                  int line = ctx.getStart().getLine() - 1;
                  int characterColumn = ctx.getStart().getCharPositionInLine();
                  int visualColumn = calculateVisualColumn(content, line, characterColumn);
                  int length = objectName.length();
                  int startIndex = getCharIndex(line, characterColumn, content);
                  int endIndex = startIndex + length;

                  functions.put(
                      objectName,
                      new FuncPosition(
                          line, characterColumn, visualColumn, length, startIndex, endIndex));
                  autoComplete.addFunction(objectName, "object");
                }
              } catch (Exception e) {
                // ignore
              }
            }

            @Override
            public void enterTraitDef(ScalaParser.TraitDefContext ctx) {
              try {
                if (ctx.Id() != null) {
                  String traitName = ctx.Id().getText();
                  int line = ctx.getStart().getLine() - 1;
                  int characterColumn = ctx.getStart().getCharPositionInLine();
                  int visualColumn = calculateVisualColumn(content, line, characterColumn);
                  int length = traitName.length();
                  int startIndex = getCharIndex(line, characterColumn, content);
                  int endIndex = startIndex + length;

                  functions.put(
                      traitName,
                      new FuncPosition(
                          line, characterColumn, visualColumn, length, startIndex, endIndex));
                  autoComplete.addFunction(traitName, "trait");
                }
              } catch (Exception e) {
                // ignore
              }
            }

            @Override
            public void enterSimpleExpr1(ScalaParser.SimpleExpr1Context ctx) {
              try {
                // Track variable/function usage in expressions
                String identifier = ctx.getText();

                if (ctx.stableId() != null
                    && ctx.stableId().Id() != null
                    && !ctx.stableId().Id().isEmpty()) {
                  String id = ctx.stableId().Id(0).getText();
                  if (variables.containsKey(id)) {
                    usedVariables.add(id);
                  }
                  if (functions.containsKey(id)) {
                    calledFunctions.add(id);
                  }
                }
              } catch (Exception e) {
                // ignore
              }
            }
          };

      ParseTreeWalker walker = new ParseTreeWalker();
      walker.walk(listener, parser.compilationUnit());

      // Check unused variables
      for (Map.Entry<String, VarPosition> entry : variables.entrySet()) {
        String varName = entry.getKey();
        VarPosition pos = entry.getValue();

        if (!usedVariables.contains(varName)) {
          if (editor != null) {
            Diagnostic diagnostic =
                new Diagnostic(
                    pos.startIndex,
                    pos.endIndex,
                    "val/var `" + varName + "` is never used",
                    DiagnosticsState.UNUSED);
            editor.addDiagnostic(diagnostic);
            if (editor != null) editor.showCurrentDiagnostic();
          }
        }
      }

      // Check unused functions
      for (Map.Entry<String, FuncPosition> entry : functions.entrySet()) {
        String funcName = entry.getKey();
        FuncPosition pos = entry.getValue();

        if (!calledFunctions.contains(funcName)) {
          if (editor != null) {
            Diagnostic diagnostic =
                new Diagnostic(
                    pos.startIndex,
                    pos.endIndex,
                    "def/class/object `" + funcName + "` is never used",
                    DiagnosticsState.UNUSED);
            editor.addDiagnostic(diagnostic);
            if (editor != null) editor.showCurrentDiagnostic();
          }
        }
      }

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
