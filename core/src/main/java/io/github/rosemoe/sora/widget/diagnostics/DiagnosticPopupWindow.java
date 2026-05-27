package io.github.rosemoe.sora.widget.diagnostics;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.EditorColorScheme;
import io.github.rosemoe.sora.widget.EditorPopupWindow;
import io.github.rosemoe.sora.diagnostics.Diagnostic;
import ir.ninjacoder.ghostide.core.R;
import ir.ninjacoder.ghostide.core.utils.ObjectUtils;
import java.util.List;
import java.util.ArrayList;

public class DiagnosticPopupWindow extends EditorPopupWindow {

  private final CodeEditor mEditor;
  private final Handler uiHandler;
  private MaterialCardView card;
  private MarkDownTextView diagnosticText;
  private TextView actionButton;
  private ScrollView scrollView;
  private View rootView;
  private List<Diagnostic> currentDiagnostics = new ArrayList<>();
  private boolean isViewPrepared = false;

  public DiagnosticPopupWindow(CodeEditor mEditor) {
    super(mEditor, FEATURE_SCROLL_AS_CONTENT | FEATURE_SHOW_OUTSIDE_VIEW_ALLOWED);
    this.mEditor = mEditor;
    this.uiHandler = new Handler(Looper.getMainLooper());
    subscribeEditorEvents();
    getPopup().setOutsideTouchable(true);
    getPopup().setFocusable(false);
    getPopup().setElevation(mEditor.getDpUnit() * 8);
    getPopup().setClippingEnabled(false);
  }

  private void prepareViewIfNeeded() {
    if (isViewPrepared) return;
    if (Looper.myLooper() != Looper.getMainLooper()) {
      uiHandler.post(this::prepareViewIfNeeded);
      return;
    }
    rootView =
        LayoutInflater.from(mEditor.getContext())
            .inflate(R.layout.diagnostic_popup_layout, null, false);
    setContentView(rootView);
    card = rootView.findViewById(R.id.diagnostic_card);
    diagnosticText = rootView.findViewById(R.id.diagnostic_text);
    actionButton = rootView.findViewById(R.id.action_button);
    scrollView = rootView.findViewById(R.id.scroll_view);
    applyColorScheme();
    setupActionButton();
    isViewPrepared = true;
  }

  private void setupActionButton() {
    if (!currentDiagnostics.isEmpty()) {
      var fixitem = currentDiagnostics.get(0).getFix();
      if (fixitem != null) {
        actionButton.setText(fixitem.title);
        actionButton.setOnClickListener(fixitem.click);
        actionButton.setVisibility(View.VISIBLE);
      } else {
        actionButton.setVisibility(View.GONE);
      }
    }
  }

  private float[] getErrorPosition(int start, int end) {
    try {
      int line = mEditor.getCursor().getLeftLine();
      int column = start - mEditor.getCursor().getLeftColumn();

      float scrollX = mEditor.getScrollX();
      float scrollY = mEditor.getScrollY();

      float x = mEditor.getOffsetX() - scrollX;
      float y = mEditor.getRowHeight() * line - scrollY;
      y += mEditor.getRowHeight();

      return new float[] {x, y};
    } catch (Exception e) {
      return new float[] {0, 0};
    }
  }

  public void showAtPosition(List<Diagnostic> diagnostics, float screenX, float screenY) {
    if (Looper.myLooper() != Looper.getMainLooper()) {
      uiHandler.post(() -> showAtPosition(diagnostics, screenX, screenY));
      return;
    }
    if (diagnostics == null || diagnostics.isEmpty()) {
      dismiss();
      return;
    }
    currentDiagnostics.clear();
    currentDiagnostics.addAll(diagnostics);
    prepareViewIfNeeded();
    if (!isViewPrepared || diagnosticText == null || rootView == null) return;
    if (getPopup().getContentView() != rootView) {
      setContentView(rootView);
    }

    Diagnostic mainDiagnostic = diagnostics.get(0);
    addDiagnosticView(mainDiagnostic);
    setupActionButton();
    applyColorScheme();

    float[] pos = getErrorPosition(mainDiagnostic.getStart(), mainDiagnostic.getEnd());
    float finalX = pos[0];
    float finalY = pos[1];

    rootView.measure(
        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
    int width = rootView.getMeasuredWidth();
    int height = rootView.getMeasuredHeight();
    int maxWidth = (int) (mEditor.getWidth() * 0.8);
    int maxHeight = (int) (mEditor.getHeight() * 0.6);
    width = Math.min(Math.max(width, (int) (mEditor.getDpUnit() * 200)), maxWidth);
    height = Math.min(Math.max(height, (int) (mEditor.getDpUnit() * 80)), maxHeight);
    setSize(width, height);

    if (finalX + width > mEditor.getWidth()) {
      finalX = finalX - width;
    }
    finalX = Math.max(0, finalX);

    if (finalY + height > mEditor.getHeight()) {
      finalY =
          mEditor.getRowHeight() * (mEditor.getCursor().getIndexer().getCharLine(mainDiagnostic.getStart()))
              - height
              - mEditor.getScrollY();
    }
    finalY = Math.max(mEditor.getRowHeight() * 0.5f, finalY);

    if (mEditor.getTextActionWindow().isShowing() || mEditor.getAutoCompleteWindow().isShowing()) {
      dismiss();
      return;
    }
    setLocationAbsolutely((int) finalX, (int) finalY);
    show();
  }

  private void addDiagnosticView(Diagnostic diagnostic) {
    diagnosticText.setMarkdown(diagnostic.getText());

    int textColor;
    switch (diagnostic.getState()) {
      case ERROR:
        textColor = Color.parseColor("#FFCBCB");
        break;
      case WARNING:
        textColor = Color.parseColor("#F6C59A");
        break;
      case TYPO:
        textColor = Color.parseColor("#A2FBA7");
        break;
      case DEPRECATED:
        textColor = Color.parseColor("#D5D5D5");
        break;
      case UNUSED:
        textColor = Color.parseColor("#E3B4FF");
        break;
      case UNUSEDWAVE:
        textColor = Color.parseColor("#B6F9FF");
        break;
      case SPELLMOD:
        textColor = Color.parseColor("#D8FFDA");
        break;
      case NONE:
      default:
        textColor = MaterialColors.getColor(diagnosticText, ObjectUtils.colorOnSurface);
        break;
    }
    diagnosticText.setTextColor(textColor);
  }

  public void applyColorScheme() {
    if (card == null) return;

    int colorBackground;
    int colorStroke;

    if (currentDiagnostics.isEmpty()) {
      colorBackground = mEditor.getColorScheme().getColor(EditorColorScheme.AUTO_COMP_PANEL_BG);
      colorStroke = mEditor.getColorScheme().getColor(EditorColorScheme.AUTO_COMP_PANEL_CORNER);
    } else {
      switch (currentDiagnostics.get(0).getState()) {
        case ERROR:
          colorBackground = Color.parseColor("#FF0000");
          colorStroke = Color.parseColor("#FFBEBE");
          break;
        case WARNING:
          colorBackground = Color.parseColor("#FFD13D");
          colorStroke = Color.parseColor("#FFEDB3");
          break;
        case TYPO:
          colorBackground = Color.parseColor("#00C30F");
          colorStroke = Color.parseColor("#C6FFC9");
          break;
        case DEPRECATED:
          colorBackground = Color.parseColor("#6F6F6F");
          colorStroke = Color.parseColor("#D5D5D5");
          break;
        case UNUSED:
          colorBackground = Color.parseColor("#B200CB");
          colorStroke = Color.parseColor("#E5ABEF");
          break;
        case UNUSEDWAVE:
          colorBackground = Color.parseColor("#69DDEC");
          colorStroke = Color.parseColor("#D5F1F5");
          break;
        case SPELLMOD:
          colorBackground = Color.parseColor("#00A908");
          colorStroke = Color.parseColor("#E2FFE4");
          break;
        case NONE:
        default:
          colorBackground = mEditor.getColorScheme().getColor(EditorColorScheme.AUTO_COMP_PANEL_BG);
          colorStroke = mEditor.getColorScheme().getColor(EditorColorScheme.AUTO_COMP_PANEL_CORNER);
          break;
      }
    }

    card.setCardBackgroundColor(colorStroke);
    card.setStrokeColor(colorBackground);
    card.setStrokeWidth((int) mEditor.getDpUnit());
    card.setRadius(mEditor.getDpUnit() * 8);
  }

  private void subscribeEditorEvents() {
    mEditor.subscribeEvent(
        ContentChangeEvent.class,
        (event, v) -> {
          if (event.getAction() == ContentChangeEvent.ACTION_SET_NEW_TEXT) {
            dismiss();
          }
        });
  }

  @Override
  public void dismiss() {
    if (Looper.myLooper() != Looper.getMainLooper()) {
      uiHandler.post(this::dismiss);
      return;
    }
    super.dismiss();
    currentDiagnostics.clear();
  }

  public List<Diagnostic> getCurrentDiagnostics() {
    return new ArrayList<>(currentDiagnostics);
  }

  public Diagnostic getCurrentDiagnostic() {
    return currentDiagnostics.isEmpty() ? null : currentDiagnostics.get(0);
  }
}
