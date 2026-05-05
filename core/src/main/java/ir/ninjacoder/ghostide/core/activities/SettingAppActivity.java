package ir.ninjacoder.ghostide.core.activities;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.search.SearchBar;
import com.google.android.material.search.SearchView;
import com.google.android.material.shape.MaterialShapes;
import com.quickersilver.themeengine.ThemeChooserDialogBuilder;
import com.quickersilver.themeengine.ThemeEngine;
import com.quickersilver.themeengine.ThemeMode;
import ir.ninjacoder.ghostide.core.GhostIdeAppLoader;
import ir.ninjacoder.ghostide.core.R;
import ir.ninjacoder.ghostide.core.adapter.ListAppIconAd;
import ir.ninjacoder.ghostide.core.adapter.SearchResultAdapter;
import ir.ninjacoder.ghostide.core.config.AppIconManager;
import ir.ninjacoder.ghostide.core.config.PrfnsUtil;
import ir.ninjacoder.ghostide.core.databinding.LayoutEditorSizeBlurBinding;
import ir.ninjacoder.ghostide.core.enums.EffectTypeManager;
import ir.ninjacoder.ghostide.core.enums.ErudaThemeManager;
import ir.ninjacoder.ghostide.core.enums.ErudaThemes;
import ir.ninjacoder.ghostide.core.filehelper.IconCursorImpl;
import ir.ninjacoder.ghostide.core.git.GitHubProfileView;
import ir.ninjacoder.ghostide.core.model.AppIconManagerImpl;
import ir.ninjacoder.ghostide.core.model.SettingSearchModel;
import ir.ninjacoder.ghostide.core.utils.ObjectUtils;
import ir.ninjacoder.ghostide.core.widget.GhostWebMaterialDialog;
import ir.ninjacoder.prograsssheet.LayoutSheetEditText;
import ir.ninjacoder.prograsssheet.perfence.PerfenceLayoutSubTitle;
import ir.ninjacoder.prograsssheet.perfence.PreferenceSwitchGroup;
import ir.ninjacoder.prograsssheet.setting.SettingAdapter;
import java.util.*;
import io.github.rosemoe.sora.widget.power.PowerModeEffectManager;

public class SettingAppActivity extends BaseCompat {

  private Timer _timer = new Timer();
  private AppBarLayout _app_bar;
  private CoordinatorLayout _coordinator;
  private static ThemeEngine themeEngine;
  private ArrayList<String> string = new ArrayList<>();
  private ArrayList<HashMap<String, Object>> mp = new ArrayList<>();
  private ArrayList<HashMap<String, Object>> c2 = new ArrayList<>();
  private List<HashMap<String, Object>> map = new ArrayList<>();
  private NestedScrollView bar;
  private RecyclerView rvsetting;
  private Intent intent = new Intent();

  private PreferenceSwitchGroup materialYous,
      effect,
      grids,
      walpapersystem,
      deftheme,
      autoSaveText,
      codeAZ,
      livemodel,
      breaklevelmodel,
      seek,
      minimap,
      blurmodel;

  private ObjectAnimator mdownObjectAnimator = new ObjectAnimator();

  private TimerTask timer;

  private SharedPreferences getvb,
      war,
      setfont,
      ru,
      getDrak,
      sve,
      materialYou,
      thememanagersoft,
      sf,
      gridMode,
      Analyzercod,
      iconSpash,
      themechange;
  private PerfenceLayoutSubTitle themecustom, blurmod, windowsize, erudathemes, jointogithub;

  private SearchBar searchBar;

  private SearchView searchView;

  private RecyclerView searchResultsRecyclerView;

  private List<SettingSearchModel> allSettingsItems = new ArrayList<>();

  private SearchResultAdapter searchAdapter;

  @Override
  protected void onCreate(Bundle _savedInstanceState) {
    super.onCreate(_savedInstanceState);
    setContentView(R.layout.settingapp);
    initialize(_savedInstanceState);
    setupSearch();
    PrfnsUtil.init(this);
  }

  public int colors() {
    return MaterialColors.getColor(
        getWindow().getDecorView(), com.google.android.material.R.attr.colorOnSurface, 0);
  }

  private void setupSearch() {
    searchBar = findViewById(R.id.searchBar);
    searchView = findViewById(R.id.searchView);
    searchResultsRecyclerView = findViewById(R.id.searchResultsRecyclerView);
    initSearchData();
    searchView.setupWithSearchBar(searchBar);
    //  searchView.setAnchoredHeight((int)
    // getResources().getDimension(R.dimen.search_view_anchored_height));
    searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    searchAdapter = new SearchResultAdapter();
    searchResultsRecyclerView.setAdapter(searchAdapter);
    searchAdapter.setOnItemClickListener(
        item -> {
          searchView.hide();
          View targetView = findViewByStringId(item.getViewId());
          if (targetView != null) {
            bar.post(
                () -> {
                  int[] location = new int[2];
                  targetView.getLocationOnScreen(location);
                  int[] barLocation = new int[2];
                  bar.getLocationOnScreen(barLocation);
                  bar.smoothScrollTo(0, location[1] - barLocation[1] - 150);
                });
            highlightView(targetView);
          } else {
            Toast.makeText(this, "Item View not found" + item.getViewId(), Toast.LENGTH_SHORT)
                .show();
          }
        });
    searchView
        .getEditText()
        .addTextChangedListener(
            new TextWatcher() {

              @Override
              public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

              @Override
              public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSearchResults(s.toString());
              }

              @Override
              public void afterTextChanged(Editable s) {}
            });
    searchView
        .getEditText()
        .setOnEditorActionListener(
            (v, actionId, event) -> {
              String query = searchView.getEditText().getText().toString().trim();
              if (!query.isEmpty()) {
                searchBar.setText(query);
                performSearch(query);
                searchView.hide();
              }
              return true;
            });
    searchView.addTransitionListener(
        (sv, previousState, newState) -> {
          if (newState == SearchView.TransitionState.SHOWN) {
            searchAdapter.clear();
          } else if (newState == SearchView.TransitionState.HIDDEN) {
            showAllSettingsItems();
            String currentQuery = searchBar.getText().toString().trim();
            if (!currentQuery.isEmpty()) {
              View targetView = findViewByFirstMatch(currentQuery.toLowerCase());
              if (targetView != null) {
                bar.post(
                    () -> {
                      int[] location = new int[2];
                      targetView.getLocationOnScreen(location);
                      int[] barLocation = new int[2];
                      bar.getLocationOnScreen(barLocation);
                      bar.smoothScrollTo(0, location[1] - barLocation[1] - 150);
                    });
                highlightView(targetView);
              }
            }
          }
        });
  }

  private View findViewByFirstMatch(String query) {
    if (materialYous != null
        && (materialYous.getTitle().getText().toString().toLowerCase().contains(query)
            || materialYous.getDescription().getText().toString().toLowerCase().contains(query)))
      return materialYous;
    if (effect != null
        && (effect.getTitle().getText().toString().toLowerCase().contains(query)
            || effect.getDescription().getText().toString().toLowerCase().contains(query)))
      return effect;
    if (grids != null
        && (grids.getTitle().getText().toString().toLowerCase().contains(query)
            || grids.getDescription().getText().toString().toLowerCase().contains(query)))
      return grids;
    if (blurmodel != null
        && (blurmodel.getTitle().getText().toString().toLowerCase().contains(query)
            || blurmodel.getDescription().getText().toString().toLowerCase().contains(query)))
      return blurmodel;
    if (walpapersystem != null
        && (walpapersystem.getTitle().getText().toString().toLowerCase().contains(query)
            || walpapersystem.getDescription().getText().toString().toLowerCase().contains(query)))
      return walpapersystem;
    if (deftheme != null
        && (deftheme.getTitle().getText().toString().toLowerCase().contains(query)
            || deftheme.getDescription().getText().toString().toLowerCase().contains(query)))
      return deftheme;
    if (autoSaveText != null
        && (autoSaveText.getTitle().getText().toString().toLowerCase().contains(query)
            || autoSaveText.getDescription().getText().toString().toLowerCase().contains(query)))
      return autoSaveText;
    if (codeAZ != null
        && (codeAZ.getTitle().getText().toString().toLowerCase().contains(query)
            || codeAZ.getDescription().getText().toString().toLowerCase().contains(query)))
      return codeAZ;
    if (livemodel != null
        && (livemodel.getTitle().getText().toString().toLowerCase().contains(query)
            || livemodel.getDescription().getText().toString().toLowerCase().contains(query)))
      return livemodel;
    if (seek != null
        && (seek.getTitle().getText().toString().toLowerCase().contains(query)
            || seek.getDescription().getText().toString().toLowerCase().contains(query)))
      return seek;
    if (minimap != null
        && (minimap.getTitle().getText().toString().toLowerCase().contains(query)
            || minimap.getDescription().getText().toString().toLowerCase().contains(query)))
      return minimap;
    if (breaklevelmodel != null
        && (breaklevelmodel.getTitle().getText().toString().toLowerCase().contains(query)
            || breaklevelmodel.getDescription().getText().toString().toLowerCase().contains(query)))
      return breaklevelmodel;
    if (windowsize != null
        && (windowsize.getTitle().getText().toString().toLowerCase().contains(query)
            || windowsize.getDescription().getText().toString().toLowerCase().contains(query)))
      return windowsize;
    if (themecustom != null
        && (themecustom.getTitle().getText().toString().toLowerCase().contains(query)
            || themecustom.getDescription().getText().toString().toLowerCase().contains(query)))
      return themecustom;
    if (erudathemes != null
        && (erudathemes.getTitle().getText().toString().toLowerCase().contains(query)
            || erudathemes.getDescription().getText().toString().toLowerCase().contains(query)))
      return erudathemes;
    if (jointogithub != null
        && (jointogithub.getTitle().getText().toString().toLowerCase().contains(query)
            || jointogithub.getDescription().getText().toString().toLowerCase().contains(query)))
      return jointogithub;
    if (blurmod != null
        && (blurmod.getTitle().getText().toString().toLowerCase().contains(query)
            || blurmod.getDescription().getText().toString().toLowerCase().contains(query)))
      return blurmod;
    return null;
  }

  private void initSearchData() {
    allSettingsItems.clear();
    allSettingsItems.add(
        new SettingSearchModel(
            "materialYous",
            getString(R.string.materialyoutitle),
            getString(R.string.materialyousubtitle),
            "material,you,dynamic,color,theme"));
    allSettingsItems.add(
        new SettingSearchModel(
            "effect",
            getString(R.string.effect_title),
            getString(R.string.effect_description),
            "effect,animation,power,mode"));
    allSettingsItems.add(
        new SettingSearchModel(
            "grids",
            getString(R.string.grids_title),
            getString(R.string.grids_description),
            "grid,layout,mode"));
    allSettingsItems.add(
        new SettingSearchModel(
            "blurmodel",
            "BlurMod",
            "Enable BlurMod Mode in the entire Views by activating this feature",
            "blur,mod,effect,background"));
    allSettingsItems.add(
        new SettingSearchModel(
            "walpapersystem",
            getString(R.string.walpapersystem_title),
            getString(R.string.walpapersystem_description),
            "wallpaper,system,background"));
    allSettingsItems.add(
        new SettingSearchModel(
            "deftheme",
            getString(R.string.deftheme_title),
            getString(R.string.deftheme_description),
            "default,theme,application"));
    allSettingsItems.add(
        new SettingSearchModel(
            "autoSaveText",
            getString(R.string.autoSaveText_title),
            getString(R.string.autoSaveText_description),
            "auto,save,text,files"));
    allSettingsItems.add(
        new SettingSearchModel(
            "codeAZ",
            getString(R.string.codeaztitles),
            getString(R.string.codeazsubtitle),
            "code,analyzer,format"));
    allSettingsItems.add(
        new SettingSearchModel(
            "livemodel",
            getString(R.string.sheetlive),
            getString(R.string.sheetsub),
            "live,model,preview"));
    allSettingsItems.add(
        new SettingSearchModel("seek", "StickyScroll", "StickyScroll", "sticky,scroll,seek"));
    allSettingsItems.add(
        new SettingSearchModel("minimap", "MiniMap", "Show minimap", "mini,map,code,overview"));
    allSettingsItems.add(
        new SettingSearchModel(
            "breaklevelmodel",
            "BreakLevelModel",
            "setBreakLevelModel Live Style",
            "break,level,model"));
    allSettingsItems.add(
        new SettingSearchModel(
            "windowsize",
            getString(R.string.customwindows),
            getString(R.string.customwindowsdesc),
            "window,size,custom"));
    allSettingsItems.add(
        new SettingSearchModel(
            "themecustom",
            getString(R.string.customthemetitle),
            getString(R.string.customthemesub),
            "custom,theme,file,.ghost"));
    allSettingsItems.add(
        new SettingSearchModel(
            "erudathemes", "Eruda theme", "Custom theme Eruda", "eruda,console,theme"));
    allSettingsItems.add(
        new SettingSearchModel(
            "jointogithub",
            "Github login",
            "Try to join in github for show lego and user name etc..",
            "github,login,connect"));
    allSettingsItems.add(
        new SettingSearchModel(
            "blurmod",
            getString(R.string.customblursizesubtitle),
            getString(R.string.customblursizetitle),
            "blur,size,intensity"));
  }

  private void filterSearchResults(String query) {
    if (query == null || query.trim().isEmpty()) {
      searchAdapter.clear();
      return;
    }
    List<SettingSearchModel> filtered = new ArrayList<>();
    for (SettingSearchModel item : allSettingsItems) {
      if (item.matches(query)) {
        filtered.add(item);
      }
    }
    searchAdapter.updateResults(filtered, query);
  }

  private void performSearch(String query) {
    String searchText = query.toLowerCase().trim();
    if (searchText.isEmpty()) {
      showAllSettingsItems();
      return;
    }
    searchInSwitchGroup(materialYous, searchText);
    searchInSwitchGroup(effect, searchText);
    searchInSwitchGroup(grids, searchText);
    searchInSwitchGroup(blurmodel, searchText);
    searchInSwitchGroup(walpapersystem, searchText);
    searchInSwitchGroup(deftheme, searchText);
    searchInSwitchGroup(autoSaveText, searchText);
    searchInSwitchGroup(codeAZ, searchText);
    searchInSwitchGroup(livemodel, searchText);
    searchInSwitchGroup(seek, searchText);
    searchInSwitchGroup(minimap, searchText);
    searchInSwitchGroup(breaklevelmodel, searchText);
    filterViewsBySearch(searchText);
    bar.smoothScrollTo(0, 0);
  }

  private void filterViewsBySearch(String query) {
    searchInClickableView(themecustom, query);
    searchInClickableView(blurmod, query);
    searchInClickableView(windowsize, query);
    searchInClickableView(erudathemes, query);
    searchInClickableView(jointogithub, query);
  }

  private void searchInClickableView(PerfenceLayoutSubTitle view, String query) {
    if (view != null) {
      String title = view.getTitle().getText().toString().toLowerCase();
      String desc = view.getDescription().getText().toString().toLowerCase();
      view.setVisibility(title.contains(query) || desc.contains(query) ? View.VISIBLE : View.GONE);
    }
  }

  private void searchInSwitchGroup(PreferenceSwitchGroup group, String query) {
    if (group != null) {
      String title = group.getTitle().getText().toString().toLowerCase();
      String desc = group.getDescription().getText().toString().toLowerCase();
      group.setVisibility(title.contains(query) || desc.contains(query) ? View.VISIBLE : View.GONE);
    }
  }

  private void showAllSettingsItems() {
    if (materialYous != null) materialYous.setVisibility(View.VISIBLE);
    if (effect != null) effect.setVisibility(View.VISIBLE);
    if (grids != null) grids.setVisibility(View.VISIBLE);
    if (blurmodel != null) blurmodel.setVisibility(View.VISIBLE);
    if (walpapersystem != null) walpapersystem.setVisibility(View.VISIBLE);
    if (deftheme != null) deftheme.setVisibility(View.VISIBLE);
    if (autoSaveText != null) autoSaveText.setVisibility(View.VISIBLE);
    if (codeAZ != null) codeAZ.setVisibility(View.VISIBLE);
    if (livemodel != null) livemodel.setVisibility(View.VISIBLE);
    if (seek != null) seek.setVisibility(View.VISIBLE);
    if (minimap != null) minimap.setVisibility(View.VISIBLE);
    if (breaklevelmodel != null) breaklevelmodel.setVisibility(View.VISIBLE);
    if (windowsize != null) windowsize.setVisibility(View.VISIBLE);
    if (themecustom != null) themecustom.setVisibility(View.VISIBLE);
    if (erudathemes != null) erudathemes.setVisibility(View.VISIBLE);
    if (jointogithub != null) jointogithub.setVisibility(View.VISIBLE);
    if (blurmod != null) blurmod.setVisibility(View.VISIBLE);
  }

  private void initialize(Bundle _savedInstanceState) {
    _app_bar = findViewById(R.id._app_bar);
    _coordinator = findViewById(R.id._coordinator);
    themeEngine = ThemeEngine.getInstance(this);
    themeEngine.setThemeMode(ThemeMode.DARK);
    themeEngine.applyToActivity(this);
    bar = findViewById(R.id.bar);
    themecustom = findViewById(R.id.themecustom);
    blurmod = findViewById(R.id.blurmod);
    blurmodel = findViewById(R.id.blurmodel);
    seek = findViewById(R.id.seek);
    minimap = findViewById(R.id.minimaps);
    windowsize = findViewById(R.id.windowsize);
    jointogithub = findViewById(R.id.jointogithub);
    breaklevelmodel = findViewById(R.id.breaklevelmodel);
    erudathemes = findViewById(R.id.erudathemes);
    getvb = getSharedPreferences("getvb", Activity.MODE_PRIVATE);
    getDrak = getSharedPreferences("getDrak", Activity.MODE_PRIVATE);
    war = getSharedPreferences("war", Activity.MODE_PRIVATE);
    setfont = getSharedPreferences("setfont", Activity.MODE_PRIVATE);
    ru = getSharedPreferences("ru", Activity.MODE_PRIVATE);
    sve = getSharedPreferences("sve", Activity.MODE_PRIVATE);
    themechange = getSharedPreferences("themechange", MODE_PRIVATE);
    materialYou = getSharedPreferences("materialYou", Activity.MODE_PRIVATE);
    thememanagersoft = getSharedPreferences("thememanagersoft", Activity.MODE_PRIVATE);
    sf = getSharedPreferences("sf", Activity.MODE_PRIVATE);
    gridMode = getSharedPreferences("gride", Activity.MODE_PRIVATE);
    Analyzercod = getSharedPreferences("Analyzercod", MODE_PRIVATE);
    iconSpash = getSharedPreferences("iconSpash", MODE_PRIVATE);
    materialYous = findViewById(R.id.MaterialYou);
    grids = findViewById(R.id.gridmod);
    effect = findViewById(R.id.effect);
    walpapersystem = findViewById(R.id.walpapers);
    deftheme = findViewById(R.id.deftheme);
    autoSaveText = findViewById(R.id.autoSaveText);
    rvsetting = findViewById(R.id.rvsetting);
    codeAZ = findViewById(R.id.codeAZ);
    livemodel = findViewById(R.id.liveModel);
    codeAZ.setTitle(getString(R.string.codeaztitles));
    codeAZ.setDescription(getString(R.string.codeazsubtitle));
    materialYous.setTitle(getString(R.string.materialyoutitle));
    materialYous.setDescription(getString(R.string.materialyousubtitle));
    effect.setTitle(getString(R.string.effect_title));
    effect.setDescription(getString(R.string.effect_description));
    grids.setTitle(getString(R.string.grids_title));
    grids.setDescription(getString(R.string.grids_description));
    walpapersystem.setTitle(getString(R.string.walpapersystem_title));
    walpapersystem.setDescription(getString(R.string.walpapersystem_description));
    deftheme.setTitle(getString(R.string.deftheme_title));
    deftheme.setDescription(getString(R.string.deftheme_description));
    livemodel.setTitle(getString(R.string.sheetlive));
    livemodel.setDescription(getString(R.string.sheetsub));
    autoSaveText.setTitle(getString(R.string.autoSaveText_title));
    autoSaveText.setDescription(getString(R.string.autoSaveText_description));
    breaklevelmodel.setTitle("BreakLevelModel");
    breaklevelmodel.setDescription("setBreakLevelModel Live Style");
    erudathemes.setTitle("Eruda theme");
    erudathemes.setDescription("Custom theme Eruda");
    jointogithub.setTitle("Github login");
    jointogithub.setDescription("Try to join in github for show lego and user name etc..");
    windowsize.setDescription(getString(R.string.customwindowsdesc));
    windowsize.setTitle(getString(R.string.customwindows));
    themecustom.setTitle(getString(R.string.customthemetitle));
    themecustom.setDescription(getString(R.string.customthemesub));
    blurmod.setTitle(getString(R.string.customblursizesubtitle));
    blurmod.setDescription(getString(R.string.customblursizetitle));
    seek.setTitle("StickyScroll");
    seek.setDescription("StickyScroll");
    minimap.setTitle("MiniMap");
    minimap.setDescription("Show minimap");
    blurmodel.setTitle("BlurMod");
    blurmodel.setDescription("Enable BlurMod Mode in the entire Views by activating this feature");
    themecustom.setOnClickListener(
        v ->
            customDataRow(
                "Custom Theme", "Select Theme in format .ghost", "themes", thememanagersoft));
    erudathemes.setOnClickListener(v -> showthemeeruda());
    blurmod.setOnClickListener(c -> setBlursize());
    windowsize.setOnClickListener(
        v -> {
          var di = new GhostWebMaterialDialog(SettingAppActivity.this);
          ViewGroup viewGroup = findViewById(android.R.id.content);
          View dialogview = getLayoutInflater().inflate(R.layout.lifesacel, viewGroup, false);
          RadioButton r1 = dialogview.findViewById(R.id.r1);
          RadioButton r2 = dialogview.findViewById(R.id.r2);
          RadioButton r3 = dialogview.findViewById(R.id.r3);
          di.setPositiveButton(
              "OK",
              (p1, d2) -> {
                int selectedValue = 1;
                if (r1.isChecked()) selectedValue = 1;
                else if (r2.isChecked()) selectedValue = 2;
                else if (r3.isChecked()) selectedValue = 3;
                sf.edit().putInt("sd100", selectedValue).apply();
              });
          if (sf.getInt("sd100", 1) == 1) {
            r1.setChecked(true);
            r2.setChecked(false);
            r3.setChecked(false);
          } else if (sf.getInt("sd100", 1) == 2) {
            r2.setChecked(true);
            r1.setChecked(false);
            r3.setChecked(false);
          } else if (sf.getInt("sd100", 1) == 3) {
            r3.setChecked(true);
            r1.setChecked(false);
            r2.setChecked(false);
          } else {
            r2.setChecked(false);
            r1.setChecked(false);
            r3.setChecked(false);
          }
          di.setView(dialogview);
          di.show();
        });
    walpapersystem.setSwitchChangedListener(
        (btn, is) -> {
          if (is) thememanagersoft.edit().putString("thememanagersoft", "ok").apply();
          else thememanagersoft.edit().remove("thememanagersoft").apply();
        });
    codeAZ.setSwitchChangedListener(
        (btn, i) -> Analyzercod.edit().putBoolean("Analyzercod", i).apply());
    grids.setSwitchChangedListener(
        (cc, is) -> {
          if (is) gridMode.edit().putString("gride", "true").apply();
          else gridMode.edit().remove("gride").apply();
        });
    effect.setSwitchChangedListener(
        (vv, is) -> {
          if (is) thememanagersoft.edit().putString("effect", "true").apply();
          else thememanagersoft.edit().remove("effect").apply();
        });
    blurmodel.setSwitchChangedListener(
        (vv, is) -> {
          if (is) thememanagersoft.edit().putBoolean("blur", true).apply();
          else thememanagersoft.edit().remove("blur").apply();
        });
    deftheme.setSwitchChangedListener(
        (vv, is) -> {
          if (is) ru.edit().putString("rup", "true").commit();
          else ru.edit().remove("rup").commit();
        });
    autoSaveText.setSwitchChangedListener(
        (vv, cc) -> {
          if (cc) sve.edit().putString("getAutoSave", "true").apply();
          else sve.edit().remove("getAutoSave").apply();
        });
    materialYous.setSwitchChangedListener(
        (bin, is) -> {
          themeEngine.setDynamicTheme(is);
          if (is) materialYou.edit().putString("materialYou", "true").apply();
          else materialYou.edit().remove("materialYou").apply();
        });
    livemodel.setSwitchChangedListener(
        (bin, is) -> {
          if (is) ru.edit().putBoolean("live", true).apply();
          else ru.edit().remove("live").apply();
        });
    seek.setSwitchChangedListener(
        (bin, is) -> {
          if (is) setfont.edit().putBoolean("seek", true).apply();
          else setfont.edit().remove("seek").apply();
        });
    minimap.setSwitchChangedListener(
        (bin, is) -> {
          if (is) setfont.edit().putBoolean("minimap", true).apply();
          else setfont.edit().remove("minimap").apply();
        });
    breaklevelmodel.setSwitchChangedListener(
        (bin, is) -> {
          if (is) GhostIdeAppLoader.getPrefManager().edit().putBoolean("breaks", true).apply();
          else GhostIdeAppLoader.getPrefManager().edit().remove("breaks").apply();
        });
    jointogithub.setOnClickListener(
        v -> {
          var msheet = new LayoutSheetEditText(this);
          msheet.show();
          msheet.setokClick(
              i -> {
                var git = new GitHubProfileView(this);
                git.verifyToken(msheet.getText());
                msheet.dismiss();
              });
        });
    StartLuncherApp();
  }

  private void StartLuncherApp() {
    _seechackswich();
    if (war.contains("val")) {
      Drawable drawable = WallpaperManager.getInstance(SettingAppActivity.this).getDrawable();
      if (drawable != null) bar.setBackground(drawable);
    }
    ColorList(getApplicationContext(), getWindow().getDecorView());
  }

  protected void ColorList(Context context, View v) {
    try {
      if ((v instanceof ViewGroup)) {
        ViewGroup vg = (ViewGroup) v;
        for (int i = 0; i < vg.getChildCount(); i++) {
          View child = vg.getChildAt(i);
          ColorList(context, child);
        }
      } else {
        if ((v instanceof ImageView)) {
          ObjectUtils.setColorFilter(((ImageView) v));
        } else if ((v instanceof TextView)) {
          ObjectUtils.setTextColor((TextView) v);
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  protected void ColorListTv(Context context, View v) {
    try {
      if ((v instanceof ViewGroup)) {
        ViewGroup vg = (ViewGroup) v;
        for (int i = 0; i < vg.getChildCount(); i++) {
          View child = vg.getChildAt(i);
          ColorList(context, child);
        }
      } else {
        if ((v instanceof TextView)) {
          ObjectUtils.setTextColor(((TextView) v));
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  void themeSelector() {
    ThemeChooserDialogBuilder dialog = new ThemeChooserDialogBuilder(SettingAppActivity.this);
    dialog.setPositiveButton(
        android.R.string.ok,
        (positin, theme) -> {
          GhostIdeAppLoader.getThemeEngine().setStaticTheme(theme);
          themeEngine.setStaticTheme(theme);
          ((GhostIdeAppLoader) getApplicationContext()).onThemeChange();
          themechange.edit().putBoolean("themechange", true).apply();
        });
    dialog.setNegativeButton(android.R.string.cancel);
    dialog.setNeutralButton(
        "Default",
        (param1, param2) -> {
          themeEngine.resetTheme();
          GhostIdeAppLoader.getThemeEngine().resetTheme();
          ((GhostIdeAppLoader) getApplicationContext()).onThemeChange();
          recreate();
        });
    dialog.create().show();
  }

  void _seechackswich() {
    if (ru.contains("rup")) deftheme.setValue(true);
    if (sve.contains("getAutoSave")) autoSaveText.setValue(true);
    if (materialYou.contains("materialYou")) materialYous.setValue(true);
    else materialYous.setValue(false);
    if (thememanagersoft.contains("effect")) effect.setValue(true);
    if (thememanagersoft.getString("thememanagersoft", "").equals("ok"))
      walpapersystem.setValue(true);
    else walpapersystem.setValue(false);
    if (ru.getBoolean("live", false) == true) livemodel.setValue(true);
    else livemodel.setValue(false);
    if (setfont.getBoolean("seek", false) == true) seek.setValue(true);
    else seek.setValue(false);
    if (setfont.getBoolean("minimap", false) == true) minimap.setValue(true);
    else minimap.setValue(false);
    if (setfont.getBoolean("blur", false) == true) minimap.setValue(true);
    else minimap.setValue(false);
    if (GhostIdeAppLoader.getPrefManager().getBoolean("breaks", false) == true)
      breaklevelmodel.setValue(true);
    else breaklevelmodel.setValue(false);
    if (Analyzercod.getBoolean("Analyzercod", false) == true) codeAZ.setValue(true);
    else codeAZ.setValue(false);
    List<String> fb = new ArrayList<>();
    fb.add(getString(R.string.custom_icons));
    fb.add(getString(R.string.termthemes));
    fb.add(getString(R.string.scriptcustom));
    fb.add(getString(R.string.customthemeapp));
    fb.add(getString(R.string.customchareditor));
    fb.add(getString(R.string.cursoreditoricon));
    fb.add(getString(R.string.backgroundimageeditor));
    fb.add(getString(R.string.glow_effect));
    fb.add(getString(R.string.Customize_font));
    fb.add(getString(R.string.fontsize));
    grids.setValue(gridMode.contains("gride"));
    rvsetting.setLayoutManager(new LinearLayoutManager(this));
    rvsetting.setAdapter(
        new SettingAdapter(
            (pos, view, str) -> {
              switch (pos) {
                case 0 -> initIconColors();
                case 1 -> terminalTheme();
                case 2 -> CustomPythonCode();
                case 3 -> themeSelector();
                case 4 -> getCustomChar();
                case 5 -> new IconCursorImpl(SettingAppActivity.this);
                case 6 -> getVideoBackground();
                case 7 -> showEF();
                case 8 -> customDataRow(
                    "Custom Font Editor", "type dir font .ttf format... ", "mfont", setfont);
                case 9 -> setFontsize();
              }
            },
            fb));
  }

  void setFontsize() {
    var di = new MaterialAlertDialogBuilder(this);
    var bind = LayoutEditorSizeBlurBinding.inflate(getLayoutInflater());
    bind.slider.setTrackIconActiveStart(
        MaterialShapes.createShapeDrawable(MaterialShapes.SOFT_BURST));
    di.setTitle("Font Size");
    di.setMessage("set font in 6.0 ~ 30.1");
    bind.slider.setValueFrom(6.0f);
    bind.slider.setValueTo(30.0f);
    if (setfont != null) bind.slider.setValue(setfont.getFloat("fontsize", 6));
    di.setNeutralButton(
        android.R.string.ok,
        (p, d) -> setfont.edit().putFloat("fontsize", bind.slider.getValue()).apply());
    di.setView(bind.getRoot());
    di.show();
  }

  void setBlursize() {
    var di = new MaterialAlertDialogBuilder(this);
    var bind = LayoutEditorSizeBlurBinding.inflate(getLayoutInflater());
    bind.slider.setTrackIconActiveStart(
        MaterialShapes.createShapeDrawable(MaterialShapes.SOFT_BURST));
    di.setTitle("Blur Size");
    di.setMessage("set blur in 1~25");
    if (thememanagersoft != null) bind.slider.setValue(thememanagersoft.getFloat("br", 1));
    di.setNeutralButton(
        android.R.string.ok,
        (p, d) -> thememanagersoft.edit().putFloat("br", bind.slider.getValue()).apply());
    di.setView(bind.getRoot());
    di.show();
  }

  void showMessage(String s) {
    Toast.makeText(getApplicationContext(), s, Toast.LENGTH_SHORT).show();
  }

  private void initIconColors() {
    var dialog = new MaterialAlertDialogBuilder(this);
    dialog.setTitle(getString(R.string.select_icon_app));
    dialog.setPositiveButton(android.R.string.cancel, null);
    dialog.setMessage(getString(R.string.set_custom_icon_message));
    var list = new ListView(this);
    list.setLayoutParams(
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT));
    dialog.setView(list);
    list.setDividerHeight(0);
    list.setDivider(new ColorDrawable(Color.TRANSPARENT));
    list.setOnItemClickListener(
        (_param1, _param2, _param3, _param4) -> {
          final int position = _param3;
          var myicon = new AppIconManager(SettingAppActivity.this, position);
          myicon.setIconManager();
          iconSpash.edit().putInt("iconSpash", position).apply();
        });
    var modelimpl = new AppIconManagerImpl();
    modelimpl.bind();
    list.setAdapter(new ListAppIconAd(modelimpl.getModel()));
    ((BaseAdapter) list.getAdapter()).notifyDataSetChanged();
    dialog.show();
  }

  void terminalTheme() {
    datarow(
        getString(R.string.custom_theme_terminal),
        getString(R.string.select_property_theme),
        "themes");
  }

  void CustomPythonCode() {
    datarow(
        getString(R.string.custom_python_code), getString(R.string.type_python_script), "Script");
  }

  void getCustomChar() {
    datarow(getString(R.string.custom_char_editor), getString(R.string.select_char_name), "chars");
  }

  void getVideoBackground() {
    datarow(
        getString(R.string.custom_image_background), getString(R.string.select_dir_image), "dir");
  }

  void datarow(String title, String hint, String key) {
    var sheet = new LayoutSheetEditText(this);
    sheet.setTitle(title);
    var input = sheet.getInputLayout();
    sheet.setText(getvb.getString(key, ""));
    input.setHint(hint);
    sheet.setokClick(
        v -> {
          getvb.edit().putString(key, sheet.getText()).apply();
          sheet.dismiss();
          Toast.makeText(
                  getApplicationContext(),
                  key + " : " + sheet.getText().trim() + "Done!",
                  Toast.LENGTH_SHORT)
              .show();
        });
    sheet.setnoClick(
        v -> {
          getvb.edit().remove(key).apply();
          sheet.dismiss();
        });
    sheet.show();
  }

  void customDataRow(String title, String hint, String key, SharedPreferences prf) {
    var sheet = new LayoutSheetEditText(this);
    sheet.setTitle(title);
    var input = sheet.getInputLayout();
    sheet.setText(prf.getString(key, ""));
    input.setHint(hint);
    sheet.setokClick(
        v -> {
          prf.edit().putString(key, sheet.getText()).apply();
          sheet.dismiss();
          Toast.makeText(
                  getApplicationContext(),
                  key + " : " + sheet.getText().trim() + "Done!",
                  Toast.LENGTH_SHORT)
              .show();
        });
    sheet.setnoClick(
        v -> {
          prf.edit().remove(key).apply();
          sheet.dismiss();
        });
    sheet.show();
  }

  void showthemeeruda() {
    ErudaThemes currentTheme = ErudaThemeManager.getCurrentTheme(this);
    String[] themeNames = ErudaThemes.getAllThemeNames();
    int currentIndex = Arrays.asList(themeNames).indexOf(currentTheme.getThemeName());
    new MaterialAlertDialogBuilder(this)
        .setTitle("select theme eruda")
        .setSingleChoiceItems(
            themeNames,
            currentIndex,
            (dialog, which) ->
                ErudaThemeManager.saveTheme(SettingAppActivity.this, ErudaThemes.values()[which]))
        .setNegativeButton(android.R.string.ok, null)
        .show();
  }

  void showEF() {
    PowerModeEffectManager.EffectType currentEffect = EffectTypeManager.getCurrentTheme(this);
    String[] effectNames = PowerModeEffectManager.EffectType.getAllName();
    int currentIndex = -1;
    for (int i = 0; i < PowerModeEffectManager.EffectType.values().length; i++) {
      if (PowerModeEffectManager.EffectType.values()[i] == currentEffect) {
        currentIndex = i;
        break;
      }
    }
    new MaterialAlertDialogBuilder(this)
        .setTitle("Select Effect Type")
        .setSingleChoiceItems(
            effectNames,
            currentIndex,
            (dialog, which) ->
                EffectTypeManager.saveTheme(
                    SettingAppActivity.this, PowerModeEffectManager.EffectType.values()[which]))
        .setPositiveButton(android.R.string.ok, (dialog, which) -> dialog.dismiss())
        .show();
  }

  private View findViewByStringId(String viewIdString) {
    if (viewIdString == null) return null;
    switch (viewIdString) {
      case "materialYous":
        return materialYous;
      case "effect":
        return effect;
      case "grids":
        return grids;
      case "blurmodel":
        return blurmodel;
      case "walpapersystem":
        return walpapersystem;
      case "deftheme":
        return deftheme;
      case "autoSaveText":
        return autoSaveText;
      case "codeAZ":
        return codeAZ;
      case "livemodel":
        return livemodel;
      case "seek":
        return seek;
      case "minimap":
        return minimap;
      case "breaklevelmodel":
        return breaklevelmodel;
      case "windowsize":
        return windowsize;
      case "themecustom":
        return themecustom;
      case "erudathemes":
        return erudathemes;
      case "jointogithub":
        return jointogithub;
      case "blurmod":
        return blurmod;
      default:
        return null;
    }
  }

  private void highlightView(View view) {
    if (view == null) return;

    view.post(
        () -> {
          int[][] states = new int[][] {new int[] {android.R.attr.state_pressed}, new int[] {}};

          int[] colors = new int[] {Color.argb(60, 66, 133, 244), Color.TRANSPARENT};

          ColorStateList colorStateList = new ColorStateList(states, colors);

          Drawable mask = new ColorDrawable(Color.WHITE);

          RippleDrawable rippleDrawable =
              new RippleDrawable(colorStateList, view.getBackground(), mask);
          rippleDrawable.setRadius(Math.max(view.getWidth(), view.getHeight()));

          Drawable originalBg = view.getBackground();
          view.setBackground(rippleDrawable);

          view.setPressed(true);

          view.postDelayed(
              () -> {
                view.setPressed(false);
                view.setBackground(originalBg);
              },
              400);
        });
  }
}
