package ir.ninjacoder.prograsssheet.search;

import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class SearchGlobalText {

  private static final Set<String> TEXT_EXTENSIONS =
      new HashSet<>(
          Arrays.asList(
              ".ninja", ".java", ".kt", ".kts", ".scala", ".groovy", ".clj", ".cljs", ".cljc",
              ".js", ".ts", ".jsx", ".tsx", ".mjs", ".cjs", ".coffee", ".dart", ".go", ".rs",
              ".rb", ".py", ".pyw", ".ipynb", ".php", ".phtml", ".c", ".cpp", ".cc", ".cxx",
              ".h", ".hpp", ".hxx", ".m", ".mm", ".swift", ".cs", ".vb", ".fs", ".fsx", ".fsi",
              ".pl", ".pm", ".tcl", ".lua", ".r", ".sql", ".sh", ".bash", ".zsh", ".fish",
              ".ps1", ".bat", ".cmd", ".vbs", ".psm1", ".psd1", ".rake", ".gradle", ".groovy",
              ".gvy", ".gy", ".html", ".htm", ".xhtml", ".xml", ".xhtml", ".svg", ".rss",
              ".atom", ".css", ".scss", ".sass", ".less", ".styl", ".md", ".markdown", ".rmd",
              ".tex", ".latex", ".bib", ".rst", ".asciidoc", ".adoc", ".wiki", ".mediawiki",
              ".json", ".json5", ".jsonc", ".yaml", ".yml", ".toml", ".ini", ".cfg", ".conf",
              ".properties", ".env", ".gitignore", ".dockerignore", ".editorconfig", ".htaccess",
              ".htpasswd", ".npmrc", ".yarnrc", ".babelrc", ".eslintrc", ".log", ".txt", ".text",
              ".csv", ".tsv", ".tab", ".psv", ".dif", ".diff", ".patch", ".md5", ".sha1",
              ".sha256", ".asc", ".sig", ".gpg", ".key", ".pem", ".jsonnet", ".libsonnet",
              ".dhall", ".nix", ".tf", ".tfvars", ".hcl", ".dockerfile", ".makefile", ".cmake",
              ".cmake.in", ".mk", ".ninja", ".re", ".sbt", ".sc", ".sbt", ".scala", ".scalate",
              ".jade", ".pug"));

  public static boolean isTextFile(File file) {
    if (file == null || !file.isFile()) return false;
    String name = file.getName();
    int dot = name.lastIndexOf('.');
    if (dot == -1) {
      String lower = name.toLowerCase();
      return lower.equals("readme") || lower.equals("license") || lower.equals("copying")
          || lower.equals("authors") || lower.equals("changelog") || lower.equals("dockerfile")
          || lower.equals("makefile") || lower.equals("gemfile") || lower.equals("rakefile")
          || lower.equals("procfile");
    }
    String ext = name.substring(dot).toLowerCase();
    return TEXT_EXTENSIONS.contains(ext);
  }

  
  public static class MatchLine {
    public final int lineNumber;
    public final String content;

    public MatchLine(int lineNumber, String content) {
      this.lineNumber = lineNumber;
      this.content = content;
    }
  }

  public static class SearchResult {
    public final boolean found;
    public final List<MatchLine> matchedLines;

    public SearchResult(boolean found, List<MatchLine> matchedLines) {
      this.found = found;
      this.matchedLines = matchedLines;
    }
  }

  public static SearchResult searchInFile(
      File file, String query, boolean regexMode, boolean caseSensitive, boolean[] stopFlag) {
    if (!isTextFile(file)) return new SearchResult(false, new ArrayList<>());

    List<MatchLine> matches = new ArrayList<>();
    Pattern pattern = null;
    if (regexMode) {
      int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
      pattern = Pattern.compile(query, flags);
    }

    try (var reader =
        new BufferedReader(
            new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
      String line;
      int lineNum = 0;
      while ((line = reader.readLine()) != null) {
        if (stopFlag != null && stopFlag[0]) break;
        lineNum++;
        boolean foundHere;
        if (regexMode && pattern != null) {
          foundHere = pattern.matcher(line).find();
        } else {
          foundHere =
              caseSensitive
                  ? line.contains(query)
                  : line.toLowerCase().contains(query.toLowerCase());
        }
        if (foundHere) {
          matches.add(new MatchLine(lineNum, line));
        }
      }
    } catch (Exception e) {
      Log.e("SearchTextGlobal", "Error reading " + file.getPath(), e);
    }
    return new SearchResult(!matches.isEmpty(), matches);
  }
}