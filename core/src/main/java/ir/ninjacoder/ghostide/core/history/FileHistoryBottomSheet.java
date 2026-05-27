package ir.ninjacoder.ghostide.core.history;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.color.MaterialColors;
import com.skydoves.powermenu.MenuAnimation;
import com.skydoves.powermenu.PowerMenu;
import com.skydoves.powermenu.PowerMenuItem;
import ir.ninjacoder.ghostide.core.databinding.BottomSheetFileHistoryBinding;
import ir.ninjacoder.ghostide.core.utils.ObjectUtils;
import ir.ninjacoder.prograsssheet.history.FileHistoryAdapter;
import ir.ninjacoder.prograsssheet.history.FileHistoryViewModel;
import ir.ninjacoder.prograsssheet.history.FileHistoryEntity;
import ir.ninjacoder.ghostide.core.utils.FileUtil;
import ir.ninjacoder.ghostide.core.marco.binder.bindchilder.GhostToast;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import ir.ninjacoder.ghostide.core.activities.FileManagerActivity;
import java.io.File;

// bottom_sheet_file_history.xml
public class FileHistoryBottomSheet extends BottomSheetDialogFragment {
  private BottomSheetFileHistoryBinding binding;
  private FileHistoryAdapter adapter;
  private FileHistoryViewModel viewModel;

  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    binding = BottomSheetFileHistoryBinding.inflate(inflater, container, false);
    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    adapter =
        new FileHistoryAdapter(
            path -> {
              if (FileUtil.isDirectory(path)) {
                
              } else {
                String parent = new File(path).getParent();
                if (parent != null && FileUtil.isDirectory(parent)) {
                  navigateToDirectoryWithHighlight(parent, path); // ✅ اینجا درسته
                } else {
                  GhostToast.showWarning(requireContext(), "Invalid path");
                }
              }
              dismiss();
            },
            (entity, position, anchor) -> showItemOptionsDialog(entity, position, anchor));

    binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
    binding.recyclerView.setAdapter(adapter);

    viewModel = new ViewModelProvider(requireActivity()).get(FileHistoryViewModel.class);
    viewModel
        .getHistoryList()
        .observe(
            getViewLifecycleOwner(),
            historyList -> {
              if (historyList == null || historyList.isEmpty()) {
                binding.recyclerView.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
              } else {
                binding.recyclerView.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
                adapter.submitList(historyList);
              }
            });

    // Search functionality
    binding.etSearch.addTextChangedListener(
        new TextWatcher() {
          @Override
          public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

          @Override
          public void onTextChanged(CharSequence s, int start, int before, int count) {}

          @Override
          public void afterTextChanged(Editable s) {

            adapter.filter(s.toString());
          }
        });

    // FAB clear all
    binding.fabClearAll.setOnClickListener(v -> confirmClearAll());
  }

  private void showItemOptionsDialog(FileHistoryEntity entity, int position, View v) {
    var menu = new PowerMenu.Builder(requireContext()).setIsMaterial(true).build();
    menu.addItem(new PowerMenuItem("Upadte"));
    menu.addItem(new PowerMenuItem("Delete"));
    menu.setShowBackground(false);
    menu.setMenuColor(MaterialColors.getColor(requireContext(), ObjectUtils.colorSurface, 0));
    menu.setAutoDismiss(true);
    menu.setTextColor(MaterialColors.getColor(requireContext(), ObjectUtils.colorOnSurface, 0));
    menu.setAnimation(MenuAnimation.DROP_DOWN);
    menu.setOnMenuItemClickListener(
        (d, c) -> {
          switch (d) {
            case 0 -> {
              viewModel.updateHistoryItem(entity);
              GhostToast.showSuccess(requireContext(), "Timestamp updated");
            }
            case 1 -> {
              viewModel.deleteHistoryItem(entity.getId());
              adapter.removeItem(position);
              GhostToast.showSuccess(requireContext(), "Item deleted");
            }
          }
        });
    menu.showAsDropDown(v);
  }

  private void confirmClearAll() {
    new MaterialAlertDialogBuilder(requireContext())
        .setTitle("Clear all history")
        .setMessage("Are you sure you want to delete all history items?")
        .setPositiveButton(
            "Yes",
            (d, w) -> {
              viewModel.clearHistory();
              GhostToast.showSuccess(requireContext(), "All history cleared");
            })
        .setNegativeButton("No", null)
        .show();
  }

  private void navigateToDirectoryWithHighlight(String dirPath, String filePath) {
    if (requireActivity() instanceof FileManagerActivity) {
      ((FileManagerActivity) requireActivity()).openDirAndHighlightFile(dirPath, filePath);
    }
  }

  @Override
  public void onDestroyView() {
    super.onDestroyView();
    binding = null;
  }
}
