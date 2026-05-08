package io.github.rosemoe.sora.langs.scala;

import android.app.Activity;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.rosemoe.sora.data.CompletionItem;
import io.github.rosemoe.sora.interfaces.AutoCompleteProvider;
import io.github.rosemoe.sora.text.TextAnalyzeResult;
import ir.ninjacoder.ghostide.core.GhostIdeAppLoader;

public class ScalaAutoComplete implements AutoCompleteProvider {

  private String[] mKeywords;
  private boolean mKeywordsAreLowCase;
  protected SharedPreferences save_path;
  private final Map<String, String> variables = new HashMap<>();
  private final Map<String, String> functions = new HashMap<>();

  // Scala-specific type mappings for better completions
  private static final Map<String, String> SCALA_TYPES = new HashMap<>();

  static {
    SCALA_TYPES.put("Int", "scala.Int");
    SCALA_TYPES.put("String", "java.lang.String");
    SCALA_TYPES.put("Boolean", "scala.Boolean");
    SCALA_TYPES.put("Double", "scala.Double");
    SCALA_TYPES.put("Float", "scala.Float");
    SCALA_TYPES.put("Long", "scala.Long");
    SCALA_TYPES.put("Char", "scala.Char");
    SCALA_TYPES.put("Byte", "scala.Byte");
    SCALA_TYPES.put("Short", "scala.Short");
    SCALA_TYPES.put("Unit", "scala.Unit");
    SCALA_TYPES.put("Any", "scala.Any");
    SCALA_TYPES.put("AnyVal", "scala.AnyVal");
    SCALA_TYPES.put("AnyRef", "scala.AnyRef");
    SCALA_TYPES.put("Nothing", "scala.Nothing");
    SCALA_TYPES.put("Null", "scala.Null");
    SCALA_TYPES.put("List", "scala.collection.immutable.List");
    SCALA_TYPES.put("Seq", "scala.collection.Seq");
    SCALA_TYPES.put("Map", "scala.collection.immutable.Map");
    SCALA_TYPES.put("Set", "scala.collection.immutable.Set");
    SCALA_TYPES.put("Vector", "scala.collection.immutable.Vector");
    SCALA_TYPES.put("Array", "scala.Array");
    SCALA_TYPES.put("Option", "scala.Option");
    SCALA_TYPES.put("Some", "scala.Some");
    SCALA_TYPES.put("None", "scala.None");
    SCALA_TYPES.put("Either", "scala.util.Either");
    SCALA_TYPES.put("Left", "scala.util.Left");
    SCALA_TYPES.put("Right", "scala.util.Right");
    SCALA_TYPES.put("Try", "scala.util.Try");
    SCALA_TYPES.put("Success", "scala.util.Success");
    SCALA_TYPES.put("Failure", "scala.util.Failure");
    SCALA_TYPES.put("Future", "scala.concurrent.Future");
    SCALA_TYPES.put("Iterable", "scala.collection.Iterable");
    SCALA_TYPES.put("Iterator", "scala.collection.Iterator");
    SCALA_TYPES.put("Stream", "scala.collection.immutable.Stream");
  }

  public ScalaAutoComplete() {
    save_path =
        GhostIdeAppLoader.getContext().getSharedPreferences("save_path", Activity.MODE_PRIVATE);
  }

  public void setKeywords(String[] keywords) {
    mKeywords = keywords;
    mKeywordsAreLowCase = false;
  }

  @Override
  public List<CompletionItem> getAutoCompleteItems(
      String prefix, TextAnalyzeResult analyzeResult, int line, int column) {
    List<CompletionItem> keywords = new ArrayList<>();
    final String[] keywordArray = mKeywords;
    final boolean lowCase = mKeywordsAreLowCase;

    String match = prefix;
    if (keywordArray != null) {
      for (String kw : keywordArray) {
        if (kw.startsWith(match)) {
          keywords.add(new CompletionItem(kw, "Scala keyword"));
        }
      }
    }

    // Add Scala built-in types
    for (Map.Entry<String, String> entry : SCALA_TYPES.entrySet()) {
      if (entry.getKey().startsWith(match)) {
        keywords.add(new CompletionItem(entry.getKey(), "Type: " + entry.getValue()));
      }
    }

    Collections.sort(keywords, CompletionItem.COMPARATOR_BY_NAME);

    // Add user identifiers
    Object extra = analyzeResult.getExtra();
    Identifiers userIdentifiers = (extra instanceof Identifiers) ? (Identifiers) extra : null;
    if (userIdentifiers != null) {
      List<CompletionItem> words = new ArrayList<>();
      for (String word : userIdentifiers.getIdentifiers()) {
        if (word.startsWith(match)) {
          words.add(new CompletionItem(word, "Identifier"));
        }
      }
      Collections.sort(words, CompletionItem.COMPARATOR_BY_NAME);
      keywords.addAll(words);
    }

    // Add tracked variables
    for (Map.Entry<String, String> entry : variables.entrySet()) {
      if (entry.getKey().startsWith(match)) {
        keywords.add(new CompletionItem(entry.getKey(), "Variable: " + entry.getValue()));
      }
    }

    // Add tracked functions
    for (Map.Entry<String, String> entry : functions.entrySet()) {
      if (entry.getKey().startsWith(match)) {
        keywords.add(new CompletionItem(entry.getKey(), "Function/Class: " + entry.getValue()));
      }
    }

    return keywords;
  }

  public void addVariable(String name, String type) {
    variables.put(name, type);
  }

  public void addFunction(String name, String returnType) {
    functions.put(name, returnType);
  }

  public static class Identifiers {

    private static final Object SIGN = new Object();
    private final List<String> identifiers = new ArrayList<>();
    private HashMap<String, Object> cache;

    public void addIdentifier(String identifier) {
      if (cache == null) {
        throw new IllegalStateException("begin() has not been called");
      }
      if (cache.put(identifier, SIGN) == SIGN) {
        return;
      }
      identifiers.add(identifier);
    }

    public void begin() {
      cache = new HashMap<>();
    }

    public void finish() {
      cache.clear();
      cache = null;
    }

    public List<String> getIdentifiers() {
      return identifiers;
    }
  }
}
