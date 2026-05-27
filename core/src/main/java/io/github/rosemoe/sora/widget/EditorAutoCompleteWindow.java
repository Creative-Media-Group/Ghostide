package io.github.rosemoe.sora.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.ShapeAppearanceModel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import io.github.rosemoe.sora.data.CompletionItem;
import io.github.rosemoe.sora.interfaces.AutoCompleteProvider;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.Cursor;
import io.github.rosemoe.sora.text.TextAnalyzeResult;
import ir.ninjacoder.ghostide.core.R;

public class EditorAutoCompleteWindow extends EditorPopupWindow {

  private final CodeEditor mEditor;
  private final RecyclerView recyclerView;
  private final LinearProgressIndicator progress;
  private final CoordinatorLayout root;
  private final MaterialCardView card;
  private final GradientDrawable bg = new GradientDrawable();

  private EditorCompletionAdapter mAdapter;
  private AutoCompleteProvider mProvider;

  private String mLastPrefix = "";
  private long mRequestTime;
  private int mCurrent = -1;
  private int mMaxHeight;
  private boolean mCancelShowUp;
  private boolean mLoading;
  private final ExecutorService executor = Executors.newFixedThreadPool(5);
  private Future<?> runningTask;
  private long loadingStart;

  public EditorAutoCompleteWindow(CodeEditor editor) {
    super(editor, FEATURE_SCROLL_AS_CONTENT | FEATURE_SHOW_OUTSIDE_VIEW_ALLOWED);
    mEditor = editor;

    View v =
        LayoutInflater.from(editor.getContext()).inflate(R.layout.auto_textlayout, null, false);
    setContentView(v);

    root = v.findViewById(R.id.rootcoordinator);
    recyclerView = v.findViewById(R.id.auto_recyclerview);
    progress = v.findViewById(R.id.barText);
    card = v.findViewById(R.id.auto_card_view);

    applyColorScheme();
    root.setBackground(bg);
    card.setCardBackgroundColor(Color.TRANSPARENT);
    card.setStrokeWidth(0);
    recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    mAdapter = new EditorCompletionAdapter();
    if(mAdapter !=null) setAdapter(mAdapter);
    progress.setIndeterminate(true);
    progress.setWaveAmplitude(5);
    progress.setWavelength(2);
    progress.setTrackColor(getThemeColor(EditorColorScheme.AUTO_COMP_PANEL_CORNER));
    getPopup().setAnimationStyle(R.style.hso);
   
  }

  public void setAdapter(EditorCompletionAdapter adapter) {
    if (adapter != null) {
      mAdapter = adapter;
      recyclerView.setAdapter(adapter);
    }
  }

  public String getPrefix() {
    return mLastPrefix;
  }

  public int getCurrentPosition() {
    return mCurrent;
  }

  public void select() {
    select(mCurrent);
  }

  public void setItemClick() {
    select();
  }

  public boolean trySelect() {
    if (mAdapter == null || mAdapter.getItemCount() <= 0) return false;
    if (mCurrent == -1) {
      select(0);
    }
    return true;
  }

  public void setProvider(AutoCompleteProvider provider) {
    mProvider = provider;
  }

  public void setPrefix(String prefix) {
    if (mCancelShowUp || mProvider == null) return;
    if (prefix.equals(mLastPrefix)) return;

    mLastPrefix = prefix;
    mRequestTime = System.currentTimeMillis();
    setLoading(true);

    if (runningTask != null) runningTask.cancel(true);

    final long time = mRequestTime;
    final TextAnalyzeResult colors = mEditor.getTextAnalyzeResult();
    final int line = mEditor.getCursor().getLeftLine();
    final int col = mEditor.getCursor().getLeftColumn();

    runningTask =
        executor.submit(
            () -> {
              try {
                Thread.sleep(120);
                if (Thread.currentThread().isInterrupted()) return;
                List<CompletionItem> items =
                    mProvider.getAutoCompleteItems(prefix, colors, line, col);
                displayResults(items, time);
              } catch (InterruptedException ignored) {
              } catch (Exception e) {
                displayResults(new ArrayList<>(), time);
              }
            });
  }

  private synchronized void displayResults(List<CompletionItem> results, long time) {
    if (time != mRequestTime) return;
    mEditor.post(
        () -> {
          setLoading(false);
          if (results == null || results.isEmpty()) {
            mEditor.clearGhostText();
            hide();
            return;
          }
          // Fix: Check if adapter is null before using it
          if (mAdapter == null) {
            // No adapter set, cannot show completions
            hide();
            return;
          }
          mAdapter.attachValues(this, results);
          mCurrent = -1;
          mAdapter.setCurrentPosition(-1);
          int height = Math.min(mAdapter.getItemHeight() * results.size(), mMaxHeight);
          setSize(getWidth(), height);
          show();
          if (!results.isEmpty() && mLastPrefix != null && !mLastPrefix.isEmpty()) {
            CompletionItem firstItem = results.get(0);
            if (firstItem.label != null && firstItem.label.contains(mLastPrefix)) {
              String remaining = firstItem.label.substring(mLastPrefix.length());
              if (!remaining.isEmpty()) {
                mEditor.setGhostText(
                    mEditor.getCursor().getLeftLine(),
                    mEditor.getCursor().getLeftColumn(),
                    remaining);
              } else {
                mEditor.clearGhostText();
              }
            }
          }
        });
  }

  public void moveDown() {
    if (mAdapter == null || mCurrent + 1 >= mAdapter.getItemCount()) return;
    mCurrent++;
    mAdapter.setCurrentPosition(mCurrent);
    recyclerView.smoothScrollToPosition(mCurrent);
  }

  public void moveUp() {
    if (mAdapter == null || mCurrent <= 0) return;
    mCurrent--;
    mAdapter.setCurrentPosition(mCurrent);
    recyclerView.smoothScrollToPosition(mCurrent);
  }

  public void select(int pos) {
    // Fix: Check adapter null before using it
    if (mAdapter == null) return;
    if (pos < 0) {
    //  mEditor.getCursor().onCommitText("\n");
      return;
    }
    CompletionItem item = mAdapter.getItem(pos);
    Cursor c = mEditor.getCursor();
    if (!c.isSelected()) {
      mCancelShowUp = true;
      int len = mLastPrefix.length();
      if (mLastPrefix.contains(".")) {
        len -= mLastPrefix.lastIndexOf('.') + 1;
      }
      mEditor
          .getText()
          .delete(c.getLeftLine(), c.getLeftColumn() - len, c.getLeftLine(), c.getLeftColumn());
      c.onCommitText(item.commit);
      if (item.cursorOffset != item.commit.length()) {
        int delta = item.commit.length() - item.cursorOffset;
        int newPos = Math.max(c.getLeft() - delta, 0);
        CharPosition cp = c.getIndexer().getCharPosition(newPos);
        mEditor.setSelection(cp.line, cp.column);
      }
      mCancelShowUp = false;
    }
    hide();
  }

  public void setLoading(boolean state) {
    mLoading = state;
    if (state) {
      loadingStart = SystemClock.uptimeMillis();
      mEditor.postDelayed(
          () -> {
            if (mLoading && SystemClock.uptimeMillis() - loadingStart > 150) {
              progress.setVisibility(View.VISIBLE);
            }
          },
          150);
    } else {
      progress.setVisibility(View.GONE);
    }
  }

  public void applyColorScheme() {
    bg.setShape(GradientDrawable.RECTANGLE);
    bg.setCornerRadius(55);
    bg.setColor(getThemeColor(EditorColorScheme.AUTO_COMP_PANEL_BG));
    bg.setStroke(2, getThemeColor(EditorColorScheme.AUTO_COMP_PANEL_CORNER));
  }

  public CompletionItem getFirstItem() {
    if (mAdapter == null || mAdapter.getItemCount() == 0) return null;
    return mAdapter.getItem(0);
  }

  protected MaterialShapeDrawable colorAccentDialog() {
    MaterialShapeDrawable d =
        new MaterialShapeDrawable(
            ShapeAppearanceModel.builder().setAllCorners(CornerFamily.ROUNDED, 20f).build());
    d.setFillColor(ColorStateList.valueOf(getThemeColor(EditorColorScheme.AUTO_COMP_PANEL_BG)));
    d.setStroke(
        2f, ColorStateList.valueOf(getThemeColor(EditorColorScheme.AUTO_COMP_PANEL_CORNER)));
    return d;
  }

  protected int getThemeColor(int type) {
    return mEditor.getColorScheme().getColor(type);
  }

  public Context getContext() {
    return mEditor.getContext();
  }

  public void setMaxHeight(int h) {
    mMaxHeight = h;
  }

  public void hide() {
    super.dismiss();
    mEditor.clearGhostText();
  }

  public void cancelCompletion() {
    mLastPrefix = "";
    mRequestTime = -1;
    mCurrent = -1;
    mLoading = false;
    progress.setVisibility(View.GONE);
    if (runningTask != null) {
      runningTask.cancel(true);
      runningTask = null;
    }
    if (mAdapter != null) {
      mAdapter.attachValues(this, new ArrayList<>());
    }
    hide();
  }
}