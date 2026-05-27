package ir.ninjacoder.prograsssheet.trash;

import android.os.Environment;
import java.io.File;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import ir.ninjacoder.prograsssheet.fileinfo.CoroutineManager;

public class TrashManager {

  private static final String TRASH_FOLDER = ".ghost_trash";
  private static final String ENCRYPTED_EXT = ".ghost_enc";
  private static TrashManager instance;

  private TrashManager() {}

  public static TrashManager getInstance() {
    if (instance == null) {
      instance = new TrashManager();
    }
    return instance;
  }

  private String getTrashPath() {
    String base = Environment.getExternalStorageDirectory().getAbsolutePath();
    if (!base.endsWith("/")) base += "/";
    return base + "GhostWebIDE/" + TRASH_FOLDER;
  }

  public interface TrashCallback {
    void onMoved(File trashFile);

    void onError(Exception e);
  }

  public interface RestoreCallback {
    void onRestored();

    void onError(Exception e);
  }

  public interface DeleteCallback {
    void onDeleted();

    void onError(Exception e);
  }

  public void moveToTrash(String filePath, TrashCallback callback) {
    CoroutineManager.runOnIO(
        () -> {
          File trashDir = new File(getTrashPath());
          if (!trashDir.exists()) {
            trashDir.mkdirs();

            // فایل nomedia که توی گالری نشون نده
            try {
              new File(trashDir, ".nomedia").createNewFile();
            } catch (Exception ignored) {
            }
          }

          File sourceFile = new File(filePath);
          String trashName =
              System.currentTimeMillis() + "_" + sourceFile.getName() + ENCRYPTED_EXT;
          File tempFile = new File(trashDir, trashName);

          CryptoManager.encryptFile(
              sourceFile,
              tempFile,
              new CryptoManager.CryptoCallback() {
                @Override
                public void onSuccess(File encryptedFile) {
                  File file = new File(sourceFile.getAbsolutePath());
                  file.delete();
                  if (callback != null) callback.onMoved(encryptedFile);
                }

                @Override
                public void onError(Exception e) {
                  if (callback != null) callback.onError(e);
                }
              });

          return null;
        },
        new CoroutineManager.CoroutineCallback<Void>() {
          @Override
          public void onSuccess(Void result) {}

          @Override
          public void onError(Exception e) {
            if (callback != null) callback.onError(e);
          }
        });
  }

  public void restoreFromTrash(File trashFile, String originalPath, RestoreCallback callback) {
    CoroutineManager.runOnIO(
        () -> {
          File tempFile = new File(originalPath + ".temp");

          CryptoManager.decryptFile(
              trashFile,
              tempFile,
              new CryptoManager.DecryptCallback() {
                @Override
                public void onSuccess(File decryptedFile) {
                  if (decryptedFile.renameTo(new File(originalPath))) {
                    File file = new File(trashFile.getAbsolutePath());
                    file.delete();
                    if (callback != null) callback.onRestored();
                  } else {
                    if (callback != null) callback.onError(new Exception("Restore failed"));
                  }
                }

                @Override
                public void onError(Exception e) {
                  if (callback != null) callback.onError(e);
                }
              });
        },
        new CoroutineManager.ErrorCallback() {
          @Override
          public void onSuccess() {}

          @Override
          public void onError(Exception e) {
            if (callback != null) callback.onError(e);
          }
        });
  }

  public void deletePermanently(File trashFile, DeleteCallback callback) {
    CoroutineManager.runOnIO(
        () -> {
          File file = new File(trashFile.getAbsolutePath());
          file.delete();
        },
        new CoroutineManager.ErrorCallback() {
          @Override
          public void onSuccess() {
            if (callback != null) callback.onDeleted();
          }

          @Override
          public void onError(Exception e) {
            if (callback != null) callback.onError(e);
          }
        });
  }

  public void scheduleAutoClean(long delayHours, long maxSizeMB) {
    CoroutineManager.runOnIO(
        () -> {
          while (true) {
            try {
              TimeUnit.HOURS.sleep(delayHours);
              cleanTrash(maxSizeMB);
            } catch (InterruptedException e) {
              break;
            }
          }
        });
  }

  private void cleanTrash(long maxSizeMB) {
    File trashDir = new File(getTrashPath());
    if (!trashDir.exists()) return;

    File[] files = trashDir.listFiles();
    if (files == null) return;

    long totalSize = 0;
    for (File f : files) {
      totalSize += f.length();
    }

    long maxBytes = maxSizeMB * 1024 * 1024;
    if (totalSize > maxBytes) {
      for (File f : files) {
        if (System.currentTimeMillis() - f.lastModified() > TimeUnit.DAYS.toMillis(7)) {
          File file = new File(f.getAbsolutePath());
          file.delete();
        }
      }
    }
  }

  public List<File> getTrashedFiles() {
    File trashDir = new File(getTrashPath());
    if (!trashDir.exists()) return new ArrayList<>();
    File[] files = trashDir.listFiles((dir, name) -> name.endsWith(ENCRYPTED_EXT));
    return files != null ? Arrays.asList(files) : new ArrayList<>();
  }
}
