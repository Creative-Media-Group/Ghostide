package ir.ninjacoder.ghostide.core.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import ir.ninjacoder.ghostide.core.model.SettingSearchModel;
import ir.ninjacoder.ghostide.core.utils.ObjectUtils;
import java.util.ArrayList;
import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.ViewHolder> {

  private List<SettingSearchModel> results = new ArrayList<>();
  private String currentQuery = "";
  private OnItemClickListener listener;

  public interface OnItemClickListener {
    void onItemClick(SettingSearchModel item);
  }

  public void setOnItemClickListener(OnItemClickListener listener) {
    this.listener = listener;
  }

  public void updateResults(List<SettingSearchModel> newResults, String query) {
    this.results = newResults != null ? newResults : new ArrayList<>();
    this.currentQuery = query != null ? query : "";
    notifyDataSetChanged();
  }

  public void clear() {
    this.results.clear();
    this.currentQuery = "";
    notifyDataSetChanged();
  }

  @Override
  public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
    View view =
        LayoutInflater.from(parent.getContext())
            .inflate(android.R.layout.simple_list_item_2, parent, false);
    return new ViewHolder(view);
  }

  @Override
  public void onBindViewHolder(ViewHolder holder, int position) {
    SettingSearchModel item = results.get(position);
    ObjectUtils.setHighlightSearchText(holder.text1, item.getTitle(), currentQuery);
    ObjectUtils.setHighlightSearchText(holder.text2, item.getDescription(), currentQuery);
    holder.itemView.setOnClickListener(v -> {
      if (listener != null) {
        listener.onItemClick(item);
      }
    });
  }

  @Override
  public int getItemCount() {
    return results.size();
  }

  public SettingSearchModel getItem(int position) {
    if (position >= 0 && position < results.size()) {
      return results.get(position);
    }
    return null;
  }

  static class ViewHolder extends RecyclerView.ViewHolder {
    TextView text1;
    TextView text2;

    ViewHolder(View itemView) {
      super(itemView);
      text1 = itemView.findViewById(android.R.id.text1);
      text2 = itemView.findViewById(android.R.id.text2);
    }
  }
}