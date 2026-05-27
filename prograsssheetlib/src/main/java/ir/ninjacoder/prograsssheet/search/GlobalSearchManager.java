package ir.ninjacoder.prograsssheet.search;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import ir.ninjacoder.prograsssheet.search.interfaces.SearchListener;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GlobalSearchManager {

  private ExecutorService executor;
  private Handler mainHandler;
  private volatile boolean stopSearch = false;
  private int totalFiles = 0;
  private int scannedFiles = 0;

  public GlobalSearchManager() {
    this.executor = Executors.newFixedThreadPool(2);
    this.mainHandler = new Handler(Looper.getMainLooper());
  }

  public void search(
      String rootPath,
      String query,
      boolean regexMode,
      boolean caseSensitive,
      boolean searchInFiles,
      boolean searchInFolders,
      boolean searchInHidden,
      boolean searchInContent, // اضافه شد
      SearchListener listener) {

    stopSearch = false;
    totalFiles = 0;
    scannedFiles = 0;

    executor.execute(
        () -> {
          mainHandler.post(listener::onSearchStarted);
          try {
            totalFiles = countFiles(new File(rootPath), searchInHidden);
            Log.d("GlobalSearchManager", "Total files/folders: " + totalFiles);

            List<HashMap<String, Object>> results = new ArrayList<>();
            Pattern pattern = null;
            if (regexMode) {
              int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
              pattern = Pattern.compile(query, flags);
            }

            performSearch(
                new File(rootPath),
                query,
                pattern,
                regexMode,
                caseSensitive,
                searchInFiles,
                searchInFolders,
                searchInHidden,
                searchInContent,
                results,
                listener);

            if (!stopSearch) {
              mainHandler.post(() -> listener.onSearchCompleted(results));
            }
          } catch (Exception e) {
            Log.e("GlobalSearchManager", "Search error", e);
            mainHandler.post(() -> listener.onError(e.getMessage()));
          }
        });
  }

  private int countFiles(File directory, boolean includeHidden) {
    if (stopSearch) return 0;
    int count = 0;
    File[] files = directory.listFiles();
    if (files == null) return 0;
    for (File file : files) {
      if (stopSearch) break;
      if (!includeHidden && file.isHidden()) continue;
      count++;
      if (file.isDirectory()) {
        count += countFiles(file, includeHidden);
      }
    }
    return count;
  }

  private void performSearch(
      File directory,
      String query,
      Pattern pattern,
      boolean regexMode,
      boolean caseSensitive,
      boolean searchInFiles,
      boolean searchInFolders,
      boolean searchInHidden,
      boolean searchInContent,
      List<HashMap<String, Object>> results,
      SearchListener listener) {

    if (stopSearch) return;
    File[] files = directory.listFiles();
    if (files == null) return;

    for (File file : files) {
      if (stopSearch) break;
      scannedFiles++;
      if (scannedFiles % 100 == 0) {
        int finalScanned = scannedFiles;
        mainHandler.post(() -> listener.onProgress(finalScanned, totalFiles));
      }

      if (!searchInHidden && file.isHidden()) continue;

      String fileName = file.getName();
      String filePath = file.getAbsolutePath();
      boolean isMatch = false;
      boolean contentMatched = false;
      List<SearchGlobalText.MatchLine> matchedLines = null;
      if (regexMode && pattern != null) {
        isMatch = pattern.matcher(fileName).find();
      } else {
        isMatch =
            caseSensitive
                ? fileName.contains(query)
                : fileName.toLowerCase().contains(query.toLowerCase());
      }
      if (!isMatch && searchInContent && !file.isDirectory()) {
        boolean[] stopFlag = new boolean[] {stopSearch};
        SearchGlobalText.SearchResult res =
            SearchGlobalText.searchInFile(file, query, regexMode, caseSensitive, stopFlag);
        if (res.found) {
          contentMatched = true;
          matchedLines = res.matchedLines;
        }
      }

      if (isMatch || contentMatched) {
        boolean isDirectory = file.isDirectory();
        if ((isDirectory && searchInFolders) || (!isDirectory && searchInFiles)) {
          HashMap<String, Object> result = new HashMap<>();
          result.put("path", filePath);
          result.put("name", fileName);
          result.put("isDirectory", isDirectory);
          result.put("size", file.length());
          result.put("lastModified", file.lastModified());
          result.put("parent", file.getParent());
          if (contentMatched) {
            result.put("contentMatched", true);
            result.put("matchedLines", matchedLines);
          }
          results.add(result);
          mainHandler.post(() -> listener.onFileFound(result));
        }
      }

      if (file.isDirectory()) {
        performSearch(
            file,
            query,
            pattern,
            regexMode,
            caseSensitive,
            searchInFiles,
            searchInFolders,
            searchInHidden,
            searchInContent,
            results,
            listener);
      }
    }
  }

  public void stop() {
    stopSearch = true;
  }

  public void destroy() {
    stop();
    if (executor != null) {
      executor.shutdownNow();
    }
  }
}
