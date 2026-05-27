package ir.ninjacoder.prograsssheet.history;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FileHistoryRepository {
  private final FileHistorySQLiteHelper dbHelper;
  private final ExecutorService executor = Executors.newSingleThreadExecutor();
  private final MutableLiveData<List<FileHistoryEntity>> historyLiveData = new MutableLiveData<>();

  public FileHistoryRepository(Context context) {
    dbHelper = new FileHistorySQLiteHelper(context.getApplicationContext());
    loadHistory();
  }

  private void loadHistory() {
    executor.execute(() -> {
      List<FileHistoryEntity> list = dbHelper.getRecentHistory();
      historyLiveData.postValue(list);
    });
  }

  public LiveData<List<FileHistoryEntity>> getRecentHistory() {
    return historyLiveData;
  }

  public void addHistory(String path) {
    executor.execute(
        () -> {
          dbHelper.insert(path, System.currentTimeMillis());
          dbHelper.trimHistory();
          loadHistory();
        });
  }

  public void clearHistory() {
    executor.execute(() -> {
      dbHelper.clearHistory();
      loadHistory();
    });
  }

  public void deleteHistoryItem(long id) {
    executor.execute(() -> {
      dbHelper.deleteById(id);
      loadHistory();
    });
  }

  public void updateHistoryItem(FileHistoryEntity entity) {
    executor.execute(
        () -> {
          entity.setTimestamp(System.currentTimeMillis());
          dbHelper.update(entity);
          dbHelper.trimHistory();
          loadHistory();
        });
  }
}