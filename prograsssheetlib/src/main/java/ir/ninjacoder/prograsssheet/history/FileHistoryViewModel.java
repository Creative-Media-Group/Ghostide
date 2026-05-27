package ir.ninjacoder.prograsssheet.history;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;

public class FileHistoryViewModel extends AndroidViewModel {
  private final FileHistoryRepository repository;
  private final LiveData<List<FileHistoryEntity>> historyList;

  public FileHistoryViewModel(Application application) {
    super(application);
    repository = new FileHistoryRepository(application);
    historyList = repository.getRecentHistory();
  }

  public LiveData<List<FileHistoryEntity>> getHistoryList() {
    return historyList;
  }

  public void addHistory(String path) {
    repository.addHistory(path);
  }

  public void clearHistory() {
    repository.clearHistory();
  }

  public void deleteHistoryItem(long id) {
    repository.deleteHistoryItem(id);
  }

  public void updateHistoryItem(FileHistoryEntity entity) {
    repository.updateHistoryItem(entity);
  }
}
