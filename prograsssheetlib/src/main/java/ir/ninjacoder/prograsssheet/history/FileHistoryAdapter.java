package ir.ninjacoder.prograsssheet.history;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.LayoutInflater;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.graphics.Color;
import android.text.style.BackgroundColorSpan;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import ir.ninjacoder.prograsssheet.databinding.ItemFileHistoryBinding;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FileHistoryAdapter extends RecyclerView.Adapter<FileHistoryAdapter.ViewHolder> {
  private List<FileHistoryEntity> historyList = new ArrayList<>();
  private List<FileHistoryEntity> filteredList = new ArrayList<>();
  private final OnItemClickListener clickListener;
  private final OnItemMoreClickListener moreClickListener;
  private String searchQuery = "";

  public interface OnItemClickListener {
    void onClick(String path);
  }

  public interface OnItemMoreClickListener {
    void onMoreClick(FileHistoryEntity entity, int position, View anchor);
  }

  public FileHistoryAdapter(
      OnItemClickListener clickListener, OnItemMoreClickListener moreClickListener) {
    this.clickListener = clickListener;
    this.moreClickListener = moreClickListener;
  }

  public void submitList(List<FileHistoryEntity> list) {
    this.historyList = list != null ? list : new ArrayList<>();
    filter(searchQuery);
  }

  public void filter(String query) {
    this.searchQuery = query;
    if (query == null || query.trim().isEmpty()) {
      filteredList = new ArrayList<>(historyList);
    } else {
      filteredList = new ArrayList<>();
      String lowerQuery = query.toLowerCase();
      for (FileHistoryEntity entity : historyList) {
        String path = entity.getPath();
        String name = new File(path).getName();
        if (name.toLowerCase().contains(lowerQuery) || path.toLowerCase().contains(lowerQuery)) {
          filteredList.add(entity);
        }
      }
    }
    notifyDataSetChanged();
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    ItemFileHistoryBinding binding =
        ItemFileHistoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
    return new ViewHolder(binding);
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    FileHistoryEntity entity = filteredList.get(position);
    String path = entity.getPath();
    String name = new File(path).getName();
    if (name.isEmpty()) name = path;

    if (searchQuery != null && !searchQuery.isEmpty()) {
      setHighlightSearchText(holder.binding.tvFileName, name, searchQuery);
      setHighlightSearchText(holder.binding.tvFilePath, path, searchQuery);
    } else {
      holder.binding.tvFileName.setText(name);
      holder.binding.tvFilePath.setText(path);
    }

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
    holder.binding.tvTimestamp.setText(sdf.format(new Date(entity.getTimestamp())));

    holder.itemView.setOnClickListener(v -> clickListener.onClick(path));
    holder.binding.ivMore.setOnClickListener(
        v -> moreClickListener.onMoreClick(entity, position, v));
  }

  @Override
  public int getItemCount() {
    return filteredList.size();
  }

  public void removeItem(int position) {
    if (position >= 0 && position < filteredList.size()) {
      filteredList.remove(position);
      notifyItemRemoved(position);
      notifyItemRangeChanged(position, getItemCount());
    }
  }

  void setHighlightSearchText(TextView textView, String fullText, String searchText) {
    if (searchText.isEmpty()) {
      textView.setText(fullText);
      return;
    }
    var spannableString = new SpannableString(fullText);
    int startPos = fullText.toLowerCase().indexOf(searchText.toLowerCase());
    int endPos = startPos + searchText.length();
    if (startPos != -1) {
      spannableString.setSpan(
          new ForegroundColorSpan(Color.BLACK),
          startPos,
          endPos,
          SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
      spannableString.setSpan(
          new BackgroundColorSpan(Color.parseColor("#FFFFE0B2")),
          startPos,
          endPos,
          SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
    textView.setText(spannableString);
  }

  static class ViewHolder extends RecyclerView.ViewHolder {
    ItemFileHistoryBinding binding;

    ViewHolder(ItemFileHistoryBinding binding) {
      super(binding.getRoot());
      this.binding = binding;
    }
  }
}
