package ir.ninjacoder.ghostide.core.viewmodel;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditorViewModel extends AndroidViewModel {

    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private MutableLiveData<String> plainTextLiveData = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    @Nullable private String currentFilePath;

    public EditorViewModel(@NonNull Application application) {
        super(application);
    }

    public void loadFile(@NonNull String filePath) {
        if (Boolean.TRUE.equals(isLoading.getValue())) return;
        isLoading.setValue(true);
        errorLiveData.setValue(null);
        currentFilePath = filePath;

        executor.execute(() -> {
            try {
                File file = new File(filePath);
                if (!file.exists()) {
                    postError("File not found: " + filePath);
                    return;
                }

                // خواندن سریع با بافر بزرگ
                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8), 32768)) {
                    char[] buffer = new char[8192];
                    int read;
                    while ((read = reader.read(buffer)) != -1) {
                        sb.append(buffer, 0, read);
                    }
                }

                final String content = sb.toString();
                mainHandler.post(() -> {
                    plainTextLiveData.setValue(content);
                    isLoading.setValue(false);
                });

            } catch (Exception e) {
                postError("Load error: " + e.getMessage());
            }
        });
    }

    public void saveFile(@NonNull Runnable onComplete) {
        if (currentFilePath == null) {
            onComplete.run();
            return;
        }
        executor.execute(() -> {
            String content = plainTextLiveData.getValue();
            if (content != null) {
                try (java.io.FileWriter writer = new java.io.FileWriter(currentFilePath)) {
                    writer.write(content);
                } catch (IOException e) {
                    postError("Save error: " + e.getMessage());
                }
            }
            mainHandler.post(onComplete);
        });
    }

    public void setText(String newText) {
        plainTextLiveData.setValue(newText);
    }

    public LiveData<String> getPlainText() {
        return plainTextLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }

    @Nullable
    public String getCurrentFilePath() {
        return currentFilePath;
    }

    public void setCurrentFilePath(@Nullable String path) {
        this.currentFilePath = path;
    }

    private void postError(String message) {
        mainHandler.post(() -> {
            errorLiveData.setValue(message);
            isLoading.setValue(false);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
        mainHandler.removeCallbacksAndMessages(null);
    }
}