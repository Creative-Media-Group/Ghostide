package io.github.rosemoe.sora.langs.toml;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;
import java.util.*;

public class TomlCodeFormatter extends TomlParserBaseVisitor<String> {
  private int indentLevel = 0;
  private String indentString = "  ";

  public String format(String input) {
    CharStream charStream = CharStreams.fromString(input);
    TomlLexer lexer = new TomlLexer(charStream);
    CommonTokenStream tokens = new CommonTokenStream(lexer);
    TomlParser parser = new TomlParser(tokens);

    // مهم: مدیریت خطا
    parser.removeErrorListeners();
    final List<String> errors = new ArrayList<>();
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
            errors.add("Line " + line + ":" + charPositionInLine + " - " + msg);
          }
        });

    ParseTree tree = parser.document();

    if (!errors.isEmpty()) {
      System.err.println("Parse errors found:");
      errors.forEach(System.err::println);
      // حتی با خطا هم سعی کن فرمت کنه
    }

    return visit(tree);
  }

  @Override
  public String visitDocument(TomlParser.DocumentContext ctx) {
    StringBuilder sb = new StringBuilder();
    List<TomlParser.ExpressionContext> expressions = ctx.expression();

    boolean prevWasTable = false;
    for (int i = 0; i < expressions.size(); i++) {
      TomlParser.ExpressionContext expr = expressions.get(i);
      String exprStr = visit(expr);

      if (exprStr.trim().isEmpty()) continue;

      boolean isTable = expr.table() != null;

      // اضافه کردن خط خالی قبل از table ها
      if (isTable && i > 0 && !prevWasTable) {
        sb.append("\n");
      }

      if (i > 0 && sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
        sb.append("\n");
      }

      sb.append(exprStr);
      prevWasTable = isTable;
    }

    return sb.toString().trim() + "\n";
  }

  @Override
  public String visitExpression(TomlParser.ExpressionContext ctx) {
    String comment = ctx.comment() != null ? visit(ctx.comment()) : "";

    if (ctx.key_value() != null) {
      return visit(ctx.key_value()) + comment;
    } else if (ctx.table() != null) {
      return visit(ctx.table()) + comment;
    } else if (ctx.comment() != null) {
      return comment.trim();
    }
    return "";
  }

  @Override
  public String visitComment(TomlParser.CommentContext ctx) {
    if (ctx.COMMENT() != null) {
      return " " + ctx.COMMENT().getText().trim();
    }
    return "";
  }

  @Override
  public String visitKey_value(TomlParser.Key_valueContext ctx) {
    String key = visit(ctx.key());
    String value = visit(ctx.value());
    return key + " = " + value;
  }

  @Override
  public String visitArray_(TomlParser.Array_Context ctx) {
    StringBuilder sb = new StringBuilder("[");

    if (ctx.array_values() != null) {
      String values = visit(ctx.array_values());
      if (!values.trim().isEmpty()) {
        sb.append(" ");
        sb.append(values.trim());
        sb.append(" ");
      }
    } else {
      // Handle comment_or_nl without values
      if (ctx.comment_or_nl() != null) {
        // Empty array with possible comments
      }
    }

    sb.append("]");
    return sb.toString();
  }

  @Override
  public String visitArray_values(TomlParser.Array_valuesContext ctx) {
    List<String> values = new ArrayList<>();

    // Handle first alternative
    if (ctx.value() != null) {
      values.add(visit(ctx.value()));

      if (ctx.COMMA() != null && ctx.array_values() != null) {
        String rest = visit(ctx.array_values());
        if (!rest.isEmpty()) {
          values.add(rest);
        }
      }
    }

    return String.join(", ", values);
  }

  @Override
  public String visitInline_table(TomlParser.Inline_tableContext ctx) {
    StringBuilder sb = new StringBuilder("{");

    if (ctx.inline_table_keyvals() != null) {
      String keyvals = visit(ctx.inline_table_keyvals());
      if (!keyvals.isEmpty()) {
        sb.append(" ");
        sb.append(keyvals);
        sb.append(" ");
      }
    }

    sb.append("}");
    return sb.toString();
  }

  @Override
  public String visitInline_table_keyvals(TomlParser.Inline_table_keyvalsContext ctx) {
    if (ctx.inline_table_keyvals_non_empty() != null) {
      return visit(ctx.inline_table_keyvals_non_empty());
    }
    return "";
  }

  @Override
  public String visitInline_table_keyvals_non_empty(
      TomlParser.Inline_table_keyvals_non_emptyContext ctx) {
    StringBuilder sb = new StringBuilder();

    sb.append(visit(ctx.key()));
    sb.append(" = ");
    sb.append(visit(ctx.value()));

    if (ctx.COMMA() != null && ctx.inline_table_keyvals_non_empty() != null) {
      sb.append(", ");
      sb.append(visit(ctx.inline_table_keyvals_non_empty()));
    }

    return sb.toString();
  }

  @Override
  public String visitTable(TomlParser.TableContext ctx) {
    if (ctx.standard_table() != null) {
      return visit(ctx.standard_table());
    } else if (ctx.array_table() != null) {
      return visit(ctx.array_table());
    }
    return "";
  }

  @Override
  public String visitStandard_table(TomlParser.Standard_tableContext ctx) {
    String key = visit(ctx.key());
    return "[" + key + "]";
  }

  @Override
  public String visitArray_table(TomlParser.Array_tableContext ctx) {
    String key = visit(ctx.key());
    return "[[" + key + "]]";
  }

  // تمام visit های ساده که مشکل ندارن
  @Override
  public String visitString(TomlParser.StringContext ctx) {
    return ctx.getText();
  }

  @Override
  public String visitInteger(TomlParser.IntegerContext ctx) {
    return ctx.getText();
  }

  @Override
  public String visitFloating_point(TomlParser.Floating_pointContext ctx) {
    return ctx.getText();
  }

  @Override
  public String visitBool_(TomlParser.Bool_Context ctx) {
    return ctx.BOOLEAN().getText();
  }

  @Override
  public String visitDate_time(TomlParser.Date_timeContext ctx) {
    return ctx.getText();
  }

  @Override
  public String visitUnquoted_key(TomlParser.Unquoted_keyContext ctx) {
    return ctx.UNQUOTED_KEY().getText();
  }

  @Override
  public String visitQuoted_key(TomlParser.Quoted_keyContext ctx) {
    return ctx.getText();
  }

  @Override
  public String visitDotted_key(TomlParser.Dotted_keyContext ctx) {
    List<TomlParser.Simple_keyContext> keys = ctx.simple_key();
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < keys.size(); i++) {
      if (i > 0) sb.append(".");
      sb.append(visit(keys.get(i)));
    }
    return sb.toString();
  }

  // تست با نمونه‌های مختلف
  public static void main(String[] args) {
    TomlCodeFormatter formatter = new TomlCodeFormatter();

    String[] testCases = {
      // Test 1: Basic
      "title = \"Test\"\nname = \"Value\"",

      // Test 2: Array
      "numbers = [1, 2, 3]\nnames = [\"a\", \"b\"]",

      // Test 3: Tables
      "[table]\nkey = \"value\"\n[[array_table]]\nkey = \"value\"",

      // Test 4: Inline table
      "inline = {key = \"value\", num = 42}",

      // Test 5: Complex
      "title = \"Complex\"\n[owner]\nname = \"Tom\"\ndob = 1979-05-27T07:32:00Z\n"
    };

    for (int i = 0; i < testCases.length; i++) {
      System.out.println("=== Test " + (i + 1) + " ===");
      System.out.println("Input:\n" + testCases[i]);
      System.out.println("\nOutput:\n" + formatter.format(testCases[i]));
      System.out.println("================\n");
    }
  }
}
