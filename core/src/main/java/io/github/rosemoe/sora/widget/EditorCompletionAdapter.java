package io.github.rosemoe.sora.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Spannable;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.ninjacoder.jgit.CircleDrawable;

import java.util.ArrayList;
import java.util.List;

import io.github.rosemoe.sora.data.CompletionItem;
import io.github.rosemoe.sora.widget.TextSummry.HTMLConstants;
import ir.ninjacoder.ghostide.core.databinding.OneUiBinding;
import ir.ninjacoder.ghostide.core.utils.AnimUtils;

public class EditorCompletionAdapter
    extends RecyclerView.Adapter<EditorCompletionAdapter.ViewHolder> {

  private EditorAutoCompleteWindow window;
  private List<CompletionItem> items = new ArrayList<>();
  private int currentPosition = -1;

  private HTMLConstants htmlconfig;
  private PopupWindow hoverPopup;
  private TextView popupTextView;
  private int currentPopupPosition = -1;

  public EditorCompletionAdapter() {
    htmlconfig = new HTMLConstants();
    try {
      popupTextView = new TextView(getContext());
      popupTextView.setBackgroundColor(Color.parseColor("#DD333333"));
      popupTextView.setTextColor(Color.WHITE);
      popupTextView.setPadding(40, 30, 40, 30);
      popupTextView.setMaxWidth(550);
      popupTextView.setTextSize(14);
      popupTextView.setElevation(20);
      hoverPopup =
          new PopupWindow(
              popupTextView,
              ViewGroup.LayoutParams.WRAP_CONTENT,
              ViewGroup.LayoutParams.WRAP_CONTENT);
      hoverPopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
      hoverPopup.setOutsideTouchable(true);
      hoverPopup.setFocusable(false);
    } catch (Exception ignored) {
    }
  }

  public void attachValues(
      @NonNull EditorAutoCompleteWindow window, @NonNull List<CompletionItem> items) {
    this.window = window;
    this.items = items;
    notifyDataSetChanged();
  }

  public void setCurrentPosition(int position) {
    int old = currentPosition;
    currentPosition = position;
    if (old != -1) notifyItemChanged(old);
    if (currentPosition != -1) notifyItemChanged(currentPosition);
  }

  @Override
  public int getItemCount() {
    return items.size();
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    OneUiBinding binding =
        OneUiBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
    View root = binding.getRoot();
    root.setTag(binding);
    return new ViewHolder(root);
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    View view = holder.itemView;
    bindView(view, position, position == currentPosition);
    view.setOnClickListener(
        v -> {
          if (window != null) window.select(position);
        });
  }

  private void bindView(View view, int position, boolean isCurrentCursorPosition) {
    OneUiBinding binding = (OneUiBinding) view.getTag();
    if (binding == null) return;

    TextView itemLabel = binding.itemLabel;
    TextView itemDesc = binding.itemDesc;
    TextView itemType = binding.itemType;
    ImageView itemIcon = binding.itemIcon;

    CompletionItem item = getItem(position);
    if (item == null) return;

    Spannable label =
        Spannable.Factory.getInstance().newSpannable(item.label != null ? item.label : "None");
    String prefix = getPrefix();
    if (prefix != null && !prefix.isEmpty()) {
      String userFilter;
      if (prefix.contains(".")) userFilter = prefix.substring(prefix.lastIndexOf('.') + 1);
      else if (prefix.contains("/")) userFilter = prefix.substring(prefix.lastIndexOf('/') + 1);
      else userFilter = prefix;
      setStrikeThrough(itemLabel, item.getDeprecated());
      if (item.label != null) {
        int index = TextUtils.indexOf(item.label, userFilter);
        if (index != -1) {
          label.setSpan(
              new ForegroundColorSpan(getThemeColor(EditorColorScheme.KEYWORD)),
              index,
              index + userFilter.length(),
              Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
          label.setSpan(
              new StyleSpan(Typeface.BOLD_ITALIC),
              index,
              index + userFilter.length(),
              Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
      }
    }
    itemLabel.setText(label);
    itemType.setText(item.desc != null ? item.desc : "");
    itemDesc.setText(item.commit != null ? item.commit : "");

    int textColor = getThemeColor(EditorColorScheme.ATTRIBUTE_VALUE);
    itemLabel.setTextColor(textColor);
    itemDesc.setTextColor(textColor);
    itemType.setTextColor(textColor);
    itemIcon.setPadding(9, 9, 9, 9);

    AnimUtils.Sacla(view);

    if (item.desc != null) {
      if (item.desc.equals(htmlconfig.HTMLTAG)) {
        itemDesc.setText(HtmlHelper.code(item.label != null ? item.label : ""));
      } else if (item.desc.equals(htmlconfig.CssColor)) {
        try {
          itemDesc.setTextColor(HtmlHelper.cssColor(item.label != null ? item.label : ""));
        } catch (Exception e) {
        }
      } else if (item.desc.equals(htmlconfig.PhpKeys)) {
        itemDesc.setText(HtmlHelper.getHelpPhp(item.label != null ? item.label : ""));
      }
    }

    int iconColor = getThemeColor(EditorColorScheme.AUTO_COMP_PANEL_CORNER);
    boolean isRandomColor = item.desc != null && item.desc.equals(htmlconfig.RandomColor);
    if (isRandomColor && item.label != null) {
      try {
        iconColor = Color.parseColor(item.label);
      } catch (Exception e) {
      }
    }

    try {
      if (isImage(item.label)) {
        Glide.with(itemIcon.getContext())
            .load(item.jdir)
            .circleCrop()
            .error(new CircleDrawable(iconColor, true, item.label != null ? item.label : ""))
            .into(itemIcon);
      } else if (isRandomColor) {
        itemIcon.setBackgroundColor(iconColor);
      } else if (item.desc != null && item.desc.equals(htmlconfig.CssColor) && item.label != null) {
        itemIcon.setBackground(
            new CircleDrawable(HtmlHelper.cssColor(item.label), true, item.label));
      } else {
        itemIcon.setBackground(
            new CircleDrawable(iconColor, true, item.label != null ? item.label : ""));
      }
    } catch (Exception ignored) {
    }

    view.setOnLongClickListener(
        v -> {
          if (hoverPopup != null && hoverPopup.isShowing() && currentPopupPosition == position) {
            hoverPopup.dismiss();
            return true;
          }
          if (hoverPopup != null && hoverPopup.isShowing()) {
            hoverPopup.dismiss();
          }
          int[] loc = new int[2];
          v.getLocationOnScreen(loc);
          float x = loc[0] + v.getWidth() / 2f;
          float y = loc[1] - 60;
          showPopup(v, position, x, y);
          return true;
        });
  }

  public int getItemHeight() {
    Context context = getContext();
    if (context == null) return 0;
    return (int)
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 45, context.getResources().getDisplayMetrics());
  }

  private void showPopup(View anchor, int position, float x, float y) {
    if (hoverPopup == null || popupTextView == null) return;
    CompletionItem item = getItem(position);
    if (item == null) return;
    StringBuilder sb = new StringBuilder();
    sb.append(item.label != null ? item.label : "?");
    if (item.desc != null && !item.desc.isEmpty()) sb.append("\n\n").append(item.desc);
    if (item.commit != null && !item.commit.isEmpty()) sb.append("\n\n").append(item.commit);
    if (item.jdir != null && !item.jdir.isEmpty()) sb.append("\n\n").append(item.jdir);
    popupTextView.setText(sb.toString());
    try {
      hoverPopup.showAtLocation(anchor, Gravity.NO_GRAVITY, (int) x, (int) y);
      currentPopupPosition = position;
      anchor.postDelayed(
          () -> {
            if (hoverPopup != null && hoverPopup.isShowing()) hoverPopup.dismiss();
          },
          4000);
    } catch (Exception ignored) {
    }
  }

  private GradientDrawable colorSet(String col) {
    GradientDrawable d = new GradientDrawable();
    try {
      d.setColor(ColorStateList.valueOf(Color.parseColor(col)));
    } catch (Exception e) {
      d.setColor(ColorStateList.valueOf(Color.GRAY));
    }
    d.setCornerRadius(30);
    return d;
  }

  private boolean isImage(String path) {
    if (path == null) return false;
    return path.endsWith(".png")
        || path.endsWith(".svg")
        || path.endsWith(".jpg")
        || path.endsWith(".gif");
  }

  private void setStrikeThrough(TextView textView, boolean strikeThrough) {
    if (strikeThrough)
      textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
    else textView.setPaintFlags(textView.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
  }

  public String getPrefix() {
    return window == null ? "" : window.getPrefix();
  }

  @NonNull
  protected EditorColorScheme getColorScheme() {
    return getEditor().getColorScheme();
  }

  protected int getThemeColor(int type) {
    return getColorScheme().getColor(type);
  }

  @NonNull
  protected Context getContext() {
    return window.getContext();
  }

  @NonNull
  protected CodeEditor getEditor() {
    return window.getEditor();
  }

  protected boolean isShowing() {
    return window != null && window.isShowing();
  }

  public CompletionItem getItem(int position) {
    return items.get(position);
  }

  static class ViewHolder extends RecyclerView.ViewHolder {
    ViewHolder(@NonNull View itemView) {
      super(itemView);
    }
  }
}
