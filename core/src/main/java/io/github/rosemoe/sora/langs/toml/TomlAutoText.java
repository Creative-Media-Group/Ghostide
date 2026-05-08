package io.github.rosemoe.sora.langs.toml;

import io.github.rosemoe.sora.data.CompletionItem;
import io.github.rosemoe.sora.interfaces.AutoCompleteProvider;
import io.github.rosemoe.sora.langs.internal.Identifiers;
import io.github.rosemoe.sora.text.TextAnalyzeResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class TomlAutoText implements AutoCompleteProvider {

  @Override
  public List<CompletionItem> getAutoCompleteItems(
      String prefix, TextAnalyzeResult analyzeResult, int line, int column) {
    List<CompletionItem> listAll = new ArrayList<>();

    listAll.add(new CompletionItem("versions", "Version catalog: version declarations"));
    listAll.add(new CompletionItem("libraries", "Version catalog: library declarations"));
    listAll.add(new CompletionItem("plugins", "Version catalog: plugin declarations"));
    listAll.add(new CompletionItem("bundles", "Version catalog: bundle declarations"));
    listAll.add(new CompletionItem("replacements", "Version catalog: dependency replacements"));
    listAll.add(new CompletionItem("name", ""));
    listAll.add(new CompletionItem("description", ""));
    listAll.add(new CompletionItem("namespace", ""));
    listAll.add(new CompletionItem("strict", "Strict version matching (boolean)"));
    listAll.add(new CompletionItem("module", "Maven coordinate: group:artifact (required)"));
    listAll.add(new CompletionItem("version", "Inline version string"));
    listAll.add(new CompletionItem("version.ref", "Reference to a version from [versions]"));
    listAll.add(new CompletionItem("group", "Maven group ID (alternative to module)"));
    listAll.add(new CompletionItem("artifact", "Maven artifact ID (alternative to module)"));
    listAll.add(
        new CompletionItem("ref", "Short for version.ref or module.ref (context-dependent)"));

    listAll.add(new CompletionItem("id", "Plugin ID (required)"));
    listAll.add(new CompletionItem("version", "Inline version string"));
    listAll.add(new CompletionItem("version.ref", "Reference to a version from [versions]"));
    listAll.add(new CompletionItem("ref", "Short for version.ref or id.ref (context-dependent)"));
    listAll.add(new CompletionItem("apply", "Whether to apply the plugin (boolean)"));

    listAll.add(new CompletionItem("alias", "Bundle alias"));
    listAll.add(new CompletionItem("import", "Import from another catalog"));

    listAll.add(new CompletionItem("reason", "Reason for replacement (in [replacements])"));
    listAll.add(new CompletionItem("replaced", "Replaced module (in [replacements])"));
    listAll.add(new CompletionItem("with", "Replacement module (in [replacements])"));
    listAll.add(new CompletionItem("true", "Boolean: true"));
    listAll.add(new CompletionItem("false", "Boolean: false"));
    listAll.add(new CompletionItem("strictly", "Rich version: strictly"));
    listAll.add(new CompletionItem("require", "Rich version: require"));
    listAll.add(new CompletionItem("strictly", "Rich version: strictly"));
    listAll.add(new CompletionItem("prefer", "Rich version: prefer"));
    listAll.add(new CompletionItem("reject", "Rich version: reject"));
    listAll.add(new CompletionItem("rejectAll", "Rich version: rejectAll"));

    Collections.sort(listAll, CompletionItem.COMPARATOR_BY_NAME);
    Object extra = analyzeResult.getExtra();
    Identifiers userIdentifiers = (extra instanceof Identifiers) ? (Identifiers) extra : null;
    if (userIdentifiers != null) {
      List<CompletionItem> words = new ArrayList<>();
      for (String word : userIdentifiers.getIdentifiers()) {
        if (word.startsWith(prefix)) {
          words.add(new CompletionItem(word, "Identifier"));
        }
      }
      Collections.sort(words, CompletionItem.COMPARATOR_BY_NAME);
      listAll.addAll(words);
    }

    return listAll;
  }
}
