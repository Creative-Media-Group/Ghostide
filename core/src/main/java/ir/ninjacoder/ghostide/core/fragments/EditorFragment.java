package ir.ninjacoder.ghostide.core.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.blankj.utilcode.util.ThreadUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.rosemoe.sora.langs.EmptyLanguage;
import io.github.rosemoe.sora.text.Content;
import android.os.Handler;
import android.os.Looper;
import ir.ninjacoder.ghostide.core.editor.EditorUtil;
import ir.ninjacoder.ghostide.core.viewmodel.EditorViewModel;
import org.benf.cfr.reader.api.CfrDriver;
import org.benf.cfr.reader.api.OutputSinkFactory;
import org.benf.cfr.reader.api.SinkReturns;
import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import io.github.rosemoe.sora.diagnostics.Diagnostic;
import io.github.rosemoe.sora.diagnostics.DiagnosticsState;
import io.github.rosemoe.sora.event.ClickEvent;
import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.langs.java.JavaLanguage;
import io.github.rosemoe.sora.widget.EditorColorScheme;
import ir.ninjacoder.ghostide.core.IdeEditor;
import ir.ninjacoder.ghostide.core.R;
import ir.ninjacoder.ghostide.core.spell.SpellCheckerManager;
import ir.ninjacoder.ghostide.core.utils.FileUtil;
import ir.ninjacoder.ghostide.core.utils.ThemeUtils;

public class EditorFragment extends Fragment {

  private IdeEditor editor;
  private WebView webViewPreview;
  private String filePath;
  private HashMap<String, Object> themeMap;
  private OnEditorListener editorListener;
  private ImageView iconAuthor;
  private ProgressBar proanjctor;
  private boolean isTextChanged = false;
  String word = "";
  private SharedPreferences svePref, setfont;
  private boolean isAutoSaveEnabled = false;
  private SharedPreferences.OnSharedPreferenceChangeListener uiPrefListener;
  private SpellCheckerManager spellChecker;
  private EditorViewModel viewModel;

  public interface OnEditorListener {
    void onEditorReady(EditorFragment fragment, IdeEditor editor);

    void onTextChanged(String path, boolean changed);

    void onErrorDetected(String error);
  }

  public static EditorFragment newInstance(String path, String themeJson) {
    EditorFragment fragment = new EditorFragment();
    Bundle args = new Bundle();
    args.putString("file_path", path);
    args.putString("theme_json", themeJson);
    fragment.setArguments(args);
    return fragment;
  }

  @Override
  public void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (getArguments() != null) {
      filePath = getArguments().getString("file_path");
      String themeJson = getArguments().getString("theme_json");
      if (themeJson != null) {
        themeMap =
            new Gson().fromJson(themeJson, new TypeToken<HashMap<String, Object>>() {}.getType());
      }
    }
  }

  @Nullable
  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater,
      @Nullable ViewGroup container,
      @Nullable Bundle savedInstanceState) {
    View view = inflater.inflate(R.layout.fragment_editor, container, false);
    editor = view.findViewById(R.id.editor);
    webViewPreview = view.findViewById(R.id.webview_preview);
    iconAuthor = view.findViewById(R.id.iconAuthor);
    proanjctor = view.findViewById(R.id.proanjctor);

    viewModel = new ViewModelProvider(this).get(EditorViewModel.class);
    setupViewModelObservers();

    setupEditor();
    setupWebView();
    return view;
  }

  @Override
  public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    setupInstantAutoSave();
  }

  private void setupViewModelObservers() {
    viewModel.getIsLoading().observe(getViewLifecycleOwner(), this::showProgress);

    viewModel
        .getError()
        .observe(
            getViewLifecycleOwner(),
            error -> {
              if (error != null && editor != null) {
                editor.setText("Error loading file:\n" + error);
                showProgress(false);
              }
            });

    viewModel
        .getPlainText()
        .observe(
            getViewLifecycleOwner(),
            text -> {
              if (text != null && editor != null && !text.equals(editor.getText().toString())) {
                editor.setEditorLanguage(new EmptyLanguage());
                editor.setText(Content.fromStringFast(text));
                new Handler(Looper.getMainLooper())
                    .postDelayed(
                        () -> {
                          if (filePath != null && !filePath.endsWith(".class")) {
                            detectLanguageInBackground(filePath);
                          }
                        },
                        100);
              }
            });
  }

  private void setupInstantAutoSave() {
    if (getActivity() == null) return;

    svePref = getActivity().getSharedPreferences("sve", Context.MODE_PRIVATE);
    setfont = getActivity().getSharedPreferences("setfont", Context.MODE_PRIVATE);

    isAutoSaveEnabled = svePref.getString("getAutoSave", "").equals("true");
    svePref.registerOnSharedPreferenceChangeListener(autoSavePrefListener);

    applyUiSettings();

    uiPrefListener =
        (sharedPreferences, key) -> {
          if ("seek".equals(key) || "minimap".equals(key)) {
            applyUiSettings();
          }
        };
    setfont.registerOnSharedPreferenceChangeListener(uiPrefListener);
  }

  private void applyUiSettings() {
    if (editor == null) return;
    boolean stickyEnabled = setfont.getBoolean("seek", false);
    boolean miniMapEnabled = setfont.getBoolean("minimap", false);
    editor.setStickyScrollEnabled(stickyEnabled);
    editor.setMiniMapEnabled(miniMapEnabled);
  }

  private final SharedPreferences.OnSharedPreferenceChangeListener autoSavePrefListener =
      (sp, key) -> {
        if (key.equals("getAutoSave")) {
          isAutoSaveEnabled = sp.getString("getAutoSave", "").equals("true");
        }
      };

  private void instantSaveIfEnabled() {
    if (isAutoSaveEnabled && filePath != null && editor != null) {
      String content = editor.getText().toString();
      FileUtil.writeFile(filePath, content);
    }
  }

  private void setupEditor() {
    if (themeMap == null) {
      themeMap =
          new Gson()
              .fromJson(
                  ThemeUtils.themeAsString(),
                  new TypeToken<HashMap<String, Object>>() {}.getType());
    }

    ThemeUtils themeForJson2 = new ThemeUtils();
    themeForJson2.setThemeCodeEditor(editor, themeMap, false, requireActivity());
    setupFont();
    EditorUtil.setClick(editor);
    editor
        .getColorScheme()
        .setColor(EditorColorScheme.MATCHED_TEXT_BACKGROUND, Color.parseColor("#75800F31"));
    spellChecker = new SpellCheckerManager(editor);
    spellChecker.init(requireActivity());
    spellChecker.setEnabled(false);
    editor.subscribeEvent(
        ContentChangeEvent.class,
        (event, subscribe) -> {
          if (event.getAction() != ContentChangeEvent.ACTION_SET_NEW_TEXT) {
            if (!isTextChanged) {
              isTextChanged = true;
              if (editorListener != null) {
                editorListener.onTextChanged(filePath, true);
              }
            }
            instantSaveIfEnabled();
            if (spellChecker != null) spellChecker.checkSpelling();
          }
        });

    editor.subscribeEvent(
        ClickEvent.class,
        (event, unsubscribe) -> {
          MotionEvent me = event.getCausingEvent();
          if (me != null && me.getAction() == MotionEvent.ACTION_UP) {
            int line = event.getPosition().line;
            int column = event.getPosition().column;
            int index = editor.getText().getCharIndex(line, column);
            for (Diagnostic d : editor.getDiagnosticsForLine(line)) {
              if (d.getText() != null
                  && d.getText().startsWith(SpellCheckerManager.SPELL_CHECK_TAG)
                  && d.getState() == DiagnosticsState.WARNING
                  && index >= d.getStart()
                  && index < d.getEnd()) {
                showSpellingDialog(d);
                break;
              }
            }
          }
        });

    if (filePath != null && !filePath.isEmpty()) {
      if (filePath.endsWith(".class")) {
        showProgress(true);
        ThreadUtils.executeByIo(
            new ThreadUtils.SimpleTask<String>() {
              @Override
              public void onFail(Throwable arg0) {
                showProgress(false);
                if (getActivity() != null) {
                  getActivity()
                      .runOnUiThread(
                          () -> editor.setText("Error decompiling: " + arg0.getMessage()));
                }
              }

              @Override
              public void onSuccess(String arg0) {
                showProgress(false);
                if (getActivity() != null) {
                  getActivity()
                      .runOnUiThread(
                          () -> {
                            editor.setText(arg0);
                            editor.setEditorLanguage(new JavaLanguage(editor));
                            if (spellChecker != null) spellChecker.checkSpelling();
                          });
                }
              }

              @Override
              public String doInBackground() {
                return decompileClass(new File(filePath));
              }
            });
      } else {
        viewModel.setCurrentFilePath(filePath);
        viewModel.loadFile(filePath);
      }
    }

    editor.setPinLineNumber(true);
    editor.setDividerMargin(3.9f);

    if (editorListener != null) {
      editorListener.onEditorReady(this, editor);
    }
  }

  private void detectLanguageInBackground(String path) {
    new Thread(
            () -> {
              try {
                var language = LanguageDetector.getInstance().detectLanguageOnly(path, editor);
                if (getActivity() != null) {
                  getActivity()
                      .runOnUiThread(
                          () -> {
                            if (editor != null && language != null) {
                              editor.setEditorLanguage(language);
                            }
                          });
                }
              } catch (Exception e) {
                e.printStackTrace();
              }
            })
        .start();
  }

  private void showSpellingDialog(Diagnostic diagnostic) {
    String text = diagnostic.getText();
    var fixitem = diagnostic.getFix();
    if (text.startsWith(SpellCheckerManager.SPELL_CHECK_TAG)) {
      text = text.substring(SpellCheckerManager.SPELL_CHECK_TAG.length());
    }
    if (text.startsWith("Spelling: '") && text.contains("'")) {
      word = text.substring(11, text.indexOf("'", 11));
    }
    if (word.isEmpty()) {
      word = "unknown";
    }

    String[] suggestions = spellChecker.getSuggestionsForPosition(diagnostic.getStart());
    fixitem.click =
        view -> {
          PopupMenu popup = new PopupMenu(requireContext(), view);
          Menu menu = popup.getMenu();
          menu.add(0, -1, 0, word).setEnabled(false);
          if (suggestions != null && suggestions.length > 0) {
            for (int i = 0; i < suggestions.length; i++) {
              final String suggestion = suggestions[i];
              menu.add(1, i, i, suggestion);
            }
          }
          menu.add(2, 100, 100, "Ignore");
          menu.add(2, 101, 101, "Add to dictionary");
          if (fixitem != null && fixitem.title != null && !fixitem.title.isEmpty()) {
            menu.add(2, 102, 102, fixitem.title);
          }
          popup.setOnMenuItemClickListener(
              item -> {
                int itemId = item.getItemId();
                if (item.getGroupId() == 1 && suggestions != null && itemId < suggestions.length) {
                  spellChecker.checkSpelling();
                  return true;
                }
                switch (itemId) {
                  case 100:
                    spellChecker.addToIgnoreList(word);
                    return true;
                  case 101:
                    spellChecker.addToUserDictionary(requireActivity(), word);
                    return true;
                }
                return false;
              });
          popup.show();
        };
  }

  private void setupFont() {
    var setfont =
        requireActivity().getSharedPreferences("setfont", android.content.Context.MODE_PRIVATE);
    if (setfont.contains("mfont")) {
      String fontPath = setfont.getString("mfont", "");
      if (!FileUtil.isFile(fontPath)) {
        editor.setTypefaceText(
            Typeface.createFromAsset(requireActivity().getAssets(), "ghostfont.ttf"));
        editor.setTypefaceLineNumber(
            Typeface.createFromAsset(requireActivity().getAssets(), "ghostfont.ttf"));
      } else {
        editor.setTypefaceText(Typeface.createFromFile(new File(fontPath)));
        editor.setTypefaceLineNumber(Typeface.createFromFile(new File(fontPath)));
      }
    } else {
      editor.setTypefaceText(
          Typeface.createFromAsset(requireActivity().getAssets(), "ghostfont.ttf"));
      editor.setTypefaceLineNumber(
          Typeface.createFromAsset(requireActivity().getAssets(), "ghostfont.ttf"));
    }
    if (setfont.contains("fontsize")) {
      editor.setTextSize(setfont.getFloat("fontsize", 16));
    }
  }

  public void saveFile() {
    if (filePath != null && editor != null) {
      String content = editor.getText().toString();
      FileUtil.writeFile(filePath, content);
      isTextChanged = false;
    }
  }

  public void saveFileIfNeeded() {
    if (isTextChanged && filePath != null && editor != null) {
      String content = editor.getText().toString();
      FileUtil.writeFile(filePath, content);
      isTextChanged = false;
    }
  }

  @Nullable
  public String getFilePath() {
    return filePath;
  }

  @NonNull
  public IdeEditor getEditor() {
    return editor;
  }

  @NonNull
  public ImageView geticonAuthor() {
    return iconAuthor;
  }

  public boolean isTextChanged() {
    return isTextChanged;
  }

  public void setEditorListener(OnEditorListener listener) {
    this.editorListener = listener;
  }

  public void showProgress(boolean show) {
    if (proanjctor != null) {
      proanjctor.setVisibility(show ? View.VISIBLE : View.GONE);
    }
    if (editor != null) {
      editor.setVisibility(show ? View.GONE : View.VISIBLE);
    }
  }

  public void updateTheme(HashMap<String, Object> newTheme) {
    this.themeMap = newTheme;
    if (editor != null) {
      ThemeUtils themeForJson2 = new ThemeUtils();
      themeForJson2.setThemeCodeEditor(editor, themeMap, false, requireActivity());
    }
  }

  private static String decompileClass(File classFile) {
    final StringBuilder result = new StringBuilder();
    if (!classFile.exists()) return "File not found!";
    try {
      CfrDriver driver =
          new CfrDriver.Builder()
              .withOutputSink(
                  new OutputSinkFactory() {
                    @Override
                    public List<SinkClass> getSupportedSinks(
                        SinkType sinkType, Collection<SinkClass> collection) {
                      return Collections.singletonList(SinkClass.DECOMPILED);
                    }

                    @Override
                    public <T> Sink<T> getSink(SinkType sinkType, SinkClass sinkClass) {
                      return value -> {
                        if (value instanceof SinkReturns.Decompiled) {
                          String code = ((SinkReturns.Decompiled) value).getJava();
                          result.append(code).append("\n");
                        }
                      };
                    }
                  })
              .withOptions(
                  Map.of("showversion", "false", "comments", "false", "decodefinally", "true"))
              .build();
      driver.analyse(Collections.singletonList(classFile.getAbsolutePath()));
      return result.toString().replace("Decompiled with CFR", "").replaceAll("\\*\\s+\\.", "");
    } catch (Exception e) {
      return e.getLocalizedMessage();
    }
  }

  @Override
  public void onDestroy() {
    super.onDestroy();
    if (svePref != null) {
      svePref.unregisterOnSharedPreferenceChangeListener(autoSavePrefListener);
    }
    if (setfont != null && uiPrefListener != null) {
      setfont.unregisterOnSharedPreferenceChangeListener(uiPrefListener);
    }
    if (spellChecker != null) {
      spellChecker.destroy();
    }
    if (webViewPreview != null) {
      webViewPreview.destroy();
    }
  }

  private void setupWebView() {
    if (webViewPreview != null) {
      webViewPreview.getSettings().setJavaScriptEnabled(true);
      webViewPreview.getSettings().setAllowFileAccess(true);
      webViewPreview.getSettings().setAllowContentAccess(true);
      webViewPreview.getSettings().setDomStorageEnabled(true);
      webViewPreview.getSettings().setLoadWithOverviewMode(true);
      webViewPreview.getSettings().setUseWideViewPort(true);
      webViewPreview.getSettings().setSupportZoom(true);
      webViewPreview.getSettings().setBuiltInZoomControls(true);
      webViewPreview.getSettings().setDisplayZoomControls(false);
      webViewPreview.setWebChromeClient(new WebChromeClient());
      webViewPreview.setWebViewClient(
          new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
              super.onPageStarted(view, url, favicon);
              showProgress(true);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
              super.onPageFinished(view, url);
              showProgress(false);
            }
          });
    }
  }

  public void showWebView(String htmlPath) {
    if (editor != null && webViewPreview != null) {
      editor.setVisibility(View.GONE);
      webViewPreview.setVisibility(View.VISIBLE);
      iconAuthor.setVisibility(View.GONE);
      webViewPreview.loadUrl("file:///" + htmlPath);
    }
  }

  public void hideWebView() {
    if (editor != null && webViewPreview != null) {
      webViewPreview.setVisibility(View.GONE);
      webViewPreview.stopLoading();
      webViewPreview.loadUrl("about:blank");
      editor.setVisibility(View.VISIBLE);
      iconAuthor.setVisibility(View.VISIBLE);
    }
  }

  public void reloadWebView(String htmlPath) {
    if (webViewPreview != null && webViewPreview.getVisibility() == View.VISIBLE) {
      webViewPreview.reload();
    }
  }

  public boolean isWebViewShowing() {
    return webViewPreview != null && webViewPreview.getVisibility() == View.VISIBLE;
  }
}
