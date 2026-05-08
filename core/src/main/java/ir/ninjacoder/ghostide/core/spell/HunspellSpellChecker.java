package ir.ninjacoder.ghostide.core.spell;

import java.io.*;
import java.util.*;

public class HunspellSpellChecker {
  private Set<String> dictionary;
  private List<String> dictionaryList;
  private Map<String, List<String>> ngramIndex;
  private static final int NGRAM_SIZE = 3;
  private static final int MAX_EDIT_DISTANCE = 2;

  // Prefix rules: flag -> list of (removal, addition, condition)
  private Map<Character, List<AffixRule>> prefixRules;
  // Suffix rules: flag -> list of (removal, addition, condition)
  private Map<Character, List<AffixRule>> suffixRules;

  public HunspellSpellChecker() {
    dictionary = new HashSet<>();
    dictionaryList = new ArrayList<>();
    ngramIndex = new HashMap<>();
    prefixRules = new HashMap<>();
    suffixRules = new HashMap<>();
  }

  public static class AffixRule {
    String removal;
    String addition;
    String condition;

    AffixRule(String removal, String addition, String condition) {
      this.removal = removal;
      this.addition = addition;
      this.condition = condition;
    }
  }

  /** Load dictionary from .dic and .aff files */
  public void loadDictionary(InputStream dicStream, InputStream affStream) throws IOException {
    // Load .aff file
    loadAffFile(new BufferedReader(new InputStreamReader(affStream, "UTF-8")));

    // Load .dic file
    loadDicFile(new BufferedReader(new InputStreamReader(dicStream, "UTF-8")));

    // Build n-gram index for fast suggestions
    buildNgramIndex();
  }

  /** Load dictionary from file paths */
  public void loadDictionary(String dicPath, String affPath) throws IOException {
    loadDictionary(new FileInputStream(dicPath), new FileInputStream(affPath));
  }

  /** Parse .aff file */
  private void loadAffFile(BufferedReader reader) throws IOException {
    String line;
    boolean readingPrefixes = false;
    boolean readingSuffixes = false;
    char currentPrefixFlag = 0;
    char currentSuffixFlag = 0;

    while ((line = reader.readLine()) != null) {
      line = line.trim();
      if (line.isEmpty() || line.startsWith("#")) continue;

      if (line.startsWith("PFX ")) {
        readingPrefixes = true;
        readingSuffixes = false;
        String[] parts = line.split("\\s+");
        if (parts.length >= 4) {
          currentPrefixFlag = parts[1].charAt(0);
          prefixRules.put(currentPrefixFlag, new ArrayList<>());
        }
        continue;
      } else if (line.startsWith("SFX ")) {
        readingPrefixes = false;
        readingSuffixes = true;
        String[] parts = line.split("\\s+");
        if (parts.length >= 4) {
          currentSuffixFlag = parts[1].charAt(0);
          suffixRules.put(currentSuffixFlag, new ArrayList<>());
        }
        continue;
      }

      // Parse individual prefix rule
      if (readingPrefixes && currentPrefixFlag != 0) {
        String[] parts = line.split("\\s+");
        if (parts.length >= 5) {
          List<AffixRule> rules = prefixRules.get(currentPrefixFlag);
          if (rules != null) {
            String removal = parts[2];
            String addition = parts[3];
            String condition = parts[4];
            if ("0".equals(removal)) removal = "";
            if ("0".equals(addition)) addition = "";
            rules.add(new AffixRule(removal, addition, condition));
          }
        }
      }

      // Parse individual suffix rule
      if (readingSuffixes && currentSuffixFlag != 0) {
        String[] parts = line.split("\\s+");
        if (parts.length >= 5) {
          List<AffixRule> rules = suffixRules.get(currentSuffixFlag);
          if (rules != null) {
            String removal = parts[2];
            String addition = parts[3];
            String condition = parts[4];
            if ("0".equals(removal)) removal = "";
            if ("0".equals(addition)) addition = "";
            rules.add(new AffixRule(removal, addition, condition));
          }
        }
      }
    }
    reader.close();
  }

  /** Parse .dic file */
  private void loadDicFile(BufferedReader reader) throws IOException {
    String line = reader.readLine(); // First line is word count
    while ((line = reader.readLine()) != null) {
      line = line.trim();
      if (line.isEmpty()) continue;

      int slashIndex = line.indexOf('/');
      String word;
      String flags = "";

      if (slashIndex > 0) {
        word = line.substring(0, slashIndex).toLowerCase();
        flags = line.substring(slashIndex + 1);
      } else {
        word = line.toLowerCase();
      }

      // Add base word
      addWords(word);

      // Generate and add affixed forms if flags are present
      if (!flags.isEmpty()) {
        generateAffixedForms(word, flags);
      }
    }
    reader.close();
  }

  /** Add a word to all dictionaries */
  private void addWords(String word) {
    if (word.length() > 1) {
      dictionary.add(word);
      dictionaryList.add(word);
    }
  }

  /** Generate all affixed forms of a word based on its flags */
  private void generateAffixedForms(String word, String flags) {
    for (char flag : flags.toCharArray()) {
      // Apply prefix rules
      List<AffixRule> pRules = prefixRules.get(flag);
      if (pRules != null) {
        for (AffixRule rule : pRules) {
          if (matchesCondition(word, rule.condition, true)) {
            String affixed = rule.addition + word.substring(rule.removal.length());
            if (affixed.length() > 1) {
              dictionary.add(affixed);
              dictionaryList.add(affixed);
            }
          }
        }
      }

      // Apply suffix rules
      List<AffixRule> sRules = suffixRules.get(flag);
      if (sRules != null) {
        for (AffixRule rule : sRules) {
          if (matchesCondition(word, rule.condition, false)) {
            int removalLen = rule.removal.length();
            String stem = removalLen > 0 ? word.substring(0, word.length() - removalLen) : word;
            String affixed = stem + rule.addition;
            if (affixed.length() > 1) {
              dictionary.add(affixed);
              dictionaryList.add(affixed);
            }
          }
        }
      }
    }
  }

  /** Check if a word matches an affix condition */
  private boolean matchesCondition(String word, String condition, boolean isPrefix) {
    if (condition.equals(".")) return true;
    if (condition.equals("0")) return true;

    if (condition.startsWith("[") && condition.endsWith("]")) {
      String chars = condition.substring(1, condition.length() - 1);
      if (isPrefix) {
        return word.length() > 0 && chars.indexOf(word.charAt(0)) >= 0;
      } else {
        return word.length() > 0 && chars.indexOf(word.charAt(word.length() - 1)) >= 0;
      }
    }

    if (condition.startsWith("[^")) {
      String chars = condition.substring(2, condition.length() - 1);
      if (isPrefix) {
        return word.length() > 0 && chars.indexOf(word.charAt(0)) < 0;
      } else {
        return word.length() > 0 && chars.indexOf(word.charAt(word.length() - 1)) < 0;
      }
    }

    return false;
  }

  /** Build n-gram index for efficient suggestion lookup */
  private void buildNgramIndex() {
    ngramIndex = new HashMap<>();
    for (String word : dictionaryList) {
      String padded = "$" + word + "$";
      if (padded.length() < NGRAM_SIZE) {
        ngramIndex.computeIfAbsent(padded, k -> new ArrayList<>()).add(word);
      } else {
        for (int i = 0; i <= padded.length() - NGRAM_SIZE; i++) {
          String ngram = padded.substring(i, i + NGRAM_SIZE);
          ngramIndex.computeIfAbsent(ngram, k -> new ArrayList<>()).add(word);
        }
      }
    }
  }

  /** Check if a word exists in the dictionary */
  public boolean isWordExists(String word) {
    if (word == null || word.isEmpty()) return false;
    return dictionary.contains(word.toLowerCase());
  }

  /** Check if a word exists (with optional strict mode) */
  public boolean isWordExists(String word, boolean strict) {
    if (word == null || word.isEmpty()) return false;
    word = word.toLowerCase();

    if (dictionary.contains(word)) return true;

    if (!strict) {
      // Check common variations
      if (dictionary.contains(word + "s")) return true;
      if (dictionary.contains(word + "es")) return true;
      if (dictionary.contains(word + "ed")) return true;
      if (dictionary.contains(word + "ing")) return true;
    }

    return false;
  }

  /** Get spelling suggestions for a word */
  public List<String> getSuggestions(String word, int maxSuggestions) {
    List<String> suggestions = new ArrayList<>();
    if (word == null || word.isEmpty()) return suggestions;

    word = word.toLowerCase();

    // Priority queue to get best matches
    PriorityQueue<ScoredWord> scoredWords =
        new PriorityQueue<>((a, b) -> Integer.compare(b.score, a.score));

    // Get candidate words using n-grams
    Set<String> candidates = getCandidateWords(word);

    for (String candidate : candidates) {
      if (candidate.equals(word)) continue;

      int distance = editDistance(word, candidate);
      if (distance <= MAX_EDIT_DISTANCE) {
        // Score based on edit distance and length similarity
        int score = 100 - (distance * 30) - Math.abs(word.length() - candidate.length()) * 5;
        scoredWords.add(new ScoredWord(candidate, score));
      }
    }

    // Get top suggestions
    int count = 0;
    while (!scoredWords.isEmpty() && count < maxSuggestions) {
      suggestions.add(scoredWords.poll().word);
      count++;
    }

    return suggestions;
  }

  /** Get candidate words using n-gram similarity */
  private Set<String> getCandidateWords(String word) {
    Set<String> candidates = new HashSet<>();
    String padded = "$" + word + "$";

    for (int i = 0; i <= padded.length() - NGRAM_SIZE; i++) {
      String ngram = padded.substring(i, i + NGRAM_SIZE);
      List<String> matches = ngramIndex.get(ngram);
      if (matches != null) {
        candidates.addAll(matches);
      }
    }

    // If not enough candidates, add words with similar length
    if (candidates.size() < 100) {
      for (String dictWord : dictionaryList) {
        if (Math.abs(dictWord.length() - word.length()) <= 2) {
          candidates.add(dictWord);
        }
      }
    }

    return candidates;
  }

  /** Calculate Levenshtein distance between two strings */
  private int editDistance(String s1, String s2) {
    int len1 = s1.length();
    int len2 = s2.length();

    int[][] dp = new int[len1 + 1][len2 + 1];

    for (int i = 0; i <= len1; i++) dp[i][0] = i;
    for (int j = 0; j <= len2; j++) dp[0][j] = j;

    for (int i = 1; i <= len1; i++) {
      for (int j = 1; j <= len2; j++) {
        int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
        dp[i][j] =
            Math.min(
                dp[i - 1][j] + 1, // deletion
                Math.min(
                    dp[i][j - 1] + 1, // insertion
                    dp[i - 1][j - 1] + cost // substitution
                    ));

        // Transposition
        if (i > 1
            && j > 1
            && s1.charAt(i - 1) == s2.charAt(j - 2)
            && s1.charAt(i - 2) == s2.charAt(j - 1)) {
          dp[i][j] = Math.min(dp[i][j], dp[i - 2][j - 2] + cost);
        }
      }
    }

    return dp[len1][len2];
  }

  /** Get total word count in dictionary */
  public int getWordCount() {
    return dictionary.size();
  }

  /** Add a word to the dictionary at runtime */
  public void addWord(String word) {
    if (word != null && !word.isEmpty()) {
      word = word.toLowerCase();
      addWord(word);
      buildNgramIndex(); // Rebuild index
    }
  }

  /** Remove a word from the dictionary */
  public void removeWord(String word) {
    if (word != null && !word.isEmpty()) {
      word = word.toLowerCase();
      dictionary.remove(word);
      dictionaryList.remove(word);
      buildNgramIndex(); // Rebuild index
    }
  }

  /** Check if dictionary is loaded and ready */
  public boolean isReady() {
    return !dictionary.isEmpty();
  }

  /** Clear all data and release resources */
  public void close() {
    dictionary.clear();
    dictionaryList.clear();
    ngramIndex.clear();
    prefixRules.clear();
    suffixRules.clear();
  }

  /** Helper class for scored suggestions */
  private static class ScoredWord {
    String word;
    int score;

    ScoredWord(String word, int score) {
      this.word = word;
      this.score = score;
    }
  }
}
