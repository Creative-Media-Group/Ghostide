package ir.ninjacoder.ghostide.core.activities;

import android.os.Bundle;
import android.view.View;
import androidx.recyclerview.widget.LinearLayoutManager;
import ir.ninjacoder.ghostide.core.databinding.ActivityTrashBinding;
import ir.ninjacoder.ghostide.core.marco.binder.bindchilder.GhostToast;
import ir.ninjacoder.prograsssheet.fileinfo.CoroutineManager;
import ir.ninjacoder.prograsssheet.trash.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TrashActivity extends BaseCompat {

    private ActivityTrashBinding bind;
    private TrashAdapter adapter;
    private List<TrashItem> trashItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bind = ActivityTrashBinding.inflate(getLayoutInflater());
        setContentView(bind.getRoot());

        setSupportActionBar(bind.toolbar);
        setupRecyclerView();
        loadTrashedFiles();
    }

    private void setupRecyclerView() {
        adapter = new TrashAdapter(
                trashItems,
                new TrashAdapter.TrashActionListener() {
                    @Override
                    public void onRestore(TrashItem item) {
                        restoreFile(item);
                    }

                    @Override
                    public void onDeletePermanently(TrashItem item) {
                        deletePermanently(item);
                    }
                });

        bind.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        bind.recyclerView.setAdapter(adapter);
        bind.emptyView.hide();
    }

    private void loadTrashedFiles() {
        CoroutineManager.runOnIO(
                () -> {
                    List<File> files = TrashManager.getInstance().getTrashedFiles();
                    List<TrashItem> items = new ArrayList<>();
                    for (File f : files) {
                        String name = f.getName();
                        long timestamp = extractTimestamp(name);
                        String originalName = extractOriginalName(name);
                        items.add(new TrashItem(f, originalName, timestamp));
                    }
                    return items;
                },
                new CoroutineManager.CoroutineCallback<List<TrashItem>>() {
                    @Override
                    public void onSuccess(List<TrashItem> result) {
                        trashItems.clear();
                        trashItems.addAll(result);
                        adapter.notifyDataSetChanged();

                        if (trashItems.isEmpty()) {
                            bind.emptyView.show();   // نمایش EmptyState شیک
                            bind.recyclerView.setVisibility(View.GONE);
                        } else {
                            bind.emptyView.hide();
                            bind.recyclerView.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onError(Exception e) {
                        GhostToast.showError(TrashActivity.this, "Failed to load trash");
                        bind.emptyView.show();
                        bind.emptyView.setText("Error loading trash");
                        bind.recyclerView.setVisibility(View.GONE);
                    }
                });
    }

    private long extractTimestamp(String fileName) {
        String withoutExt = fileName.replace(".ghost_enc", "");
        int idx = withoutExt.indexOf('_');
        if (idx > 0) {
            try {
                return Long.parseLong(withoutExt.substring(0, idx));
            } catch (NumberFormatException e) {
                // ignore
            }
        }
        return System.currentTimeMillis();
    }

    private String extractOriginalName(String fileName) {
        String withoutExt = fileName.replace(".ghost_enc", "");
        int idx = withoutExt.indexOf('_');
        if (idx > 0 && idx + 1 < withoutExt.length()) {
            return withoutExt.substring(idx + 1);
        }
        return withoutExt;
    }

    private void restoreFile(TrashItem item) {
        // ساخت مسیر کامل اصلی: دایرکتوری والد فایل ترش + نام اصلی
        File trashFile = item.file;
        File parentDir = trashFile.getParentFile();
        String originalFullPath = new File(parentDir, item.originalName).getAbsolutePath();

        TrashManager.getInstance()
                .restoreFromTrash(
                        trashFile,
                        originalFullPath,
                        new TrashManager.RestoreCallback() {
                            @Override
                            public void onRestored() {
                                loadTrashedFiles();
                                GhostToast.showSuccess(TrashActivity.this, "File restored");
                            }

                            @Override
                            public void onError(Exception e) {
                                GhostToast.showError(TrashActivity.this, "Restore failed: " + e.getMessage());
                            }
                        });
    }

    private void deletePermanently(TrashItem item) {
        TrashManager.getInstance()
                .deletePermanently(
                        item.file,
                        new TrashManager.DeleteCallback() {
                            @Override
                            public void onDeleted() {
                                loadTrashedFiles();
                                GhostToast.showSuccess(TrashActivity.this, "Deleted permanently");
                            }

                            @Override
                            public void onError(Exception e) {
                                GhostToast.showError(TrashActivity.this, "Delete failed: " + e.getMessage());
                            }
                        });
    }
}