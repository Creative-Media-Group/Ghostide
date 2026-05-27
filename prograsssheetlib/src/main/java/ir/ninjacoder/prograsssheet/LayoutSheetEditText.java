package ir.ninjacoder.prograsssheet;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.StringRes;

import com.google.android.material.textfield.TextInputLayout;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ir.ninjacoder.prograsssheet.databinding.LayoutEdittextSheetBinding;
import ir.ninjacoder.prograsssheet.enums.StateInputType;
import ir.ninjacoder.prograsssheet.interfaces.OnLineNumberEvent;

public class LayoutSheetEditText implements TextWatcher {

  private Context context;
  private LayoutEdittextSheetBinding bind;
  private Sheet dialog;
  private SharedPreferences prf;
  private boolean isAnim = false;
  private boolean autoSaveEnabled = true;  // پرچم کنترل ذخیره خودکار
  private String prefsKey = "default_edit_text_key"; // کلید قابل تنظیم
  private StateInputType input = StateInputType.TEXT;

  public LayoutSheetEditText(Context context) {
    this.context = context;
    bind = LayoutEdittextSheetBinding.inflate(LayoutInflater.from(context));
    dialog = new Sheet(context);
    prf = context.getSharedPreferences("edit_text_prefs", Context.MODE_PRIVATE);
    bind.etanim.addTextChangedListener(this);
    bind.etanim.setText(loadSavedText());
    applyInputType();
    setIsAnim(true);
    bind.btnok.setEnabled(!isEmptyText());
  }

  // اعمال InputType بر اساس وضعیت فعلی
  private void applyInputType() {
    EditText et = bind.etanim;
    switch (input) {
      case TEXT:
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        break;
      case NUMBER:
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        break;
      case PASSWORD:
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        break;
      case NUMBERDECIMAL:
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        break;
      case NUMBERSIGNED:
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        break;
      default:
        et.setInputType(InputType.TYPE_CLASS_TEXT);
    }
  }

  public LayoutSheetEditText setTitle(@StringRes int title) {
    bind.title.setText(title);
    return this;
  }

  public LayoutSheetEditText setTitle(String title) {
    bind.title.setText(title);
    return this;
  }

  public LayoutSheetEditText setokClick(View.OnClickListener click) {
    bind.btnok.setOnClickListener(click);
    return this;
  }

  public LayoutSheetEditText setnoClick(View.OnClickListener click) {
    bind.btnno.setOnClickListener(click);
    return this;
  }
  
  public void setSaveText(boolean d){}

  public Button getButtonOk() {
    return bind.btnok;
  }

  public Button getButtonNo() {
    return bind.btnno;
  }

  public TextInputLayout getInputLayout() {
    return bind.editors;
  }

  public LayoutSheetEditText setText(String text) {
    bind.etanim.setText(text);
    return this;
  }

  public boolean isEmptyText() {
    return TextUtils.isEmpty(bind.etanim.getText().toString());
  }

  public String getText() {
    return bind.etanim.getText().toString();
  }

  public String getTitle() {
    return bind.title.getText().toString();
  }

  public LayoutSheetEditText show() {
    dialog.show();
    return this;
  }

  /**
   * ذخیره دستی متن فعلی در SharedPreferences (فقط در صورت فعال بودن autoSave)
   */
  public void saveCurrentText() {
    if (autoSaveEnabled && prf != null) {
      prf.edit().putString(prefsKey, bind.etanim.getText().toString()).apply();
    }
  }

  /**
   * پاک کردن متن ذخیره شده از SharedPreferences
   */
  public void clearSavedText() {
    if (prf != null) {
      prf.edit().remove(prefsKey).apply();
    }
  }

  /**
   * فعال/غیرفعال کردن ذخیره خودکار متن هنگام تایپ
   */
  public void setAutoSaveEnabled(boolean enabled) {
    this.autoSaveEnabled = enabled;
    if (!enabled) {
      clearSavedText(); // اختیاری: پاک کردن داده قبلی
    }
  }

  /**
   * تنظیم کلید مورد استفاده در SharedPreferences (برای جدا کردن داده‌های مختلف)
   */
  public void setPreferenceKey(String key) {
    this.prefsKey = key;
    // بارگذاری متن جدید از کلید جدید
    if (prf != null) {
      bind.etanim.setText(prf.getString(prefsKey, ""));
    }
  }

  private String loadSavedText() {
    return prf != null ? prf.getString(prefsKey, "") : "";
  }

  public LayoutSheetEditText dismiss() {
    if (dialog.isShowing()) dialog.dismiss();
    return this;
  }

  class Sheet extends CustomSheet {
    public Sheet(Context c) {
      super(c);
    }

    @Override
    public View getView() {
      return bind.getRoot();
    }
  }

  @Override
  public void beforeTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {}

  @Override
  public void onTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {
    // فقط اگر ذخیره خودکار فعال باشد، متن را ذخیره کن
    if (prf != null && autoSaveEnabled) {
      saveCurrentText();
      startShakeAnimation(bind.etanim);
    }
    bind.btnok.setEnabled(!isEmptyText());
  }

  @Override
  public void afterTextChanged(Editable arg0) {}

  public StateInputType getInput() {
    return this.input;
  }

  public void setInput(StateInputType input) {
    this.input = input;
    applyInputType(); // اعمال فوری InputType
  }

  private void startShakeAnimation(View view) {
    if (isAnim) {
      TranslateAnimation shake = new TranslateAnimation(-5, 5, 0, 0);
      shake.setDuration(100);
      shake.setRepeatCount(2);
      shake.setRepeatMode(Animation.REVERSE);
      view.startAnimation(shake);
    }
  }

  public boolean getIsAnim() {
    return this.isAnim;
  }

  public void setIsAnim(boolean isAnim) {
    this.isAnim = isAnim;
  }

  public boolean isShow() {
    return dialog.isShowing();
  }

  public void applyClickableSpans(OnLineNumberEvent line) {
    String fullText = getText();
    EditText et = bind.etanim;
    if (et == null) return;
    SpannableString spannableString = new SpannableString(fullText);
    Pattern pattern = Pattern.compile("\\w+\\.\\w+:\\d+");
    Matcher matcher = pattern.matcher(fullText);

    while (matcher.find()) {
      String matchedText = matcher.group();
      int start = matcher.start();
      int end = matcher.end();
      String lineNumber = matchedText.substring(matchedText.lastIndexOf(":") + 1);
      spannableString.setSpan(new UnderlineSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
      spannableString.setSpan(
          new ForegroundColorSpan(Color.RED), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
      ClickableSpan clickableSpan =
          new ClickableSpan() {
            @Override
            public void onClick(View widget) {
              if (line != null) {
                try {
                  line.onLineNumber(Integer.parseInt(lineNumber));
                } catch (NumberFormatException ignored) {}
              }
            }
          };
      spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
    et.setText(spannableString);
    et.setMovementMethod(LinkMovementMethod.getInstance());
  }
}