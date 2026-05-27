package ir.ninjacoder.prograsssheet.trash;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import ir.ninjacoder.prograsssheet.R;

public class TrashAdapter extends RecyclerView.Adapter<TrashAdapter.ViewHolder> {
  private List<TrashItem> items;
  private TrashActionListener listener;
  private SimpleDateFormat dateFormat =
      new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

  public interface TrashActionListener {
    void onRestore(TrashItem item);

    void onDeletePermanently(TrashItem item);
  }

  public TrashAdapter(List<TrashItem> items, TrashActionListener listener) {
    this.items = items;
    this.listener = listener;
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    return new ViewHolder(
        LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trash, parent, false));
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    TrashItem item = items.get(position);
    holder.tvName.setText(item.originalName);
    holder.tvDate.setText("Deleted: " + dateFormat.format(new Date(item.timestamp)));
    holder.btnRestore.setOnClickListener(v -> listener.onRestore(item));
    holder.btnDelete.setOnClickListener(v -> listener.onDeletePermanently(item));
  }

  @Override
  public int getItemCount() {
    return items.size();
  }

  static class ViewHolder extends RecyclerView.ViewHolder {
    TextView tvName, tvDate;
    ImageButton btnRestore, btnDelete;

    ViewHolder(@NonNull View itemView) {
      super(itemView);
      tvName = itemView.findViewById(R.id.tv_trash_name);
      tvDate = itemView.findViewById(R.id.tv_trash_date);
      btnRestore = itemView.findViewById(R.id.btn_restore);
      btnDelete = itemView.findViewById(R.id.btn_delete);
    }
  }
}
