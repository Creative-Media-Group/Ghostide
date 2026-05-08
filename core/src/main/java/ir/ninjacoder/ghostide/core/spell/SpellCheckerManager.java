package ir.ninjacoder.ghostide.core.spell;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.UserDictionary;
import android.view.textservice.SentenceSuggestionsInfo;
import android.view.textservice.SpellCheckerSession;
import android.view.textservice.SuggestionsInfo;
import android.view.textservice.TextInfo;
import android.view.textservice.TextServicesManager;
import com.blankj.utilcode.util.ThreadUtils;
import io.github.rosemoe.sora.diagnostics.Diagnostic;
import io.github.rosemoe.sora.diagnostics.DiagnosticsState;
import io.github.rosemoe.sora.widget.CodeEditor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import android.util.Log;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SpellCheckerManager implements SpellCheckerSession.SpellCheckerSessionListener {

  private CodeEditor editor;
  private SpellCheckerSession session;
  private boolean enabled;
  private boolean isOnlineAvailable = false;
  private Set<String> ignoredWords;
  private SharedPreferences prefs;
  private Map<Integer, String[]> suggestionMap;
  private SpellOfflineDatabase offlineDb;
  private boolean isOfflineDbReady = false;
  private HunspellSpellChecker hunspellChecker;
  private boolean isHunspellReady = false;

  public static final String SPELL_CHECK_TAG = "SPELL:";

  public SpellCheckerManager(CodeEditor editor) {
    this.editor = editor;
    this.ignoredWords = new HashSet<>();
    this.suggestionMap = new HashMap<>();
    this.enabled = true;
  }

  public void init(Context context) {
    prefs = context.getSharedPreferences("spell_checker", Context.MODE_PRIVATE);
    Set<String> saved = prefs.getStringSet("ignored_words", new HashSet<>());
    ignoredWords.addAll(saved);

    try {
      offlineDb = SpellOfflineDatabase.getInstance(context);
      SpellOfflineSeeder.seedIfNeeded(offlineDb, "en_US");
      SpellOfflineSeeder.seedPersianIfNeeded(offlineDb, "fa_IR");
      isOfflineDbReady = true;
    } catch (Exception e) {
      e.printStackTrace();
    }

    initHunspell(context);

    try {
      TextServicesManager tsm =
          (TextServicesManager) context.getSystemService(Context.TEXT_SERVICES_MANAGER_SERVICE);
      if (tsm != null) {
        session = tsm.newSpellCheckerSession(null, null, this, true);
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void initHunspell(Context context) {
    try {
      hunspellChecker = new HunspellSpellChecker();

      var dicStream = context.getAssets().open("index.dic");
      var affStream = context.getAssets().open("index.aff");

      hunspellChecker.loadDictionary(dicStream, affStream);
      isHunspellReady = true;

      dicStream.close();
      affStream.close();

      Log.d(
          "SpellChecker",
          "Hunspell dictionary loaded: " + hunspellChecker.getWordCount() + " words");
    } catch (Exception e) {
      android.util.Log.e("SpellChecker", "Failed to load Hunspell dictionary", e);
      isHunspellReady = false;
    }
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
    if (!enabled) {
      ThreadUtils.runOnUiThread(this::clearDiagnostics);
    }
  }

  public boolean isEnabled() {
    return enabled;
  }

  public boolean isHunspellReady() {
    return isHunspellReady;
  }

  public int getHunspellWordCount() {
    return hunspellChecker != null ? hunspellChecker.getWordCount() : 0;
  }

  public void checkSpelling() {
    ThreadUtils.runOnUiThreadDelayed(this::performCheck, 300);
  }

  private void performCheck() {
    if (!isEnabled()) return;
    String text = editor.getText().toString();
    if (text.isEmpty()) return;

    List<WordPos> words = extractWords(text);
    if (words.isEmpty()) return;

    List<WordPos> offlineMisspelled = new ArrayList<>();
    for (WordPos wp : words) {
      if (shouldSkipWord(wp.word)) continue;

      if (isHunspellReady && hunspellChecker.isWordExists(wp.word)) {
        continue;
      }

      if (isOfflineDbReady && offlineDb != null && offlineDb.isWordExists(wp.word)) {
        continue;
      }

      offlineMisspelled.add(wp);
    }

    if (session != null && !offlineMisspelled.isEmpty()) {
      isOnlineAvailable = true;
      TextInfo[] infos = new TextInfo[offlineMisspelled.size()];
      for (int i = 0; i < offlineMisspelled.size(); i++) {
        infos[i] = new TextInfo(offlineMisspelled.get(i).word);
      }
      try {
        session.getSentenceSuggestions(infos, 5);
      } catch (Exception e) {
        isOnlineAvailable = false;
        showOfflineDiagnostics(offlineMisspelled);
      }
    } else {
      showOfflineDiagnostics(offlineMisspelled);
    }
  }

  private void showOfflineDiagnostics(List<WordPos> misspelledWords) {
    ThreadUtils.runOnUiThread(
        () -> {
          clearDiagnostics();
          suggestionMap.clear();
          List<Diagnostic> diags = new ArrayList<>();

          for (WordPos wp : misspelledWords) {
            String[] suggestions = getSuggestionsForWord(wp.word);

            String msg = "Spelling: '" + wp.word + "'";

            if (suggestions.length > 0) {
              msg = msg + " -> ";
              for (int k = 0; k < suggestions.length; k++) {
                if (k > 0) msg = msg + ", ";
                msg = msg + suggestions[k];
              }
            }
            Diagnostic d =
                new Diagnostic(wp.start, wp.end, SPELL_CHECK_TAG + msg, DiagnosticsState.WARNING);
            diags.add(d);

            if (suggestions.length > 0) {
              suggestionMap.put(wp.start, suggestions);
            }
          }

          for (Diagnostic d : diags) {
            editor.addDiagnostic(d);
          }
        });
  }

  private String[] getSuggestionsForWord(String word) {
    if (isHunspellReady && hunspellChecker != null) {
      List<String> hunspellSuggestions = hunspellChecker.getSuggestions(word, 5);
      if (!hunspellSuggestions.isEmpty()) {
        return hunspellSuggestions.toArray(new String[0]);
      }
    }
    return new String[0];
  }

  private List<WordPos> extractWords(String text) {
    List<WordPos> list = new ArrayList<>();
    Pattern englishPattern = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]{1,}");
    Pattern persianPattern = Pattern.compile("[\\u0600-\\u06FF\\u0750-\\u077F]+");

    String[] lines = text.split("\n", -1);
    for (int line = 0; line < lines.length; line++) {
      Matcher englishMatcher = englishPattern.matcher(lines[line]);
      while (englishMatcher.find()) {
        String word = englishMatcher.group();
        if (shouldSkipWord(word)) continue;

        int start = editor.getText().getCharIndex(line, englishMatcher.start());
        int end = editor.getText().getCharIndex(line, englishMatcher.end());
        list.add(new WordPos(word, start, end));
      }

      Matcher persianMatcher = persianPattern.matcher(lines[line]);
      while (persianMatcher.find()) {
        String word = persianMatcher.group();
        if (word.length() <= 1) continue;
        if (ignoredWords.contains(word)) continue;

        int start = editor.getText().getCharIndex(line, persianMatcher.start());
        int end = editor.getText().getCharIndex(line, persianMatcher.end());
        list.add(new WordPos(word, start, end));
      }
    }
    return list;
  }

  private boolean shouldSkipWord(String word) {
    if (word.length() <= 1) return true;
    if (word.equals(word.toUpperCase()) && word.length() > 1) return true;
    if (ignoredWords.contains(word.toLowerCase())) return true;
    return false;
  }

  @Override
  public void onGetSuggestions(SuggestionsInfo[] results) {}

  @Override
  public void onGetSentenceSuggestions(SentenceSuggestionsInfo[] results) {
    if (!isEnabled() || results == null) return;

    ThreadUtils.runOnUiThread(
        () -> {
          clearDiagnostics();
          suggestionMap.clear();
          List<Diagnostic> diags = new ArrayList<>();
          String text = editor.getText().toString();
          List<WordPos> words = extractWords(text);

          for (int i = 0; i < results.length && i < words.size(); i++) {
            SentenceSuggestionsInfo si = results[i];
            if (si == null) continue;
            WordPos wp = words.get(i);

            for (int j = 0; j < si.getSuggestionsCount(); j++) {
              SuggestionsInfo sug = si.getSuggestionsInfoAt(j);
              if (sug != null
                  && (sug.getSuggestionsAttributes() & SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO)
                      != 0) {

                String[] arr = new String[sug.getSuggestionsCount()];
                for (int k = 0; k < sug.getSuggestionsCount(); k++) {
                  arr[k] = sug.getSuggestionAt(k);
                }

                String msg = "Spelling: '" + wp.word + "'";
                if (arr.length > 0) {
                  msg = msg + " -> ";
                  for (int k = 0; k < arr.length; k++) {
                    if (k > 0) msg = msg + ", ";
                    msg = msg + arr[k];
                  }
                }
                Diagnostic d =
                    new Diagnostic(
                        wp.start, wp.end, SPELL_CHECK_TAG + msg, DiagnosticsState.WARNING);
                diags.add(d);
                suggestionMap.put(wp.start, arr);
              }
            }
          }

          for (Diagnostic d : diags) {
            editor.addDiagnostic(d);
          }
        });
  }

  public String[] getSuggestionsForPosition(int position) {
    return suggestionMap.get(position);
  }

  public List<String> getDetailedSuggestions(String word) {
    if (isHunspellReady && hunspellChecker != null) {
      return hunspellChecker.getSuggestions(word, 10);
    }
    return new ArrayList<>();
  }

  public void addToIgnoreList(String word) {
    ignoredWords.add(word.toLowerCase());
    prefs.edit().putStringSet("ignored_words", ignoredWords).apply();
    checkSpelling();
  }

  public void removeFromIgnoreList(String word) {
    ignoredWords.remove(word.toLowerCase());
    prefs.edit().putStringSet("ignored_words", ignoredWords).apply();
    checkSpelling();
  }

  public void addToUserDictionary(Context context, String word) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
      UserDictionary.Words.addWord(context, word, 250, word, Locale.getDefault());
    }
    addToIgnoreList(word);
  }

  public void addToOfflineDatabase(String word, String locale) {
    if (isOfflineDbReady && offlineDb != null) {
      offlineDb.addCustomWord(word, 250, locale != null ? locale : "en_US");
      checkSpelling();
    }
  }

  public void addToHunspellDictionary(String word) {
    if (isHunspellReady && hunspellChecker != null) {
      hunspellChecker.addWord(word);
      checkSpelling();
    }
  }

  public void removeFromOfflineDatabase(String word) {
    if (isOfflineDbReady && offlineDb != null) {
      offlineDb.removeWord(word);
      checkSpelling();
    }
  }

  public List<SpellOfflineWord> getAllOfflineWords() {
    if (isOfflineDbReady && offlineDb != null) {
      return offlineDb.getAllWords();
    }
    return new ArrayList<>();
  }

  private void clearDiagnostics() {
    for (int line = 0; line < editor.getLineCount(); line++) {
      List<Diagnostic> diagnostics = new ArrayList<>(editor.getDiagnosticsForLine(line));
      for (Diagnostic d : diagnostics) {
        if (d.getText() != null && d.getText().startsWith(SPELL_CHECK_TAG)) {
          editor.removeDiagnostic(d);
        }
      }
    }
  }

  public void reloadHunspellDictionary(Context context) {
    if (hunspellChecker != null) {
      hunspellChecker.close();
    }
    initHunspell(context);
    checkSpelling();
  }

  public void destroy() {
    if (session != null) {
      session.close();
      session = null;
    }
    if (offlineDb != null) {
      offlineDb.close();
    }
    if (hunspellChecker != null) {
      hunspellChecker.close();
    }
  }

  private static class WordPos {
    String word;
    int start;
    int end;

    WordPos(String w, int s, int e) {
      word = w;
      start = s;
      end = e;
    }
  }
}
