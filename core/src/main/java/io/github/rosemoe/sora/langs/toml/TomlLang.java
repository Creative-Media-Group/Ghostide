package io.github.rosemoe.sora.langs.toml;

import android.util.Log;
import com.ninjacoder.jgit.childer.CharParser;
import io.github.rosemoe.sora.interfaces.AutoCompleteProvider;
import io.github.rosemoe.sora.interfaces.CodeAnalyzer;
import io.github.rosemoe.sora.interfaces.EditorLanguage;
import io.github.rosemoe.sora.interfaces.NewlineHandler;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.SymbolPairMatch;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Token;

public class TomlLang implements EditorLanguage {
  private CodeEditor editor;

  public TomlLang(CodeEditor editor) {
    this.editor = editor;
  }

  @Override
  public CharSequence format(CharSequence text) {
    try {
      var format = new TomlCodeFormatter();
      return format.format(text.toString());
    } catch (Exception err) {
      Log.e("TomlFormatError", err.getLocalizedMessage());
    }
    return text;
  }

  @Override
  public CodeAnalyzer getAnalyzer() {
    return new TomlCodeAnalyzer(editor);
  }

  @Override
  public AutoCompleteProvider getAutoCompleteProvider() {
    return new TomlAutoText();
  }

  @Override
  public int getIndentAdvance(String content) {

    try {
      int advance = 0;
      Token token;
      var lexer = new TomlLexer(CharStreams.fromString(content));
      while (((token = lexer.nextToken()) != null && token.getType() != token.EOF)) {
        switch (token.getType()) {
          case TomlLexer.R_BRACE:
          case TomlLexer.R_BRACKET:
            advance++;
            break;

          case TomlLexer.L_BRACE:
          case TomlLexer.L_BRACKET:
            advance--;
            break;
        }
      }
      advance = Math.max(0, advance);
      return advance * 2;
    } catch (Exception err) {
      err.printStackTrace();
    }
    return 0;
  }

  @Override
  public NewlineHandler[] getNewlineHandlers() {
    return null;
  }

  @Override
  public SymbolPairMatch getSymbolPairs() {
    return new SymbolPairMatch.DefaultSymbolPairs();
  }

  @Override
  public boolean isAutoCompleteChar(char ch) {
    return CharParser.parserChar(ch);
  }

  @Override
  public boolean useTab() {
    return true;
  }
}
