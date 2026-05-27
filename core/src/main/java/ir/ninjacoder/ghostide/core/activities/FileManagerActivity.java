/**
 * Comment by ghost ide
 *
 * @author: Ninjacoder
 */
package ir.ninjacoder.ghostide.core.activities;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.PorterDuff;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import org.greenrobot.eventbus.Subscribe;
import ir.ninjacoder.ghostide.core.model.fileeventbs.FileChangeEvent;
import ir.ninjacoder.prograsssheet.search.events.OpenFileWithSearchEvent;
import org.greenrobot.eventbus.EventBus;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import android.view.MenuItem;
import android.text.TextUtils;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.gson.reflect.TypeToken;
import ir.ninjacoder.ghostide.core.history.FileHistoryBottomSheet;
import com.hzy.lib7z.Z7Extractor;
import com.ninjacoder.jgit.GitClone;
import com.ninjacoder.jgit.GsonToClass;
import com.ninjacoder.jgit.apk.ApkUtilData;
import com.ninjacoder.jgit.childer.LayoutBinder;
import com.ninjacoder.jgit.childer.TextFind;
import com.ninjacoder.jgit.childer.TextFindListener;
import com.ninjacoder.jgit.search.SearchCallBack;
import ir.ninjacoder.ghostide.core.NetworkChangeReceiver;
import ir.ninjacoder.ghostide.core.adapter.ToolbarListFileAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import ir.ninjacoder.ghostide.core.appupdate.UpadteAppView;
import ir.ninjacoder.ghostide.core.config.IconRes;
import ir.ninjacoder.ghostide.core.editor.PluginCompressorPgb;
import ir.ninjacoder.ghostide.core.editor.PluginExtractor;
import ir.ninjacoder.ghostide.core.editor.PluginextractorFace;
import ir.ninjacoder.ghostide.core.enums.FileConentChange;
import ir.ninjacoder.ghostide.core.git.GithubProfileImpl;
import ir.ninjacoder.ghostide.core.git.JgitHelperImpl;
import ir.ninjacoder.ghostide.core.marco.binder.ThemeChkerErrorBinder;
import ir.ninjacoder.ghostide.core.marco.binder.bindchilder.GhostToast;
import ir.ninjacoder.ghostide.core.marco.search.SearchBarImpl;
import ir.ninjacoder.ghostide.core.model.filemanager.FileManagerModel;
import ir.ninjacoder.ghostide.core.model.filemanager.FileState;
import ir.ninjacoder.ghostide.core.mult.MultiSelectionActionView;
import ir.ninjacoder.ghostide.core.mult.MultiSelectionAction;
import androidx.core.content.FileProvider;
import ir.ninjacoder.ghostide.core.mult.MultiSelectionManager;
import ir.ninjacoder.prograsssheet.GTheme;
import ir.ninjacoder.prograsssheet.history.FileHistoryViewModel;
import androidx.lifecycle.ViewModelProvider;
import ir.ninjacoder.prograsssheet.trash.TrashManager;
import ir.ninjacoder.prograsssheet.fileinfo.CoroutineManager;
import ir.ninjacoder.prograsssheet.view.RenameDialogFragmentImpl;
import java.util.concurrent.TimeUnit;
import net.lingala.zip4j.ZipFile;
import ir.ninjacoder.ghostide.core.utils.GhostFileUtilImpl;
import ir.ninjacoder.ghostide.core.widget.*;
import ir.ninjacoder.prograsssheet.search.GlobalSearchBottomSheet;
import ir.ninjacoder.prograsssheet.view.ParticleDisintegrationView;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import ir.ninjacoder.ghostide.PluginManager.IntentHelper;
import ir.ninjacoder.ghostide.core.R;
import ir.ninjacoder.ghostide.core.store.StoreAcitvity;
import ir.ninjacoder.ghostide.core.adapter.FileManagerAd;
import ir.ninjacoder.ghostide.core.adapter.ViewType;
import ir.ninjacoder.ghostide.core.compressor.TarGzExtractor;
import ir.ninjacoder.ghostide.core.compressor.XmlToSvg;
import ir.ninjacoder.ghostide.core.compressor.ZxExtractor;
import ir.ninjacoder.ghostide.core.marco.AS;
import ir.ninjacoder.ghostide.core.marco.ApkInstaller;
import ir.ninjacoder.ghostide.core.marco.ColorView;
import ir.ninjacoder.ghostide.core.marco.FileShareManager;
import ir.ninjacoder.ghostide.core.marco.FileTree;
import ir.ninjacoder.ghostide.core.marco.FtpDownloader;
import ir.ninjacoder.ghostide.core.marco.HsiZip;
import ir.ninjacoder.ghostide.core.marco.JadxDecompiler;
import ir.ninjacoder.ghostide.core.marco.NinjaMacroFileUtil;
import ir.ninjacoder.ghostide.core.pl.PluginChildRegistry;
import ir.ninjacoder.ghostide.core.utils.AnimUtils;
import ir.ninjacoder.ghostide.core.utils.DataUtil;
import ir.ninjacoder.ghostide.core.utils.FileUtil;
import ir.ninjacoder.ghostide.core.databin.FileMaker;
import ir.ninjacoder.ghostide.core.databinding.FiledirBinding;
import ir.ninjacoder.ghostide.core.filehelper.CreatorModule;
import ir.ninjacoder.ghostide.core.filehelper.FactoryModelProject;
import ir.ninjacoder.ghostide.core.git.GitListSheet;
import ir.ninjacoder.ghostide.core.interfaces.FileCallBack;
import ir.ninjacoder.ghostide.core.marco.binder.BindJpegWall;
import ir.ninjacoder.ghostide.core.marco.binder.BinderRecyclerview1;
import ir.ninjacoder.ghostide.core.marco.editorface.ClassNodePaserImpl;
import ir.ninjacoder.ghostide.core.model.IconShop;
import ir.ninjacoder.ghostide.core.model.ListSheet;
import ir.ninjacoder.ghostide.core.model.ZipFileShow;
import ir.ninjacoder.ghostide.core.model.dataobject.ShortcutInfoImpl;
import ir.ninjacoder.ghostide.core.pl.PluginLoaderImpl;
import ir.ninjacoder.ghostide.core.project.ProjectMaker;
import ir.ninjacoder.ghostide.core.recyclerview.RecyclerViewHelper;
import ir.ninjacoder.ghostide.core.services.FileEventUser;
import ir.ninjacoder.ghostide.core.tasks.FileWatcher;
import ir.ninjacoder.ghostide.core.tasks.FileWatcherService;
import ir.ninjacoder.ghostide.core.tasks.FileWatcherServiceConnection;
import ir.ninjacoder.ghostide.core.terminal.TerminalActivity;
import ir.ninjacoder.ghostide.core.utils.DialogUtil;
import ir.ninjacoder.ghostide.core.utils.ObjectUtils;
import ir.ninjacoder.ghostide.core.utils.VectorHelper;
import ir.ninjacoder.ghostide.core.widget.GhostWebMaterialDialog;
import ir.ninjacoder.ghostide.core.widget.component.fastscrollcompat.FastScrollerBuilder;
import ir.ninjacoder.prograsssheet.MusicSheet;
import ir.ninjacoder.prograsssheet.listchild.Child;
import ninja.coder.appuploader.data.SnippetManagerImpl;
import ninjacoder.ghostide.androidtools.r8.android.R8Tools;
import org.greenrobot.eventbus.ThreadMode;
import storage.sdcard.SdCardUtil;
import ir.ninjacoder.ghostide.core.layoutmanager.NavigationViewCompnet;
import androidx.recyclerview.selection.ItemDetailsLookup;
import androidx.recyclerview.selection.ItemKeyProvider;
import androidx.recyclerview.selection.SelectionTracker;
import androidx.recyclerview.selection.StorageStrategy;
import ir.ninjacoder.prograsssheet.deepseek.ui.DeepSeekActivity;

public class FileManagerActivity extends BaseCompat
    implements FileManagerAd.onClick,
        FileWatcher.OnFileChangeListener,
        FileManagerAd.OnFileOperationStateChangeListener,
        NetworkChangeReceiver.CallBackNetWork {

  public String Folder = "";
  protected SdCardUtil externalspace;
  protected AlertDialog maindialogPrfex;
  protected FastScrollerBuilder fast;
  protected FileEventUser user;
  private String staticstring = "";
  private FileManagerAd fileListItem;
  private String CreateFolder = "";
  private String GetTab = "";
  private String tab = "";
  private int n = 0;
  private ProjectMaker projectMaker;
  private double positionTabs = 0;
  protected SharedPreferences gridMode;
  private boolean staticStorage = false;
  private String version = "";
  private double post = 0;
  private int newpos = 0;
  private FiledirBinding bind;
  private List<String> list = new ArrayList<>();
  private List<String> folderList = new ArrayList<>();
  private List<String> fileList = new ArrayList<>();
  private List<FileManagerModel> fileModels = new ArrayList<>();
  private List<FileManagerModel> filteredFileModels = new ArrayList<>();
  private ArrayList<HashMap<String, Object>> newlistmap = new ArrayList<>();
  private ArrayList<String> pv = new ArrayList<>();
  private ArrayList<HashMap<String, Object>> upfile = new ArrayList<>();
  private ArrayList<HashMap<String, Object>> projectdata = new ArrayList<>();
  private Intent intentgetSettings = new Intent();
  private SharedPreferences shp;
  private Intent activitiy = new Intent();
  private ProgressDialog unzip;
  private SharedPreferences soglo;
  private SharedPreferences np;
  private SharedPreferences dismoveFile;
  private ProgressDialog prodel;
  private ProgressDialog proveg;
  private Intent getabout = new Intent();
  private Intent void10 = new Intent();
  private SharedPreferences sd;
  private SharedPreferences delfile;
  private ProgressDialog copydir;
  private ProgressDialog copypath;
  private Intent getJavaLayoutManager = new Intent();
  private SharedPreferences zipCuntishen;
  private Intent govirwFilm = new Intent();
  private SharedPreferences war;
  private SearchBarImpl searchbarimpl;
  private Intent finalintentpostfont = new Intent();
  private Intent intentgetLogCat = new Intent();
  private SharedPreferences tmp;
  private Intent musicShow = new Intent();
  private SharedPreferences base;
  private SharedPreferences save_path;
  private SharedPreferences materialYou;
  private SharedPreferences book;
  private ArrayList<HashMap<String, Object>> listBookmark = new ArrayList<>();
  private HashMap<String, Object> mapz32 = new HashMap<>();
  private GridLayoutManager gridLayoutManager;
  private SharedPreferences sharedPreferences;
  private FileWatcherServiceConnection fileEventRelay;
  private boolean isFileWatcherBound = false;
  private ShortcutInfoImpl sh;
  private ExecutorService executor;
  private View mview;
  private List<Child> listchild = new ArrayList<>();
  private boolean fileWatcherBindingRequested = false, isMultiSelectionMode = false;
  private NetworkChangeReceiver networkChangeReceiver;
  private MultiSelectionActionView multiSelectionView;
  private View.OnClickListener fabOriginalClickListener;
  private boolean isExitingSelection = false;
  private SelectionTracker<Long> selectionTracker;
  private List<String> breadcrumbRealPaths = new ArrayList<>();
  private int currentPosition = 0;
  private String pendingHighlightPath = null;
  private FileHistoryViewModel historyViewModel;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    bind = FiledirBinding.inflate(LayoutInflater.from(this));
    ViewCompat.setOnApplyWindowInsetsListener(
        bind.getRoot(),
        (v, insets) -> {
          Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
          v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
          return insets;
        });

    setContentView(bind.getRoot());
    initialize();
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_DENIED
        || ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_DENIED) {
      ActivityCompat.requestPermissions(
          this,
          new String[] {
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE
          },
          1000);
    } else {
      initStartApp();
    }
  }

  @Override
  public void onRequestPermissionsResult(
      int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (requestCode == 1000) {
      initStartApp();
    }
  }

  private void initialize() {

    gridLayoutManager = new GridLayoutManager(this, 1);
    if (gridLayoutManager != null) {
      bind.recyclerview2.setLayoutManager(gridLayoutManager);
    }
    gridMode = getSharedPreferences("gride", Activity.MODE_PRIVATE);
    fileListItem = new FileManagerAd(FileManagerActivity.this, this, listchild);
    fileModels = new ArrayList<>();
    filteredFileModels = new ArrayList<>();
    bind.recyclerview2.setAdapter(fileListItem);

    fileListItem.submitList(new ArrayList<>(fileModels));
    fileListItem.setOnFileOperationStateChangeListener(this);
    shp = getSharedPreferences("shp", Activity.MODE_PRIVATE);
    soglo = getSharedPreferences("soglo", Activity.MODE_PRIVATE);
    np = getSharedPreferences("np", Activity.MODE_PRIVATE);
    dismoveFile = getSharedPreferences("DismoveFile", Activity.MODE_PRIVATE);
    sd = getSharedPreferences("sd", Activity.MODE_PRIVATE);
    delfile = getSharedPreferences("delfile", Activity.MODE_PRIVATE);
    zipCuntishen = getSharedPreferences("zipCuntishen", Activity.MODE_PRIVATE);
    war = getSharedPreferences("war", Activity.MODE_PRIVATE);
    tmp = getSharedPreferences("tmp", Activity.MODE_PRIVATE);
    base = getSharedPreferences("base", Activity.MODE_PRIVATE);
    save_path = getSharedPreferences("save_path", Activity.MODE_PRIVATE);
    materialYou = getSharedPreferences("materialYou", Activity.MODE_PRIVATE);
    executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    book = getSharedPreferences(FileBookmarkActivity.keybookmark, Activity.MODE_PRIVATE);
    sh = new ShortcutInfoImpl(FileManagerActivity.this, Folder);
    new PluginLoaderImpl().runInFileManager(this);
    networkChangeReceiver = new NetworkChangeReceiver(this);
    IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
    this.registerReceiver(networkChangeReceiver, filter);
    historyViewModel = new ViewModelProvider(this).get(FileHistoryViewModel.class);
    multiSelectionView = bind.multiSelectionActions;
    if (Build.VERSION.SDK_INT >= 21)
      getWindow().setNavigationBarColor(MaterialColors.getColor(this, ObjectUtils.Back, 0));
    if (Build.VERSION.SDK_INT >= 21)
      getWindow()
          .setStatusBarColor(
              MaterialColors.getColor(this, ObjectUtils.colorSurfaceContainerHigh, 0));
    getWindow()
        .getDecorView()
        .setBackgroundColor(
            MaterialColors.getColor(this, ObjectUtils.colorSurfaceContainerHigh, 0));
    bind.recyclerview2.addOnScrollListener(
        new RecyclerView.OnScrollListener() {
          @Override
          public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
            if (dy > 0) {
              bind.fabAdd.hide();
              bind.fabDeepSeek.hide();
            } else if (dy < 0) {
              bind.fabAdd.show();
              bind.fabDeepSeek.show();
            }
          }
        });
    bind.searchbar.setCallBack(
        new SearchCallBack() {
          @Override
          public void onTextChange(String text) {
            if (fileListItem != null) {
              fileListItem.filter(text);
            }
          }

          @Override
          public void onafterTextChanged(Editable edit, String code) {
            if (edit.toString().isEmpty()) {
              fileListItem.clearFilter();
            }
          }
        });
    if (getIntent().hasExtra("filePath")) {
      String filePath = getIntent().getStringExtra("filePath");
      if (filePath != null && new File(filePath).exists()) {
        Folder = filePath;
        reLoadFile();
      } else {
        DataUtil.showMessage(this, "Error: File path is invalid!");
      }
    }
    bind.viewChild.setVisibility(View.GONE);
    searchbarimpl = new SearchBarImpl(bind.searchbar, bind.searchfiledir);
    bind.searchfiledir.setOnClickListener(
        v -> {
          searchbarimpl.bindSearch(FileManagerActivity.this);
        });
    BackPressed();
    TypeChange();
    ThemeChaker();
    setupSearchModeMenu();
    mview = findViewById(R.id.view_filedir);
    GithubProfileImpl.bindByActivity(bind.githubusernametv, bind.githubavataric);
    bind.opendraw.setOnClickListener(
        c -> {
          bind.Drawer.open();
        });
    LayoutBinder.of(mview, ObjectUtils.Back);
    var helper =
        new RecyclerViewHelper(
            bind.recyclerview2,
            new RecyclerViewHelper.CallBackHelper() {
              @Override
              public void CallBackLeft(int displayPosition) {

                RecyclerView.ViewHolder vh =
                    bind.recyclerview2.findViewHolderForAdapterPosition(displayPosition);
                if (vh instanceof FileManagerAd.VH) {
                  FileManagerAd.VH myVH = (FileManagerAd.VH) vh;
                  if (myVH.isHeader) {

                    fileListItem.notifyItemChanged(displayPosition);
                    return;
                  }
                }

                FileManagerModel model = fileListItem.getItem(displayPosition);
                if (model == null) return;

                int originalPos = fileListItem.getOriginalPosition(displayPosition);
                if (originalPos >= 0 && originalPos < fileModels.size()) {
                  MakeZipFileFromThread(originalPos);
                  fileListItem.notifyItemChanged(displayPosition); // برگرداندن آیتم به حالت عادی
                }
              }

              @Override
              public void CallBackRight(int displayPosition) {
                RecyclerView.ViewHolder vh =
                    bind.recyclerview2.findViewHolderForAdapterPosition(displayPosition);
                if (vh instanceof FileManagerAd.VH) {
                  FileManagerAd.VH myVH = (FileManagerAd.VH) vh;
                  if (myVH.isHeader) {
                    fileListItem.notifyItemChanged(displayPosition);
                    return;
                  }
                }

                FileManagerModel model = fileListItem.getItem(displayPosition);
                if (model == null) return;

                int originalPos = fileListItem.getOriginalPosition(displayPosition);
                if (originalPos >= 0 && originalPos < fileModels.size()) {
                  removedFiles(originalPos);
                  fileListItem.notifyItemChanged(displayPosition);
                }
              }
            });

    projectMaker =
        new ProjectMaker(
            Folder,
            FileManagerActivity.this,
            () -> {
              reLoadFile();
            });

    List<Child> pluginChildren = PluginChildRegistry.getFileManagerChildren();
    for (Child child : pluginChildren) {
      addChild(child);
    }
    setupSelectionTracker();
    if (multiSelectionView != null) {
      setupMultiSelection();
      multiSelectionView.hide();
    }
    bind.fabDeepSeek.setOnClickListener(
        v -> {
          Intent deepSeekIntent = new Intent(FileManagerActivity.this, DeepSeekActivity.class);
          startActivity(deepSeekIntent);
          v.animate()
              .scaleX(0.8f)
              .scaleY(0.8f)
              .setDuration(100)
              .withEndAction(
                  () -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                  })
              .start();
        });
  }

  private void setupSelectionTracker() {
    selectionTracker =
        new SelectionTracker.Builder<>(
                "file_selection",
                bind.recyclerview2,
                fileListItem.getFileKeyProvider(),
                fileListItem.getFileItemDetailsLookup(bind.recyclerview2),
                StorageStrategy.createLongStorage())
            .build();

    fileListItem.setSelectionTracker(selectionTracker);

    selectionTracker.addObserver(
        new SelectionTracker.SelectionObserver<Long>() {
          @Override
          public void onSelectionChanged() {
            super.onSelectionChanged();
            int selectedCount = selectionTracker.getSelection().size();

            if (selectedCount > 0) {
              if (!isMultiSelectionMode) {
                isMultiSelectionMode = true;
                enterMultiSelectionMode(selectedCount);
              }
              if (multiSelectionView != null) {
                multiSelectionView.setSelectedCount(selectedCount);
                boolean allSelected = selectedCount == fileListItem.getItemCount();
                multiSelectionView.setSelectAllChecked(allSelected);

                if (!multiSelectionView.isShowing()) {
                  multiSelectionView.show();
                }
              }
            } else {

              if (multiSelectionView != null) {
                multiSelectionView.setSelectedCount(0);
                multiSelectionView.setSelectAllChecked(false);
              }
            }
          }

          @Override
          public void onSelectionRestored() {
            super.onSelectionRestored();
            int selectedCount = selectionTracker.getSelection().size();
            if (selectedCount > 0) {
              if (!isMultiSelectionMode) {
                isMultiSelectionMode = true;
                enterMultiSelectionMode(selectedCount);
              }
              if (multiSelectionView != null) {
                multiSelectionView.setSelectedCount(selectedCount);
                boolean allSelected = selectedCount == fileListItem.getItemCount();
                multiSelectionView.setSelectAllChecked(allSelected);

                if (!multiSelectionView.isShowing()) {
                  multiSelectionView.show();
                }
              }
            } else {
              if (multiSelectionView != null) {
                multiSelectionView.setSelectedCount(0);
                multiSelectionView.setSelectAllChecked(false);
              }
            }
          }
        });
  }

  public void exitMultiSelectionMode() {
    if (isExitingSelection) return;
    isExitingSelection = true;
    if (Looper.myLooper() != Looper.getMainLooper()) {
      runOnUiThread(() -> exitMultiSelectionMode());
      return;
    }

    if (selectionTracker != null) {
      selectionTracker.clearSelection();
    }

    isMultiSelectionMode = false;

    if (multiSelectionView != null) {
      multiSelectionView.hide();
      multiSelectionView.setSelectAllChecked(false);
    }

    if (fileListItem != null) {
      fileListItem.clearHighlights();
      fileListItem.notifyDataSetChanged();
    }

    isExitingSelection = false;
  }

  public void clearSelection() {
    if (selectionTracker != null && selectionTracker.hasSelection()) {
      selectionTracker.clearSelection();
    }
  }

  @Override
  public void onStateChanged(FileConentChange newState) {
    // TODO: Implement this method
    GhostFileUtilImpl.changeIconFab(getFab(), newState);
  }

  public FileManagerAd getFileManagerAd() {
    return fileListItem;
  }

  private int getOriginalPosition(int filteredPosition) {
    if (fileListItem != null) {
      return fileListItem.getOriginalPosition(filteredPosition);
    }
    return -1;
  }

  private void setupMultiSelection() {
    if (multiSelectionView == null) return;

    multiSelectionView.removeAllActions();
    multiSelectionView.addAction(MultiSelectionAction.COPY);
    multiSelectionView.addAction(MultiSelectionAction.MOVE);
    multiSelectionView.addAction(MultiSelectionAction.DELETE);
    multiSelectionView.addAction(MultiSelectionAction.SHARE);
    multiSelectionView.addAction(MultiSelectionAction.RENAME);

    multiSelectionView.setOnActionClickListener(
        new MultiSelectionActionView.OnActionClickListener() {
          @Override
          public void onActionClick(MultiSelectionAction action) {
            performMultiSelectionAction(action);
          }

          @Override
          public void onCloseClick() {
            exitMultiSelectionMode();
          }

          @Override
          public void onSelectAllClick(boolean isChecked) {
            selectAllFiles();
          }
        });
  }

  void TypeChange() {
    if (gridMode.contains("gride")) {
      setViewType(ViewType.GRID);
    } else {
      setViewType(ViewType.ROW);
    }
  }

  public void enterMultiSelectionMode(int count) {
    isMultiSelectionMode = true;
    if (multiSelectionView != null) {
      multiSelectionView.setSelectedCount(count);
      multiSelectionView.show();
    }
  }

  public void selectAllFiles() {
    if (selectionTracker == null) return;

    int itemCount = fileListItem.getItemCount();
    boolean allCurrentlySelected = selectionTracker.getSelection().size() == itemCount;

    if (allCurrentlySelected) {
      // همه انتخاب شدن، حالا همه رو لغو انتخاب کن
      selectionTracker.clearSelection();
      if (multiSelectionView != null) {
        multiSelectionView.setSelectedCount(0);
        multiSelectionView.setSelectAllChecked(false);
        // توجه: اینجا exitMultiSelectionMode() صدا زده نمیشه
      }
    } else {
      // همه رو انتخاب کن
      for (int i = 0; i < itemCount; i++) {
        selectionTracker.select((long) i);
      }
      if (multiSelectionView != null) {
        multiSelectionView.setSelectedCount(itemCount);
        multiSelectionView.setSelectAllChecked(true);
      }
    }
  }

  private void performMultiSelectionAction(MultiSelectionAction action) {
    List<String> selectedPaths = fileListItem.getSelectedPaths();
    if (selectedPaths.isEmpty()) {
      exitMultiSelectionMode();
      return;
    }

    final List<String> pathsToProcess = new ArrayList<>(selectedPaths);

    switch (action) {
      case COPY:
        copySelectedFiles(pathsToProcess);
        break;
      case MOVE:
        moveSelectedFiles(pathsToProcess);
        break;
      case DELETE:
        deleteSelectedFiles(pathsToProcess);
        break;
      case SHARE:
        shareSelectedFiles(pathsToProcess);
        clearSelectionAndExit();
        break;
      case RENAME:
        if (pathsToProcess.size() == 1) {
        } else {
          Toast.makeText(this, "فقط یک فایل میتونه تغییر نام بده", Toast.LENGTH_SHORT).show();
        }
        clearSelectionAndExit();
        break;
    }
  }

  private Executor uiExecutor() {
    return command -> runOnUiThread(command);
  }

  private void copySelectedFiles(List<String> paths) {
    if (paths.isEmpty()) {
      Toast.makeText(this, "هیچ فایلی انتخاب نشده است", Toast.LENGTH_SHORT).show();
      return;
    }
    clearSelectionAndExit();
    Toast.makeText(this, paths.size() + " فایل برای کپی ذخیره شد", Toast.LENGTH_SHORT).show();
    multiSelectionView.setActionCopyLayout(
        "paste",
        R.drawable.paste_white,
        it -> {
          if (Folder == null || Folder.isEmpty()) {
            Toast.makeText(it.getContext(), "مسیر مقصد نامعتبر است", Toast.LENGTH_SHORT).show();
            return;
          }
          FileUtil.moveFilesOrDirsByGhostideByList(
              paths,
              Folder,
              new FileUtil.OnFileChangeCall() {
                @Override
                public void onFileDone() {
                  reLoadFile();
                  multiSelectionView.setResetActionCopyLayout();
                  exitMultiSelectionMode();
                }

                @Override
                public void onFileError(String error) {
                  multiSelectionView.setResetActionCopyLayout();
                  Toast.makeText(it.getContext(), "خطا: " + error, Toast.LENGTH_SHORT).show();
                  exitMultiSelectionMode();
                }
              },
              true,
              it.getContext());
        });
  }

  private void clearSelectionAndExit() {
    if (selectionTracker != null) {
      selectionTracker.clearSelection();
    }
    if (multiSelectionView != null) {
      multiSelectionView.hide();
      multiSelectionView.setSelectAllChecked(false);
    }
    isMultiSelectionMode = false;
    if (fileListItem != null) {
      fileListItem.clearHighlights();
      fileListItem.notifyDataSetChanged();
    }
    reLoadFile();
  }

  private void moveSelectedFiles(List<String> paths) {
    if (paths.isEmpty()) {
      Toast.makeText(this, "هیچ فایلی انتخاب نشده است", Toast.LENGTH_SHORT).show();
      return;
    }
    Toast.makeText(this, paths.size() + " فایل برای انتقال ذخیره شد", Toast.LENGTH_SHORT).show();
    clearSelectionAndExit();
    multiSelectionView.setActionMoveLayout(
        "paste",
        R.drawable.paste_white,
        it -> {
          if (Folder == null || Folder.isEmpty()) {
            Toast.makeText(it.getContext(), "مسیر مقصد نامعتبر است", Toast.LENGTH_SHORT).show();
            return;
          }
          FileUtil.moveFilesOrDirsByGhostideByList(
              paths,
              Folder,
              new FileUtil.OnFileChangeCall() {
                @Override
                public void onFileDone() {
                  for (String oldPath : paths) {
                    String newPath = Folder + "/" + new File(oldPath).getName();
                    // ارسال رویداد جابجایی
                    EventBus.getDefault()
                        .post(new FileChangeEvent(FileChangeEvent.MOVE, oldPath, newPath));
                  }
                  reLoadFile();
                  multiSelectionView.setResetActionMoveLayout();
                  exitMultiSelectionMode();
                }

                @Override
                public void onFileError(String error) {
                  multiSelectionView.setResetActionMoveLayout();
                  Toast.makeText(it.getContext(), "خطا: " + error, Toast.LENGTH_SHORT).show();
                  exitMultiSelectionMode();
                }
              },
              false,
              it.getContext());
        });
  }

  private void deleteSelectedFiles(List<String> paths) {
    new MaterialAlertDialogBuilder(this)
        .setTitle("Delete Files")
        .setMessage("Are you sure you want to delete " + paths.size() + " file(s)?")
        .setPositiveButton(
            "Delete",
            (d, i) -> {
              CompletableFuture.supplyAsync(
                      () -> {
                        for (String path : paths) {
                          FileUtil.deleteFile(path);
                        }
                        return true;
                      },
                      executor)
                  .thenAcceptAsync(
                      result -> {
                        multiSelectionView.showProgress(false);
                        reLoadFile();
                        Toast.makeText(
                                FileManagerActivity.this,
                                paths.size() + " file(s) deleted",
                                Toast.LENGTH_SHORT)
                            .show();
                        exitMultiSelectionMode();
                      },
                      uiExecutor());
            })
        .setNegativeButton("Cancel", null)
        .show();
  }

  private void shareSelectedFiles(List<String> paths) {
    ArrayList<Uri> uris = new ArrayList<>();
    for (String path : paths) {
      File file = new File(path);
      Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
      uris.add(uri);
    }

    Intent shareIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
    shareIntent.setType("*/*");
    shareIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    startActivity(Intent.createChooser(shareIntent, "اشتراک گذاری"));

    exitMultiSelectionMode();
  }

  private void zipSelectedFilesAsync(List<String> paths) {
    String zipName = "archive_" + System.currentTimeMillis() + ".zip";
    String zipPath = Folder + "/" + zipName;

    multiSelectionView.showProgress(true);
    Toast.makeText(this, "start to zip " + paths.size() + " ...", Toast.LENGTH_SHORT).show();

    CompletableFuture.supplyAsync(
            () -> {
              try {
                ZipFile zipFile = new ZipFile(zipPath);
                for (String path : paths) {
                  File file = new File(path);
                  if (file.isDirectory()) {
                    zipFile.addFolder(file);
                  } else {
                    zipFile.addFile(file);
                  }
                }
                return true;
              } catch (Exception e) {
                Log.e("ZIP_ERROR", e.getMessage());
                return false;
              }
            },
            executor)
        .thenAcceptAsync(
            success -> {
              multiSelectionView.showProgress(false);
              if (success) {
                Toast.makeText(FileManagerActivity.this, "Done..." + zipName, Toast.LENGTH_SHORT)
                    .show();
                reLoadFile();
              } else {
                Toast.makeText(FileManagerActivity.this, "Error", Toast.LENGTH_SHORT).show();
              }
              exitMultiSelectionMode();
            },
            uiExecutor());
  }

  public ExrtaFab getFab() {
    return bind.fabAdd;
  }

  public NavigationViewCompnet getNav() {
    return bind.navs;
  }

  @Override
  public void ConnectionIS() {
    appUpdate();
  }

  @Override
  public void ConnectionNOT() {}

  private void setupSearchModeMenu() {
    bind.searchbar.setShowAvatar(true);
    bind.searchbar.showAvatarByGlideRes(R.drawable.ic_more_vert_white);
    bind.searchbar.setAvatarOnClickListener(
        v -> {
          var popup = new PopupMenu(this, v);
          var menu = popup.getMenu();
          var item1 = menu.add(0, 1, 0, getString(R.string.search_normal)).setCheckable(true);
          var item2 = menu.add(0, 2, 0, getString(R.string.search_regex)).setCheckable(true);
          var item3 = menu.add(0, 3, 0, getString(R.string.search_regex_case)).setCheckable(true);
          var item4 =
              menu.add(0, 4, 0, getString(R.string.search_regex_multiline)).setCheckable(true);
          var item5 = menu.add(0, 5, 0, getString(R.string.search_regex_dotall)).setCheckable(true);
          menu.setQwertyMode(true);

          var currentMode = fileListItem.getCurrentSearchMode();
          MenuItem checkedItem = null;
          switch (currentMode) {
            case NORMAL:
              checkedItem = item1;
              break;
            case REGEX:
              checkedItem = item2;
              break;
            case REGEX_CASE_INSENSITIVE:
              checkedItem = item3;
              break;
            case REGEX_MULTILINE:
              checkedItem = item4;
              break;
            case REGEX_DOTALL:
              checkedItem = item5;
              break;
            default:
              checkedItem = item1;
              break;
          }

          if (checkedItem != null) {
            checkedItem.setChecked(true);
          }

          popup.setOnMenuItemClickListener(
              item -> {
                FileManagerAd.SearchMode newMode;

                switch (item.getItemId()) {
                  case 1:
                    newMode = FileManagerAd.SearchMode.NORMAL;
                    break;
                  case 2:
                    newMode = FileManagerAd.SearchMode.REGEX;
                    break;
                  case 3:
                    newMode = FileManagerAd.SearchMode.REGEX_CASE_INSENSITIVE;
                    break;
                  case 4:
                    newMode = FileManagerAd.SearchMode.REGEX_MULTILINE;
                    break;
                  case 5:
                    newMode = FileManagerAd.SearchMode.REGEX_DOTALL;
                    break;
                  default:
                    newMode = FileManagerAd.SearchMode.NORMAL;
                    break;
                }

                fileListItem.setSearchMode(newMode);
                List<MenuItem> menus = Arrays.asList(item1, item2, item3, item4, item5);
                menus.forEach(i -> i.setChecked(i == item));

                var searchText = bind.searchbar.getText();
                if (!TextUtils.isEmpty(searchText)) {
                  fileListItem.filter(searchText.toString());
                }

                return true;
              });

          popup.show();
        });
  }

  private void bindFileWatcherService(File file) {
    if (fileEventRelay != null && fileEventRelay.isConnected()) {
      fileEventRelay.setFileToWatch(file);
      return;
    }

    if (fileEventRelay != null) {
      unbindFileWatcherService();
    }

    fileEventRelay = new FileWatcherServiceConnection(this);
    fileEventRelay.setFileToWatch(file);
    Intent intent = new Intent(this, FileWatcherService.class);

    try {
      startForegroundService(intent);
      fileWatcherBindingRequested = true;

      if (bindService(intent, fileEventRelay, Context.BIND_IMPORTANT)) {
        Log.d("TAG", "Binding to FileWatcherService requested");
      } else {
        fileWatcherBindingRequested = false;
        Log.e("TAG", "Failed to bind to FileWatcherService");
      }
    } catch (SecurityException e) {
      fileWatcherBindingRequested = false;
      Log.e("TAG", "Security exception binding to service", e);
    }
  }

  private void unbindFileWatcherService() {
    if (fileEventRelay != null) {
      if (fileEventRelay.isConnected() || !fileWatcherBindingRequested) {
        fileEventRelay.removeListenerFromService();
        unbindService(fileEventRelay);
      }
      fileEventRelay = null;
    }
    fileWatcherBindingRequested = false;
  }

  @Override
  public void onFileChanged(int event, String path) {}

  public String getSavePathByStringPrfns() {
    return save_path.getString("path", "");
  }

  public String getFolder() {
    return Folder;
  }

  void savePath() {
    if (save_path.contains("path")) {
      String savedPath = save_path.getString("path", "");
      if (!isRootOrInaccessiblePath(savedPath) && FileUtil.isExistFile(savedPath)) {
        Folder = savedPath;
        reLoadFile();
      } else {
        Folder = FileUtil.getExternalStorageDir();
        save_path.edit().putString("path", Folder).apply();
        reLoadFile();
      }
    } else {
      Folder = FileUtil.getExternalStorageDir();
      save_path.edit().putString("path", Folder).apply();
      reLoadFile();
    }
    IntentHelper.getFilePath = Folder;
    bindFileWatcherService(new File(Folder));
  }

  void setViewType(ViewType viewType) {
    if (fileListItem != null) {
      fileListItem.setViewType(viewType);
      if (viewType == ViewType.GRID) {
        gridLayoutManager.setSpanCount(2);
      } else {

        gridLayoutManager.setSpanCount(1);
        fast = new FastScrollerBuilder(bind.recyclerview2);
        fast.useMd2Style();
        fast.build();
      }
    }
  }

  private void initStartApp() {
    getWindow()
        .setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    unzip = new ProgressDialog(FileManagerActivity.this, ProgressDialog.THEME_DEVICE_DEFAULT_DARK);
    prodel = new ProgressDialog(FileManagerActivity.this, ProgressDialog.THEME_DEVICE_DEFAULT_DARK);
    proveg = new ProgressDialog(FileManagerActivity.this, ProgressDialog.THEME_DEVICE_DEFAULT_DARK);
    copydir =
        new ProgressDialog(FileManagerActivity.this, ProgressDialog.THEME_DEVICE_DEFAULT_DARK);
    copypath =
        new ProgressDialog(FileManagerActivity.this, ProgressDialog.THEME_DEVICE_DEFAULT_DARK);
    GradientDrawable u = new GradientDrawable();
    u.setColor(MaterialColors.getColor(this, ObjectUtils.Back, 0));
    u.setCornerRadius(25);
    u.setStroke(1, MaterialColors.getColor(this, ObjectUtils.TvColor, 0));
    externalspace = new SdCardUtil(this);
    if (getIntent().hasExtra("bookmarkDir")) {
      Folder = getIntent().getStringExtra("bookmarkDir");
      reLoadFile();
    } else {
      savePath();
    }
    user = new FileEventUser();
    user.setCallBack(
        () -> {
          Toast.makeText(getApplicationContext(), "File changed", Toast.LENGTH_LONG).show();
        });
    startService(new Intent(this, FileEventUser.class));
    sharedPreferences = getSharedPreferences("fileSp", Context.MODE_PRIVATE);
    RefreshTabs();

    AnimUtils.Worker(bind.fabAdd);

    FileConentChange currentState = FileConentChange.NONE;
    String currentFilePath = null;

    for (var entry : fileListItem.getFileContentStatesMap().entrySet()) {
      if (entry.getValue() != FileConentChange.NONE) {
        currentState = entry.getValue();
        currentFilePath = entry.getKey();
        break;
      }
    }

    GhostFileUtilImpl.changeIconFab(bind.fabAdd, currentState);
    ObjectUtils.setFab(bind.fabAdd);
    TrashManager.getInstance().scheduleAutoClean(24, 100);
    bind.fabAdd.setOnClickListener(
        v -> {
          FileConentChange fabState = FileConentChange.NONE;
          String filePath = null;

          for (var entry : fileListItem.getFileContentStatesMap().entrySet()) {
            if (entry.getValue() != FileConentChange.NONE) {
              fabState = entry.getValue();
              filePath = entry.getKey();
              break;
            }
          }

          switch (fabState) {
            case COPYING:
            case MOVEING:
              if (filePath != null) {
                GhostFileUtilImpl.impl(fabState, Folder, filePath, FileManagerActivity.this);
              }

              fileListItem.getFileContentStatesMap().clear();
              fileListItem.notifyDataSetChanged();

              bind.fabAdd.setIconResource(FileConentChange.NONE.getValue());
              ObjectUtils.setFab(bind.fabAdd);
              break;
            case NONE:
              DialogItemSheet();
              break;
          }
        });

    bind.navs.bindView(bind.Drawer);
    bind.navs
        .getMenu()
        .add(0, 1, 0, getString(R.string.menu_sandisk_card))
        .setIcon(R.drawable.drawer_item12);
    bind.navs
        .getMenu()
        .add(0, 2, 0, getString(R.string.menu_java_code))
        .setIcon(R.drawable.drawer_item14);
    bind.navs
        .getMenu()
        .add(0, 3, 0, getString(R.string.menu_terminal))
        .setIcon(R.drawable.drawer_item13);

    bind.navs
        .getMenu()
        .add(0, 4, 0, getString(R.string.menu_settings))
        .setIcon(R.drawable.drawer_item15);
    bind.navs
        .getMenu()
        .add(0, 5, 0, getString(R.string.menu_logcat_reader))
        .setIcon(R.drawable.drawer_item6);
    bind.navs.getMenu().add(0, 6, 0, getString(R.string.menu_icon_shop)).setIcon(R.drawable.icshop);
    bind.navs
        .getMenu()
        .add(0, 7, 0, getString(R.string.menu_update_app))
        .setIcon(R.drawable.drawer_item8);
    bind.navs
        .getMenu()
        .add(0, 8, 0, getString(R.string.menu_plugins_manager))
        .setIcon(R.drawable.drawer_item5);
    bind.navs
        .getMenu()
        .add(0, 9, 0, getString(R.string.menu_backup_theme))
        .setIcon(R.drawable.drawer_item7);
    bind.navs
        .getMenu()
        .add(0, 10, 0, getString(R.string.menu_bookmarks_beta))
        .setIcon(R.drawable.drawer_item4);
    bind.navs
        .getMenu()
        .add(0, 11, 0, getString(R.string.menu_apk_manager))
        .setIcon(R.drawable.drawer_item3);
    bind.navs
        .getMenu()
        .add(0, 12, 0, getString(R.string.menu_about))
        .setIcon(R.drawable.drawer_item11);
    bind.navs.getMenu().add(0, 14, 0, getString(R.string.menu_store)).setIcon(R.drawable.shop_24);
    bind.navs
        .getMenu()
        .add(0, 13, 0, getString(R.string.menu_exit))
        .setIcon(R.drawable.drawer_item1);
    bind.navs.getMenu().add(0, 15, 0, "Empty Trash").setIcon(R.drawable.delete);

    DrowerHandler();
  }

  private void moveToTrashWithUndo(String filePath, String fileName) {
    TrashManager.getInstance()
        .moveToTrash(
            filePath,
            new TrashManager.TrashCallback() {
              @Override
              public void onMoved(File trashFile) {
                removeFileFromLists(filePath);
                EventBus.getDefault()
                    .post(new FileChangeEvent(FileChangeEvent.DELETE, filePath, null));
                Snackbar snackbar =
                    Snackbar.make(bind.getRoot(), fileName + " moved to trash", 5000);

                snackbar.setAction(
                    "undo",
                    v -> {
                      TrashManager.getInstance()
                          .restoreFromTrash(
                              trashFile,
                              filePath,
                              new TrashManager.RestoreCallback() {
                                @Override
                                public void onRestored() {
                                  reLoadFile();
                                  Snackbar.make(bind.getRoot(), fileName + " restored", 2000)
                                      .show();
                                }

                                @Override
                                public void onError(Exception e) {
                                  Toast.makeText(
                                          FileManagerActivity.this,
                                          "Failed to restore",
                                          Toast.LENGTH_SHORT)
                                      .show();
                                }
                              });
                    });

                snackbar.addCallback(
                    new Snackbar.Callback() {
                      @Override
                      public void onDismissed(Snackbar snackbar, int event) {
                        if (event != DISMISS_EVENT_ACTION) {
                          CoroutineManager.runDelayed(
                              TimeUnit.HOURS.toMillis(24),
                              () -> {
                                TrashManager.getInstance().deletePermanently(trashFile, null);
                              });
                        }
                      }
                    });

                snackbar.show();

                if (fileModels.isEmpty()) {
                  bind.emptyview.show();
                }
              }

              @Override
              public void onError(Exception e) {
                Toast.makeText(FileManagerActivity.this, "Failed to trash file", Toast.LENGTH_SHORT)
                    .show();
              }
            });
  }

  private void deleteFilePermanently(String filePath, String fileName) {
    prodel.setTitle("Deleting...");
    prodel.setMessage("Deleting " + fileName);
    prodel.setCancelable(false);
    prodel.setCanceledOnTouchOutside(false);
    prodel.show();

    CoroutineManager.runOnIO(
        () -> {
          FileUtil.deleteFile(filePath);
        },
        new CoroutineManager.ErrorCallback() {
          @Override
          public void onSuccess() {
            prodel.dismiss();
            removeFileFromLists(filePath);

            Snackbar.make(bind.getRoot(), fileName + " deleted permanently", 3000).show();

            if (fileModels.isEmpty()) {
              bind.emptyview.show();
            }
          }

          @Override
          public void onError(Exception e) {
            prodel.dismiss();
            Toast.makeText(FileManagerActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show();
          }
        });
  }

  private void emptyTrash() {
    loadAnim(new Intent(this, TrashActivity.class));
  }

  public void BackPressed() {
    getOnBackPressedDispatcher()
        .addCallback(
            this,
            new OnBackPressedCallback(true) {

              @Override
              public void handleOnBackPressed() {
                if (externalspace.hasRealRemovableSdCarde()) {
                  if (Folder.equals(FileUtil.getExternalStorageDir())
                      || Folder.equals(externalspace.getExtSdPath())) {
                    finishAffinity();
                  } else {
                    Folder = Folder.substring(0, Folder.lastIndexOf("/"));
                    reLoadFile();
                  }
                } else {
                  if (Folder.equals(FileUtil.getExternalStorageDir())) {
                    finishAffinity();
                  } else {
                    Folder = Folder.substring(0, Folder.lastIndexOf("/"));
                    reLoadFile();
                  }
                }
                bind.searchbar.setText("");
                fileListItem.clearFilter();
              }
            });
  }

  @Override
  public void onResume() {
    super.onResume();
    RefreshTabs();
    TypeChange();
  }

  @Override
  protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    if (selectionTracker != null) {
      selectionTracker.onSaveInstanceState(outState);
    }
  }

  @Override
  protected void onRestoreInstanceState(Bundle savedInstanceState) {
    super.onRestoreInstanceState(savedInstanceState);
    if (selectionTracker != null) {
      selectionTracker.onRestoreInstanceState(savedInstanceState);
    }
  }

  @Override
  protected void onDestroy() {
    super.onDestroy();
    unbindFileWatcherService();
    stopService(new Intent(this, FileWatcherService.class));
    if (executor != null) {
      executor.shutdown();
    }
    this.unregisterReceiver(networkChangeReceiver);
  }

  public void reLoadFile(boolean isSortFile) {
    bind.recyclerview2.setVisibility(View.GONE);
    bind.filedirBar.setVisibility(View.VISIBLE);

    executor.execute(
        () -> {
          try {
            save_path.edit().putString("path", Folder).apply();
            list.clear();
            fileModels.clear();
            folderList.clear();
            fileList.clear();
            FileUtil.listDir(Folder, list);
            Collections.sort(list, String.CASE_INSENSITIVE_ORDER);
            GetTab = Folder;

            if (isSortFile) {
              Collections.sort(
                  list,
                  (f1, f2) -> {
                    if (f1 == f2) return 0;
                    if (FileUtil.isDirectory(f1) && FileUtil.isFile(f2)) return -1;
                    if (FileUtil.isFile(f1) && FileUtil.isDirectory(f2)) return 1;
                    return f1.compareToIgnoreCase(f2);
                  });
            }

            for (String item : list) {
              if (FileUtil.isDirectory(item)) {
                folderList.add(item);
              } else {
                fileList.add(item);
              }
            }

            List<FileManagerModel> folderItems = new ArrayList<>();
            for (String item : folderList) {
              FileManagerModel _item = new FileManagerModel(item, FileState.NORMAL);
              folderItems.add(_item);
            }

            List<FileManagerModel> fileItems = new ArrayList<>();
            for (String item : fileList) {
              FileManagerModel _item = new FileManagerModel(item, FileState.NORMAL);
              fileItems.add(_item);
            }
            fileModels.clear();
            fileModels.addAll(folderItems);
            fileModels.addAll(fileItems);

          } catch (Exception e) {
            runOnUiThread(
                () -> DataUtil.showMessage(getApplicationContext(), "Error: " + e.toString()));
          }
          runOnUiThread(
              () -> {
                bind.recyclerview2.setVisibility(View.VISIBLE);
                bind.filedirBar.setVisibility(View.GONE);
                fileListItem.clearFilter();

                fileListItem.submitList(new ArrayList<>(fileModels));
                if (pendingHighlightPath != null) {
                  for (int i = 0; i < fileModels.size(); i++) {
                    if (fileModels.get(i).getFilePath().equals(pendingHighlightPath)) {
                      fileModels.get(i).setFilestate(FileState.SELECTBELITEM);
                      fileListItem.notifyItemChanged(i);
                      bind.recyclerview2.smoothScrollToPosition(i);
                      break;
                    }
                  }
                  pendingHighlightPath = null;
                }
                if (Folder != null && !Folder.isEmpty()) {
                  updateBreadcrumb(Folder);
                }
                if (fileModels.isEmpty()) {
                  bind.emptyview.show();
                } else {
                  bind.emptyview.hide();
                }
              });
        });
  }

  public void reLoadFile() {
    reLoadFile(true);
  }

  public void updateList() {
    if (fileListItem != null && bind != null && bind.recyclerview2 != null) {
      runOnUiThread(
          () -> {
            fileListItem.submitList(new ArrayList<>(fileModels));
            String currentText = bind.searchbar.getText().toString();
            if (currentText != null && !currentText.isEmpty()) {
              fileListItem.filter(currentText);
            }
          });
    }
  }

  void FolderMaker() {
    var dialog =
        new GhostWebMaterialDialog(FileManagerActivity.this)
            .setView(R.layout.makefolder)
            .setTitle("Folder")
            .setMessage("make folder")
            .setCancelable(true)
            .setPositiveButton("make", null)
            .setNegativeButton(android.R.string.cancel, null)
            .create();
    dialog.setOnShowListener(
        (var) -> {
          TextInputLayout top = dialog.findViewById(R.id.top);
          EditText editor = dialog.findViewById(R.id.editor);
          Button positive = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
          if (editor.getText().toString().isEmpty()) {
            positive.setEnabled(false);
          } else {
            positive.setEnabled(true);
          }
          top.setCounterEnabled(true);
          editor.setHint("Name Folder");
          top.setCounterMaxLength(200);
          top.setEndIconTintMode(PorterDuff.Mode.MULTIPLY);
          top.setEndIconDrawable(R.drawable.close);
          top.setEndIconOnClickListener(
              v -> {
                editor.setText("");
              });
          positive.setOnClickListener(
              (__) -> {
                DataUtil.hideKeyboard(getApplicationContext());
                if (editor.getText().toString().isEmpty()) {
                  top.setError("return type Error \n");
                } else {
                  CreateFolder = editor.getText().toString();
                  try {
                    NinjaMacroFileUtil.createDirectory(
                        Folder.concat("/".concat(CreateFolder.concat("/"))),
                        new NinjaMacroFileUtil.OnFileOperationListener() {

                          @Override
                          public void onSuccess(String content) {
                            Toast.makeText(getApplicationContext(), content, 2).show();
                            if (bind.recyclerview2 != null) {
                              reLoadFile();
                            }
                          }

                          @Override
                          public void onError(String e) {
                            Toast.makeText(getApplicationContext(), e, 2).show();
                          }
                        });
                  } catch (Exception e) {
                  }
                }
                dialog.dismiss();
              });
          editor.addTextChangedListener(
              new android.text.TextWatcher() {

                @Override
                public void onTextChanged(
                    CharSequence _param1, int _param2, int _param3, int _param4) {
                  final String _charSeq = _param1.toString();
                  if (editor.getText().toString().isEmpty()) {
                    positive.setEnabled(false);
                  } else {
                    positive.setEnabled(true);
                  }
                }

                @Override
                public void beforeTextChanged(
                    CharSequence _param1, int _param2, int _param3, int _param4) {}

                @Override
                public void afterTextChanged(Editable _param1) {}
              });
        });
    dialog.show();
  }

  private int findFilePositionByPath(String filePath) {
    for (int i = 0; i < fileModels.size(); i++) {
      if (fileModels.get(i).getFilePath().equals(filePath)) {
        return i;
      }
    }
    return -1;
  }

  private void removeFileFromLists(String filePath) {
    for (int i = 0; i < fileModels.size(); i++) {
      if (fileModels.get(i).getFilePath().equals(filePath)) {
        fileModels.remove(i);
        break;
      }
    }
    fileListItem.removeItemByPath(filePath);

    runOnUiThread(
        () -> {
          if (fileModels.isEmpty()) {
            if (!bind.emptyview.isShowing()) {
              bind.emptyview.show();
            }
          } else {
            if (bind.emptyview.isShowing()) {
              bind.emptyview.hide();
            }
          }
        });
  }

  private void updateFileInLists(String oldPath, String newPath) {
    for (int i = 0; i < fileModels.size(); i++) {
      FileManagerModel item = fileModels.get(i);
      if (item.getFilePath().equals(oldPath)) {
        item.setFilePath(newPath);
        fileModels.set(i, item);
        fileListItem.updateItem(i, item);
        break;
      }
    }
  }

  void setDistreeView(int pos) {
    var model = fileListItem.getItem(pos);
    if (model == null) return;

    String path = model.getFilePath();
    List<String> items = spiltIntoBreadcrumbItems(path);
    if (bind.treerv.getLayoutManager() == null) {
      bind.treerv.setLayoutManager(
          new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
    }

    ToolbarListFileAdapter adapter =
        new ToolbarListFileAdapter(
            items,
            this,
            new ToolbarListFileAdapter.CallBack() {
              @Override
              public void GoToDir(View view, int pos, String dirs) {
                String externalRoot = FileUtil.getExternalStorageDir();
                if (dirs == null || dirs.equals(externalRoot) || dirs.equals(externalRoot + "/")) {
                  return;
                }
                if (FileUtil.isDirectory(dirs)) {
                  setFolder(dirs);
                  reLoadFile();
                  updateBreadcrumb(dirs);
                } else {
                  GhostToast.showWarning(FileManagerActivity.this, "This is not a Directory");
                }
              }

              @Override
              public void GoToTreeFile(View view, int pos, String dir) {
                String externalRoot = FileUtil.getExternalStorageDir();
                if (dir == null || dir.equals(externalRoot) || dir.equals(externalRoot + "/")) {
                  setFolder(externalRoot);
                  reLoadFile();
                  return;
                }
                if (FileUtil.isDirectory(dir)) {
                  setFolder(dir);
                  reLoadFile();
                  updateBreadcrumb(dir);
                } else {
                  staticstring = dir;
                  int filePos = findFilePositionByPath(dir);
                  if (filePos != -1) {
                    setOnDataOnClick(filePos);
                  }
                }
              }
            });

    bind.treerv.setAdapter(adapter);
    bind.treerv.setVisibility(View.VISIBLE);

    if (items.size() > 0) {
      bind.treerv.smoothScrollToPosition(items.size() - 1);
    }
  }

  private void updateBreadcrumb(String path) {
    String externalRoot = FileUtil.getExternalStorageDir();
    String deviceName = getDeviceName();

    if (path == null || path.isEmpty()) {
      bind.treerv.setVisibility(View.GONE);
      return;
    }

    List<String> displayItems = new ArrayList<>();
    breadcrumbRealPaths.clear();

    if (path.equals(externalRoot) || path.equals(externalRoot + "/")) {
      displayItems.add(deviceName);
      breadcrumbRealPaths.add(externalRoot);
    } else if (path.startsWith(externalRoot)) {
      displayItems.add(deviceName);
      breadcrumbRealPaths.add(externalRoot);

      String relativePath = path.substring(externalRoot.length());
      if (relativePath.startsWith("/")) {
        relativePath = relativePath.substring(1);
      }

      String[] parts = relativePath.split("/");
      StringBuilder currentPath = new StringBuilder(externalRoot);

      for (String part : parts) {
        if (!part.isEmpty() && !part.equals("0") && !part.equals("emulated")) {
          currentPath.append("/").append(part);
          displayItems.add(part);
          breadcrumbRealPaths.add(currentPath.toString());
        }
      }
    } else {
      List<String> fullPaths = spiltIntoBreadcrumbItems(path);
      for (int i = 0; i < fullPaths.size(); i++) {
        String full = fullPaths.get(i);
        if (i == 0 && full.equals("storage")) {
          displayItems.add(deviceName);
          breadcrumbRealPaths.add(externalRoot);
        } else {
          displayItems.add(full);
          breadcrumbRealPaths.add(full);
        }
      }
    }

    if (bind.treerv.getLayoutManager() == null) {
      bind.treerv.setLayoutManager(
          new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
    }

    ToolbarListFileAdapter adapter =
        new ToolbarListFileAdapter(
            displayItems,
            this,
            new ToolbarListFileAdapter.CallBack() {
              @Override
              public void GoToDir(View view, int pos, String dirs) {
                String realPath = breadcrumbRealPaths.get(pos);
                String extRoot = FileUtil.getExternalStorageDir();
                if (realPath == null
                    || realPath.equals(extRoot)
                    || realPath.equals(extRoot + "/")) {
                  return;
                }
                if (FileUtil.isDirectory(realPath)) {
                  setFolder(realPath);
                  reLoadFile();
                  updateBreadcrumb(realPath);
                } else {
                  GhostToast.showWarning(FileManagerActivity.this, "This is not a Directory");
                }
              }

              @Override
              public void GoToTreeFile(View view, int pos, String dir) {
                String realPath = breadcrumbRealPaths.get(pos);
                String extRoot = FileUtil.getExternalStorageDir();
                if (realPath == null
                    || realPath.equals(extRoot)
                    || realPath.equals(extRoot + "/")) {
                  return;
                }
                if (FileUtil.isDirectory(realPath)) {
                  setFolder(realPath);
                  reLoadFile();
                  updateBreadcrumb(realPath);
                } else {
                  staticstring = realPath;
                  int filePos = findFilePositionByPath(realPath);
                  if (filePos != -1) {
                    setOnDataOnClick(filePos);
                  }
                }
              }
            });

    bind.treerv.setAdapter(adapter);
    bind.treerv.setVisibility(View.VISIBLE);

    if (displayItems.size() > 0) {
      bind.treerv.smoothScrollToPosition(displayItems.size() - 1);
    }
  }

  private String getDeviceName() {
    String manufacturer = Build.MANUFACTURER;
    String model = Build.MODEL;

    if (manufacturer != null && !manufacturer.isEmpty()) {
      String formattedManufacturer =
          manufacturer.substring(0, 1).toUpperCase() + manufacturer.substring(1);
      return formattedManufacturer + " " + model;
    }

    return model;
  }

  List<String> spiltIntoBreadcrumbItems(String filePath) {
    String externalRoot = FileUtil.getExternalStorageDir();
    String displayPath = filePath;

    if (filePath.startsWith(externalRoot)) {
      displayPath = filePath.substring(externalRoot.length());
      if (displayPath.startsWith("/")) {
        displayPath = displayPath.substring(1);
      }
      displayPath = displayPath.replaceFirst("^emulated/0/?", "");
      if (displayPath.isEmpty()) {
        return new ArrayList<>();
      }
    }

    String[] items = displayPath.split("/");
    List<String> fullPaths = new ArrayList<>();
    StringBuilder currentPath = new StringBuilder();

    String basePath = filePath.startsWith(externalRoot) ? externalRoot : "";

    for (String item : items) {
      if (!item.trim().isEmpty()) {
        if (!basePath.isEmpty()) {
          fullPaths.add(basePath + "/" + item);
        } else {
          if (currentPath.length() > 0) {
            currentPath.append("/");
          }
          currentPath.append(item);
          fullPaths.add(currentPath.toString());
        }
      }
    }

    return fullPaths;
  }

  private boolean isRootOrInaccessiblePath(String path) {
    String externalRoot = FileUtil.getExternalStorageDir();
    if (path == null) return true;

    File parent = new File(externalRoot).getParentFile();
    if (parent == null) return true;

    String parentPath = parent.getAbsolutePath();
    return path.equals(parentPath)
        || path.equals(parentPath + "/")
        || path.equals("/storage")
        || path.equals("/storage/")
        || path.equals("/emulated")
        || path.equals("/emulated/")
        || path.equals("/0")
        || path.equals("/0/")
        || path.equals("/")
        || !path.startsWith(externalRoot)
        || !FileUtil.isExistFile(path)
        || !FileUtil.isDirectory(path);
  }

  @Override
  public void onChildFile(int pos) {
    FileManagerModel item = fileListItem.getItem(pos);
    if (item == null) return;
    String path = item.getFilePath();
    if (isRootOrInaccessiblePath(path)) {
      GhostToast.showWarning(this, "Cannot access this directory");
      return;
    }
    setDistreeView(pos);
  }

  public void addHistoryFragmentBottomSheet() {
    new FileHistoryBottomSheet().show(getSupportFragmentManager(), "history");
  }

  @Override
  public void onClick(View view, int pos) {
    FileManagerModel item = fileListItem.getItem(pos);
    if (item == null) return;
    currentPosition = pos;
    String path = item.getFilePath();
    staticstring = path;
    if (path != null && !path.isEmpty()) {
      historyViewModel.addHistory(path);
    }
    if (isRootOrInaccessiblePath(path) && FileUtil.isDirectory(path)) {
      GhostToast.showWarning(this, "Cannot access this directory");
      return;
    }

    fileListItem.clearFilter();
    bind.searchbar.setText("");

    if (FileUtil.isDirectory(path)) {
      Folder = path;
      save_path.edit().putString("path", path).apply(); // ✅ ذخیره فقط مسیرهای معتبر
      setDistreeView(pos);
      reLoadFile();
      return;
    }

    int realPos = findFilePositionByPath(path);
    if (realPos != -1) {
      setOnDataOnClick(realPos);
    }
  }

  @Override
  public void onLongClick(View view, int pos) {
    Log.d("MultiSelection", "onLongClick called at position: " + pos);
  }

  public void removedFiles(int originalPos) {
    if (originalPos < 0 || originalPos >= fileModels.size()) return;

    String filePath = fileModels.get(originalPos).getFilePath();
    String fileName = new File(filePath).getName();
    new MaterialAlertDialogBuilder(FileManagerActivity.this)
        .setTitle("Move to Trash")
        .setMessage("Are you sure you want to trash " + fileName + " ?")
        .setNegativeButton(
            "Delete Forever",
            (d, c) -> {
              deleteFilePermanently(filePath, fileName);
              // ارسال رویداد حذف
              EventBus.getDefault()
                  .post(new FileChangeEvent(FileChangeEvent.DELETE, filePath, null));
            })
        .setPositiveButton(
            "Move to Trash",
            (c, f) -> {
              moveToTrashWithUndo(filePath, fileName);
            })
        .show();
  }

  public void setRenameFile(int _pos) {
    int position = _pos;
    if (position < 0 || position >= fileModels.size()) {
      Log.e("FileManager", "Invalid position in setRenameFile: " + position);
      return;
    }

    String currentPath = fileModels.get(position).getFilePath();
    String currentName = new File(currentPath).getName();
    RenameDialogFragmentImpl.impl(
        currentName,
        this,
        newName -> {
          File oldFile = new File(currentPath);
          File parentDir = oldFile.getParentFile();
          if (parentDir != null) {
            File newFile = new File(parentDir, newName);
            if (oldFile.renameTo(newFile)) {
              updateFileInLists(currentPath, newFile.getAbsolutePath());
              if (fileListItem != null) {
                fileListItem.highlightRename(newFile.getAbsolutePath());
              }
              // ارسال رویداد تغییر نام
              EventBus.getDefault()
                  .post(
                      new FileChangeEvent(
                          FileChangeEvent.RENAME, currentPath, newFile.getAbsolutePath()));
              Toast.makeText(
                      getApplicationContext(), "Name changed successfully", Toast.LENGTH_SHORT)
                  .show();
            } else {
              Toast.makeText(getApplicationContext(), "Error to Rename", Toast.LENGTH_SHORT).show();
            }
          }
        });
  }

  private void FileMaker() {
    var folders = new FileMaker(this);
    folders.setFolderName(Folder);
    folders.setCallBack(
        new FileCallBack() {
          @Override
          public void onDoneMakeFile(String filePath) {
            DataUtil.showMessage(FileManagerActivity.this, "File created successfully!");
            JgitHelperImpl.run(Folder, FileManagerActivity.this);

            runOnUiThread(
                () -> {
                  addNewFileToList(filePath);
                  int newPosition = findFilePositionByPath(filePath);
                  if (newPosition != -1) {
                    bind.recyclerview2.smoothScrollToPosition(newPosition);
                  }

                  //   if (false) showOpenInEditorDialog(filePath);
                });
          }

          @Override
          public void onError(String error) {
            DataUtil.showMessage(FileManagerActivity.this, "Error: " + error);
          }
        });
  }

  private void showOpenInEditorDialog(String filePath) {
    String fileName = new File(filePath).getName();
    new MaterialAlertDialogBuilder(this)
        .setTitle(R.string.file_created_title)
        .setMessage(getString(R.string.file_created_message, fileName))
        .setPositiveButton(
            R.string.open_button,
            (dialog, which) -> {
              int pos = findFilePositionByPath(filePath);
              if (pos != -1) {
                staticstring = filePath;
                setOnDataOnClick(pos);
              }
            })
        .setNegativeButton(R.string.later_button, null)
        .show();
  }

  void RefreshTabs() {
    if (shp.contains("path")) {
      if (!shp.getString("path", "").equals("")) {
        newlistmap =
            new Gson()
                .fromJson(
                    shp.getString("path", ""),
                    new TypeToken<ArrayList<HashMap<String, Object>>>() {}.getType());
      }
    }
  }

  public void SendDataFromCodeEditor(
      int position,
      String key,
      List<FileManagerModel> listmodel,
      List<HashMap<String, Object>> listmap) {
    FileManagerModel model = listmodel.get(position);
    Intent intent = new Intent(this, CodeEditorActivity.class);
    intent.putExtra("open_file_direct", model.getFilePath());
    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    loadAnim(intent);
  }

  public void InstallTakesZip(int pos, String path) {
    InstallTakes(pos, path, "UnZip", "UnZip File?");
  }

  public void InstallTakesProject(int pos, String path) {
    InstallTakes(pos, path, "Install", "Install Project?");
  }

  void InstallTakes(int _pos, String _path, String tit, String msg) {
    var di = new DialogUtil(FileManagerActivity.this);
    di.setTitle(tit);
    di.setMessage(msg);
    di.setNeutralButton(
        "view",
        (p, d) -> {
          ZipFileShow.showAsDialog(
              FileManagerActivity.this, fileModels.get(_pos).getFilePath(), _path + "/");
        });
    di.setPositiveButton(
        "unzip",
        (p1, d2) -> {
          UnZipDataFromDir(_path, Folder);
        });
    di.build();
  }

  void setFontView(List<FileManagerModel> list, int _pos) {
    String paths = list.get(_pos).getFilePath();
    if (paths.endsWith(".ttf") || paths.endsWith(".otf")) {
      finalintentpostfont.setClass(getApplicationContext(), FontViewActivity.class);
      finalintentpostfont.putExtra("font", paths);
      loadAnim(finalintentpostfont);
    }
  }

  void setThemeInstallByPath(int pos) {
    String path = fileModels.get(pos).getFilePath();
    if (path.endsWith(".aa") || path.endsWith(".AA")) {
      if (FileUtil.isFile("/storage/emulated/0/GhostWebIDE/theme/GhostThemeapp.ghost")) {
        var di = new MaterialAlertDialogBuilder(FileManagerActivity.this);
        di.setTitle(R.string.themewarning);
        di.setMessage(R.string.themewaringmassge);
        di.setNeutralButton(
            android.R.string.ok,
            (p, d) -> {
              try {
                new net.lingala.zip4j.ZipFile(path)
                    .extractAll("/storage/emulated/0/GhostWebIDE/theme/");
              } catch (net.lingala.zip4j.exception.ZipException e) {
                showMessage(e.toString());
              }
              reLoadFile();
              DataUtil.showMessage(getApplicationContext(), "done!");
            });
        di.setPositiveButton(android.R.string.cancel, null);
        di.show();
      } else {
        try {
          new net.lingala.zip4j.ZipFile(path).extractAll("/storage/emulated/0/GhostWebIDE/theme/");
        } catch (net.lingala.zip4j.exception.ZipException e) {
          showMessage(e.toString());
        }
        reLoadFile();
        DataUtil.showMessage(getApplicationContext(), "done");
      }
    }
  }

  public void showMessage(String a) {
    Toast.makeText(getApplicationContext(), a, 2).show();
  }

  private void setJarDecompiler() {
    String inputJar = staticstring;
    String outputDir = GetTab;

    if (inputJar == null || inputJar.isEmpty() || outputDir == null || outputDir.isEmpty()) {
      DataUtil.showMessage(this, "مسیر ورودی یا خروجی نامعتبر");
      return;
    }

    var loadingDialog =
        new MaterialAlertDialogBuilder(this)
            .setTitle("Decompiling...")
            .setMessage("Please wait\n" + new File(inputJar).getName())
            .setCancelable(false)
            .create();
    loadingDialog.show();

    CompletableFuture.supplyAsync(
            () -> {
              try {
                List<String> args = new ArrayList<>();
                args.add(inputJar);
                args.add("--extraclasspath");
                args.add("/storage/emulated/0/GhostWebIDE/android/android.jar");
                args.add("--outputdir");
                args.add(outputDir);
                org.benf.cfr.reader.Main.main(args.toArray(new String[0]));
                return true;
              } catch (Exception e) {
                Log.e("CFR", "Decompile error", e);
                return false;
              }
            },
            executor)
        .thenAcceptAsync(
            success -> {
              loadingDialog.dismiss();
              if (success) {
                reLoadFile();
                DataUtil.showMessage(FileManagerActivity.this, "Decompile completed");
              } else {
                DataUtil.showMessage(FileManagerActivity.this, "Decompile failed");
              }
            },
            uiExecutor());
  }

  void loadsvg(int newpos) {
    var sh = new ListSheet();
    sh.setSheetDialog(this);
    sh.addItem("Show in Editor", 0);
    sh.addItem("Cast to Vector", 0);
    sh.addItem("Cast To png", 0);
    sh.setOnItemClickLabe(
        (pos333) -> {
          switch (pos333) {
            case 0:
              {
                SendDataFromCodeEditor(newpos, "path", fileModels, newlistmap);
                sh.getDismiss(true);
                break;
              }
            case 1:
              {
                VectorImageShow(staticstring, GetTab.concat("/"));
                sh.getDismiss(true);
                break;
              }
            case 2:
              {
                projectMaker.setSvgToPngConvert(
                    fileModels.get((int) newpos).getFilePath(),
                    fileModels.get((int) newpos).getFilePath().replace(".svg", ".png"));
                sh.getDismiss(true);
                break;
              }
          }
        });
  }

  void loadVector(int newpos) {
    var sh = new ListSheet();
    sh.setSheetDialog(this);
    sh.addItem("Show in Editor", 0);
    sh.addItem("Cast to Xml", 0);
    sh.setOnItemClickLabe(
        (pos333) -> {
          switch (pos333) {
            case 0:
              {
                SendDataFromCodeEditor(newpos, "path", fileModels, newlistmap);
                sh.getDismiss(true);
                break;
              }
            case 1:
              {
                new XmlToSvg(
                    this,
                    fileModels.get((int) newpos).getFilePath(),
                    () -> {
                      reLoadFile();
                    },
                    Folder);
                sh.getDismiss(true);
                break;
              }
          }
        });
  }

  public void addChild(Child child) {
    listchild.add(child);
  }

  public void setOnDataOnClick(int _pos) {
    newpos = _pos;

    if (staticstring.endsWith(".snippet")) {
      new SnippetManagerImpl(new File(staticstring), this);
      return;
    }

    for (var id : listchild) {
      if (staticstring.endsWith(id.getTypeExz())) {
        SendDataFromCodeEditor(newpos, "path", fileModels, newlistmap);
        return;
      }
    }

    Map<String, Runnable> specialHandlers = new HashMap<>();
    if (staticstring.endsWith(".pgb")) {
      Log.d("FileManager", "Processing PGB file: " + staticstring);
      try {
        new PluginExtractor(
            new PluginextractorFace() {
              @Override
              public void onPluginExtractorDone() {
                runOnUiThread(
                    () -> {
                      Toast.makeText(
                              FileManagerActivity.this,
                              "پلاگین با موفقیت نصب شد",
                              Toast.LENGTH_SHORT)
                          .show();
                      reLoadFile();
                    });
              }

              @Override
              public void onPluginExtractorError() {
                runOnUiThread(
                    () -> {
                      Toast.makeText(
                              FileManagerActivity.this, "خطا در نصب پلاگین", Toast.LENGTH_SHORT)
                          .show();
                    });
              }
            },
            staticstring,
            FileManagerActivity.this);
      } catch (Exception e) {
        Log.e("FileManager", "Error creating PluginExtractor: " + e.getMessage());
        e.printStackTrace();
        Toast.makeText(this, "خطا: " + e.getMessage(), Toast.LENGTH_SHORT).show();
      }
      return;
    }
    specialHandlers.put(".ghost", () -> loadThemeGhost());
    specialHandlers.put(".dex", () -> loadjadx());
    specialHandlers.put(
        ".gtheme",
        () -> {
          GTheme.install(
              FileManagerActivity.this,
              staticstring,
              () -> {
                reLoadFile();
              });
        });

    specialHandlers.put(
        ".jar",
        () -> {
          var di = new DialogUtil(FileManagerActivity.this);
          di.setTitle("Please select one of the following options");
          di.setMessage(
              "Note that to change the JAR to DeX, the appropriate option may take a few minutes to change or decompile, or even this will not be done.");
          di.setCancelable(false);
          di.setNeutralButton("Dicompile", (p, d) -> setJarDecompiler());
          di.setNegativeButton(
              "jar to dex",
              (p3, d3) -> {
                R8Tools tools = new R8Tools();
                tools.onlyCompile(
                    staticstring.trim(),
                    GetTab.trim(),
                    26,
                    FileManagerActivity.this,
                    () -> reLoadFile());
              });
          di.build();
        });

    specialHandlers.put(
        ".mp3",
        () -> {
          var musicsheet = new MusicSheet(this, staticstring);
          musicsheet.show();
          musicsheet.playMusic();
        });

    specialHandlers.put(".apk", () -> apkShowDataRoom());

    specialHandlers.put(
        ".pdf",
        () -> {
          getabout.setClass(getApplicationContext(), PdfViewNewActivity.class);
          getabout.putExtra("pdf", staticstring);
          getabout.putExtra("t", Uri.parse(staticstring).getLastPathSegment());
          loadAnim(getabout);
        });

    specialHandlers.put(".svg", () -> loadsvg(newpos));
    specialHandlers.put(".xml", () -> loadVector(newpos));

    Map<String, Runnable> archiveHandlers = new LinkedHashMap<>();
    archiveHandlers.put(".tar.gz", () -> setTarExs(staticstring, Folder));
    archiveHandlers.put(".tar.xz", () -> setTarExz(staticstring, Folder));
    archiveHandlers.put(".7z", () -> setSevenUnzipByPath(staticstring, Folder));
    archiveHandlers.put(".zip", () -> InstallTakesZip(newpos, staticstring));
    archiveHandlers.put(".project", () -> InstallTakesProject(newpos, staticstring));

    Set<String> codeEditorExtensions =
        new HashSet<>(
            Arrays.asList(
                ".txt",
                ".log",
                ".java",
                ".kt",
                ".kotlin",
                ".scala",
                ".cpp",
                ".cc",
                ".cxx",
                ".c++",
                ".h",
                ".hpp",
                ".hxx",
                ".hh",
                ".inl",
                ".tcc",
                ".ipp",
                ".c",
                ".cs",
                ".go",
                ".rs",
                ".zig",
                ".frag",
                ".py",
                ".py3",
                ".pyw",
                ".pyi",
                ".js",
                ".mjs",
                ".cjs",
                ".jsx",
                ".ts",
                ".tsx",
                ".php",
                ".rb",
                ".rbw",
                ".lua",
                ".swift",
                ".dart",
                ".r",
                ".jl",
                ".html",
                ".htm",
                ".xhtml",
                ".shtml",
                ".shtm",
                ".css",
                ".scss",
                ".sass",
                ".less",
                ".json",
                ".xml",
                ".yaml",
                ".yml",
                ".toml",
                ".ini",
                ".cfg",
                ".conf",
                ".properties",
                ".gradle",
                ".gradle.kts",
                ".groovy",
                ".g4",
                ".jj",
                ".smali",
                ".class",
                ".dex",
                ".ninja",
                ".mk",
                ".cmake",
                ".md",
                ".markdown",
                ".rst",
                ".adoc",
                ".sh",
                ".bash",
                ".zsh",
                ".fish",
                ".ps1",
                ".bat",
                ".cmd",
                ".ghost",
                ".svg"));

    for (var entry : specialHandlers.entrySet()) {
      if (staticstring.endsWith(entry.getKey())) {
        entry.getValue().run();
        return;
      }
    }

    for (var entry : archiveHandlers.entrySet()) {
      if (staticstring.endsWith(entry.getKey())) {
        entry.getValue().run();
        return;
      }
    }

    if (BinderRecyclerview1.TaskVideo(staticstring)) {
      govirwFilm.setClass(getApplicationContext(), VideoViewsActivity.class);
      govirwFilm.putExtra("getPath", staticstring);
      govirwFilm.putExtra("getTitle", Uri.parse(staticstring).getLastPathSegment());
      loadAnim(govirwFilm);
      return;
    }

    if (codeEditorExtensions.stream().anyMatch(staticstring::endsWith)) {
      SendDataFromCodeEditor(newpos, "path", fileModels, newlistmap);
      return;
    }

    var bindjpegWall = new BindJpegWall();
    bindjpegWall.bind(staticstring, this);
    setFontView(fileModels, newpos);
    setThemeInstallByPath(newpos);
  }

  void loadThemeGhost() {
    ThemeChkerErrorBinder.showSheet(
        staticstring,
        this,
        () -> {
          var sheet = new ListSheet();
          sheet.setSheetDialog(FileManagerActivity.this);
          sheet.addItem("OpenThemeEditor");
          sheet.addItem("OpenCodeEditor");
          sheet.addItem("applyTheme");
          sheet.setOnItemClickLabe(
              pos -> {
                switch (pos) {
                  case 0:
                    {
                      var it = new Intent();
                      it.setClass(getApplicationContext(), ThemePreviewActivity.class);
                      it.putExtra("keyitem", staticstring);
                      loadAnim(it);
                      sheet.getDismiss(true);
                      break;
                    }
                  case 1:
                    {
                      SendDataFromCodeEditor(newpos, "path", fileModels, newlistmap);
                      sheet.getDismiss(true);
                      break;
                    }
                  case 2:
                    {
                      SharedPreferences themePrefs =
                          getSharedPreferences("thememanagersoft", MODE_PRIVATE);
                      themePrefs.edit().putString("themes", staticstring).apply();
                      Toast.makeText(getApplicationContext(), themePrefs.getString("themes", ""), 2)
                          .show();
                      sheet.getDismiss(true);
                      break;
                    }
                }
              });
        });
  }

  void MakeZipFileFromThread(int pos) {
    MakeZipFileFromThread(pos, "Add project?", "Do you want to build a project?", ".project");
  }

  public void MakeZipFileFromThreads(int pos) {
    MakeZipFileFromThread(pos, "Make ZipFile", "Add Zip?", ".zip");
  }

  public void setFolder(String Folder) {
    this.Folder = Folder;
  }

  public void openDirAndHighlightFile(String dirPath, String pendingHighlightPath) {
    this.Folder = dirPath;
    this.pendingHighlightPath = pendingHighlightPath;
    reLoadFile();
  }

  void MakeZipFileFromThread(int _number, String title, String massges, String format) {
    var di = new DialogUtil(this);
    di.setTitle(title);
    di.setMessage(massges);
    di.setPositiveButton(
        "ok",
        (p1, d2) -> {
          var copydir = new ProgressDialog(this, ProgressDialog.THEME_DEVICE_DEFAULT_DARK);
          copydir.setCanceledOnTouchOutside(false);
          copydir.setTitle("Loading...");
          copydir.setCancelable(false);
          copydir.show();
          Thread thread =
              new Thread(
                  () -> {
                    if (FileUtil.isDirectory(fileModels.get(_number).getFilePath())) {
                      try {
                        String originalFilePath = fileModels.get(_number).getFilePath();
                        String outputFilePath =
                            Folder.concat("/")
                                .concat(
                                    Uri.parse(originalFilePath)
                                        .getLastPathSegment()
                                        .concat(format));
                        new net.lingala.zip4j.ZipFile(outputFilePath)
                            .addFolder(new File(originalFilePath));

                      } catch (Exception e) {
                        runOnUiThread(() -> showMessage(e.toString()));
                      }
                    } else {
                      try {
                        String originalFilePath = fileModels.get(_number).getFilePath();
                        String outputFilePath =
                            Folder.concat("/")
                                .concat(
                                    Uri.parse(originalFilePath)
                                        .getLastPathSegment()
                                        .replaceAll("\\.\\w+$", "")
                                        .concat(format));
                        new net.lingala.zip4j.ZipFile(outputFilePath)
                            .addFile(new java.io.File(originalFilePath));
                      } catch (Exception e) {
                        runOnUiThread(() -> showMessage(e.toString()));
                      }
                    }
                    runOnUiThread(
                        () -> {
                          reLoadFile(false);
                          copydir.dismiss();
                        });
                  });
          thread.start();
        });
    di.setNeutralButton("no", null);
    di.build();
  }

  public void VectorImageShow(final String _input, final String _output) {
    VectorHelper.iconPath = _input;
    VectorHelper.projectResourceDirectory = _output;
    VectorHelper.v(
        FileManagerActivity.this,
        () -> {
          reLoadFile();
        });
  }

  public void UnZipDataFromDir(String _input, String _output) {
    var task =
        new HsiZip(
            this,
            new HsiZip.OnCallBack() {

              @Override
              public void onResult() {
                reLoadFile(false);
              }

              @Override
              public void onError() {}
            });
    task.execute(_input, _output);
  }

  public void apkShowDataRoom() {
    String pathToFile = staticstring;
    var packageManager = getPackageManager();
    var packageInfo = packageManager.getPackageArchiveInfo(pathToFile, 0);
    var applicationInfo = packageInfo.applicationInfo;
    var icon = applicationInfo.loadIcon(packageManager);
    var appName = applicationInfo.loadLabel(packageManager).toString();
    var apkdata = new ApkUtilData(this);
    var builder = new MaterialAlertDialogBuilder(this);
    builder.setTitle(appName);
    builder.setIcon(icon);
    builder.setMessage(apkdata.getFormattedAppInfo(staticstring));
    builder.setPositiveButton(
        "ApkSigner",
        (dd, fff) -> {
          AS.runs(
              staticstring,
              new AS.CallBack() {

                @Override
                public void end() {
                  reLoadFile();
                  Toast.makeText(getApplicationContext(), "Done", Toast.LENGTH_LONG).show();
                }
              },
              FileManagerActivity.this);
        });
    builder.setNeutralButton(
        "install",
        (p, d) -> {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
              && !getPackageManager().canRequestPackageInstalls()) {
            var cbuilder = new MaterialAlertDialogBuilder(this);
            cbuilder.setTitle("Application request to install app");
            cbuilder.setMessage("To install the application requires permission.");
            cbuilder.setPositiveButton(
                "Request",
                (cc, fdd) -> {
                  Intent mintent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                  mintent.setData(Uri.parse("package:" + getPackageName()));
                  loadAnim(mintent);
                });
            cbuilder.setNegativeButton("No", null);
            cbuilder.show();
          } else {
            String apkPath = staticstring;
            ApkInstaller apkInstaller =
                new ApkInstaller(FileManagerActivity.this, new File(apkPath));
            apkInstaller.execute();
          }
        });
    builder.setNegativeButton(
        "decompiler",
        (d, c) -> {
          loadjadx();
        });
    builder.show();
  }

  void loadjadx() {
    new JadxDecompiler(
        this,
        staticstring,
        Folder + "/",
        (it) -> {
          reLoadFile();
        });
  }

  public void setTarExs(final String _in, final String _ou) {
    var extra =
        new TarGzExtractor(
            this,
            () -> {
              reLoadFile(false);
            });

    extra.extract(new File(_in), new File(_ou));
  }

  public void setTarExz(final String _in, final String _ou) {
    var zippos =
        new ZxExtractor(
            this,
            () -> {
              reLoadFile(false);
            });
    zippos.extract(new File(_in), new File(_ou));
  }

  public void setSevenUnzipByPath(String inputFile, String outFilePath) {

    try {
      AlertDialog dialog =
          new MaterialAlertDialogBuilder(this)
              .setTitle("Loading...")
              .setPositiveButton("Done", null)
              .setCancelable(false)
              .create();
      dialog.show();
      new Thread(
              new Runnable() {

                @Override
                public void run() {
                  Z7Extractor.extractFile(
                      inputFile,
                      outFilePath,
                      new com.hzy.lib7z.IExtractCallback() {

                        @Override
                        public void onProgress(final String name, final long size) {
                          runOnUiThread(
                              () -> {
                                dialog.setMessage(name);
                              });
                        }

                        @Override
                        public void onError(int errorCode, final String error) {
                          runOnUiThread(
                              () -> {
                                dialog.setMessage("CodeError " + errorCode + "Error " + error);
                              });
                        }

                        @Override
                        public void onSucceed() {
                          runOnUiThread(
                              () -> {
                                if (dialog != null) dialog.dismiss();
                              });
                        }

                        @Override
                        public void onStart() {
                          runOnUiThread(
                              () -> {
                                dialog.setMessage("Starting...");
                              });
                        }

                        @Override
                        public void onGetFileNum(int size) {}
                      });
                }
              })
          .start();
    } catch (Exception E) {
      Toast.makeText(getApplicationContext(), E.getMessage(), 2).show();
    }
  }

  void setFTPDownloader() {
    androidx.appcompat.app.AlertDialog dialog =
        new GhostWebMaterialDialog(FileManagerActivity.this)
            .setView(R.layout.layout_ftp_filedir_download)
            .setTitle("Ftp Downloader")
            .setCancelable(false)
            .setPositiveButton("download", null)
            .setNegativeButton(android.R.string.cancel, null)
            .create();
    dialog.setOnShowListener(
        (var) -> {
          Button positive = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
          EditText ftpserver = dialog.findViewById(R.id.ftpserver);
          EditText ftpport = dialog.findViewById(R.id.ftpport);
          EditText ftpusername = dialog.findViewById(R.id.ftpusername);
          EditText ftppass = dialog.findViewById(R.id.ftppass);
          EditText ftpLocalRemote = dialog.findViewById(R.id.ftpLocalRemote);
          ProgressBar bar = dialog.findViewById(R.id.bar);
          LinearLayout mlinear1 = dialog.findViewById(R.id.mlinear1);
          bar.setVisibility(View.GONE);
          positive.setOnClickListener(
              (__) -> {
                mlinear1.setVisibility(View.GONE);
                if (ftpserver.getText().toString().isEmpty()
                    || ftpusername.getText().toString().isEmpty()
                    || ftpusername.getText().toString().isEmpty()
                    || ftppass.getText().toString().isEmpty()
                    || ftpLocalRemote.getText().toString().isEmpty()) {
                  Toast.makeText(getApplicationContext(), "فیلد خالی است", 2).show();
                }
                int ab = Integer.parseInt(ftpLocalRemote.getText().toString());
                if (ab == 0) return;
                mlinear1.setVisibility(View.GONE);
                FtpDownloader downloader =
                    new FtpDownloader(
                        ftpserver.getText().toString(),
                        ab,
                        ftpusername.getText().toString(),
                        ftppass.getText().toString(),
                        ftpLocalRemote.getText().toString(),
                        Folder,
                        new FtpDownloader.ProgressListener() {

                          @Override
                          public void onProgressUpdate(int percent) {
                            bar.setProgress(percent);
                          }

                          @Override
                          public void onError(String message) {
                            Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT)
                                .show();
                          }

                          @Override
                          public void onDownloadFinished() {
                            Toast.makeText(
                                    getApplicationContext(),
                                    R.string.filecreator,
                                    Toast.LENGTH_SHORT)
                                .show();
                            dialog.dismiss();
                            reLoadFile();
                          }
                        });
                downloader.start();
              });
        });
    dialog.show();
  }

  private void setSanDisk() {
    runOnUiThread(
        new Runnable() {

          @Override
          public void run() {
            if (staticStorage) {
              staticStorage = false;
              Folder = FileUtil.getExternalStorageDir();
              DataUtil.showMessage(getApplicationContext(), FileUtil.getExternalStorageDir());
              reLoadFile();

              bind.Drawer.closeDrawer(GravityCompat.START);
            } else {
              staticStorage = true;
              if (externalspace.hasRealRemovableSdCarde()) {
                Folder = externalspace.getExtSdPath();
                DataUtil.showMessage(getApplicationContext(), externalspace.getExtSdPath());
              } else {
                DataUtil.showMessage(getApplicationContext(), getString(R.string.sdcarderror));
              }
              reLoadFile();
              bind.Drawer.closeDrawer(GravityCompat.START);
            }
          }
        });
  }

  public void DrowerHandler() {
    bind.navs.bringToFront();
    bind.navs.setClick(
        (item) -> {
          bind.navs.setCheckedItem(item.getItemId());
          switch (item.getItemId()) {
            case 1:
              {
                setSanDisk();
                break;
              }
            case 2:
              {
                getJavaLayoutManager.setClass(
                    getApplicationContext(), JavaManagerLayoutActivity.class);
                getJavaLayoutManager.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                loadAnim(getJavaLayoutManager);
                break;
              }
            case 3:
              {
                void10.setClass(getApplicationContext(), TerminalActivity.class);
                loadAnim(void10);
                break;
              }
            case 4:
              {
                intentgetSettings.setClass(getApplicationContext(), SettingAppActivity.class);
                loadAnim(intentgetSettings);
                break;
              }
            case 5:
              {
                intentgetLogCat.setClass(getApplicationContext(), LogCatViewActivity.class);
                loadAnim(intentgetLogCat);
                break;
              }
            case 6:
              {
                var icon = new IconShop(FileManagerActivity.this);
                break;
              }
            case 7:
              {
                appUpdate();
                break;
              }
            case 8:
              {
                intentgetLogCat.setClass(getApplicationContext(), PluginManagerActivity.class);
                loadAnim(intentgetLogCat);
                break;
              }
            case 9:
              {
                setBackupTheme();
                break;
              }
            case 10:
              {
                intentgetLogCat.setClass(getApplicationContext(), FileBookmarkActivity.class);
                loadAnim(intentgetLogCat);

                break;
              }
            case 11:
              {
                var b = new Intent();
                b.setClass(getApplicationContext(), ApkViewActivity.class);
                loadAnim(b);
                break;
              }
            case 12:
              {
                getabout.setClass(getApplicationContext(), AboutActivity.class);
                loadAnim(getabout);
                break;
              }
            case 13:
              {
                finishAffinity();
                break;
              }
            case 14:
              {
                loadAnim(new Intent(getApplicationContext(), StoreAcitvity.class));

                break;
              }
            case 15:
              emptyTrash();
              break;
          }
          return false;
        });
  }

  void setBackupTheme() {
    if (FileUtil.isFile("/storage/emulated/0/GhostWebIDE/theme/theme.AA")) {
    } else {
      try {
        var zip4 =
            new net.lingala.zip4j.ZipFile(
                new File(
                    "/storage/emulated/0/GhostWebIDE/" + DataUtil.getRandom(1, 200) + "theme.AA"));
        List<File> filesToAdd = new ArrayList<>();
        var iconPath = getFilesDir().getAbsoluteFile() + "/icon.png";
        filesToAdd.add(new File(iconPath));
        filesToAdd.add(new File("/sdcard/GhostWebIDE/theme/GhostThemeapp.ghost"));
        zip4.addFiles(filesToAdd);
        DataUtil.showMessage(getApplicationContext(), "done");
      } catch (net.lingala.zip4j.exception.ZipException e) {
      }
    }
  }

  void appUpdate() {
    var updateversion =
        new UpadteAppView(
            this,
            bind.downloder,
            bind.fabAdd,
            () -> {
              reLoadFile();
            });
    updateversion.init();
  }

  private ListSheet sh1;

  public ListSheet getDialogItemSheet() {
    return sh1;
  }

  void DialogItemSheet() {
    sh1 = new ListSheet();

    sh1.setSheetDialog(this);
    sh1.addItem(getString(R.string.make_folder), R.drawable.create_new_folder_24px);
    sh1.addItem(getString(R.string.make_file), R.drawable.ic_file_24px);
    sh1.addItem(getString(R.string.make_project), R.drawable.extension_24px);
    sh1.addItem(getString(R.string.ftpdownloader), R.drawable.ic_ftp_24px);
    sh1.addItem(getString(R.string.search_file), R.drawable.document_search_24px);
    sh1.addItem(getString(R.string.folder_tree), R.drawable.folder_tree_24px);
    sh1.addItem(getString(R.string.file_tree), R.drawable.file_tree_24px);
    sh1.addItem(getString(R.string.git_clone), R.drawable.git);
    sh1.addItem(getString(R.string.android_module), R.drawable.sdk_24px);
    sh1.addItem(getString(R.string.git_tools), R.drawable.git);
    sh1.addItem(getString(R.string.gson_to_class), R.drawable.file_json_24px);
    sh1.addItem(getString(R.string.pastjavacode), R.drawable.ic_material_java);
    sh1.addItem(getString(R.string.globalsearch), R.drawable.document_search_24px);
    sh1.setOnItemClickLabe(
        (pos333) -> {
          switch (pos333) {
            case 0:
              {
                FolderMaker();
                sh1.getDismiss(true);
                break;
              }
            case 1:
              {
                FileMaker();
                sh1.getDismiss(true);
                break;
              }
            case 2:
              {
                new FactoryModelProject(
                    FileManagerActivity.this,
                    Folder,
                    () -> {
                      reLoadFile();
                    });
                sh1.getDismiss(true);
                break;
              }
            case 3:
              {
                setFTPDownloader();
                sh1.getDismiss(true);
                break;
              }
            case 4:
              {
                var find =
                    new TextFind(
                        new TextFindListener() {

                          @Override
                          public void onComplete() {
                            reLoadFile();
                          }

                          @Override
                          public void onError(String errorMessage) {}
                        },
                        this,
                        Folder);
                sh1.getDismiss(true);
                break;
              }
            case 5:
              {
                var di1 = new GhostWebMaterialDialog(FileManagerActivity.this);
                ViewGroup viewGroup = findViewById(android.R.id.content);
                View dialogview =
                    getLayoutInflater().inflate(R.layout.makefolder, viewGroup, false);
                EditText editor = dialogview.findViewById(R.id.editor);
                di1.setTitle("Folder Tree");
                di1.setMessage("Type Name Folder + name Ninja.ninja.app.txt");
                di1.setNeutralButton(
                    "make",
                    (p, d) -> {
                      FileTree.FolderTree(
                          Folder + "/" + editor.getText().toString(),
                          new FileTree.Event() {

                            @Override
                            public void StartEvent() {}

                            @Override
                            public void FinishEvent() {
                              reLoadFile();
                            }

                            @Override
                            public void ErrorEvent(Throwable t) {}

                            @Override
                            public void WorkTotalEvent(int a) {}
                          });
                    });
                di1.setNegativeButton("dismiss", (p3, d3) -> {});
                di1.setView(dialogview);
                di1.show();
                sh1.getDismiss(true);
                break;
              }
            case 6:
              {
                var di = new GhostWebMaterialDialog(FileManagerActivity.this);
                ViewGroup viewGroup = findViewById(android.R.id.content);
                View dialogview1 =
                    getLayoutInflater().inflate(R.layout.makefolder, viewGroup, false);
                EditText editor = dialogview1.findViewById(R.id.editor);
                di.setTitle("File Tree");
                di.setMessage("Name file");
                di.setNeutralButton(
                    "make",
                    (p, d) -> {
                      FileTree.FilesTree(
                          Folder + "/" + editor.getText().toString(),
                          new FileTree.Event() {

                            @Override
                            public void StartEvent() {}

                            @Override
                            public void FinishEvent() {
                              reLoadFile();
                            }

                            @Override
                            public void ErrorEvent(Throwable t) {}

                            @Override
                            public void WorkTotalEvent(int a) {}
                          });
                    });
                di.setNegativeButton("dismiss", (p3, d3) -> {});
                di.setView(dialogview1);
                di.show();
                sh1.getDismiss(true);
                break;
              }
            case 7:
              {
                setDialogGitDownload();
                sh1.getDismiss(true);
                break;
              }
            case 8:
              {
                new CreatorModule(
                    FileManagerActivity.this,
                    Folder,
                    () -> {
                      reLoadFile();
                    });
                sh1.getDismiss(true);
                break;
              }
            case 9:
              {
                GitListSheet task = new GitListSheet(new File(Folder), FileManagerActivity.this);
                sh1.getDismiss(true);
                break;
              }
            case 10:
              {
                var jsonToJava =
                    new GsonToClass(
                        FileManagerActivity.this,
                        Folder,
                        () -> {
                          reLoadFile();
                        });
                jsonToJava.run();
                sh1.getDismiss(true);
                break;
              }
            case 11:
              {
                var nodeChild =
                    new ClassNodePaserImpl(
                        Folder,
                        FileManagerActivity.this,
                        () -> {
                          reLoadFile();
                        },
                        null);
                sh1.getDismiss(true);
                nodeChild.setMode(ClassNodePaserImpl.ModeUser.DIALOG);
                break;
              }
            case 12:
              {
                GlobalSearchBottomSheet bottomSheet = new GlobalSearchBottomSheet();
                bottomSheet.setPathInput(Folder);
                bottomSheet.setIcon(IconRes.get(Folder));
                bottomSheet.setOnItemClickListener(
                    filePath -> {
                      File file = new File(filePath);
                      if (file.isDirectory()) {
                        Folder = filePath;
                        reLoadFile();
                      } else {
                        staticstring = filePath;
                        fileListItem.highlightFile(filePath);
                        for (int i = 0; i < fileModels.size(); i++) {
                          if (fileModels.get(i).getFilePath().equals(filePath)) {
                            bind.recyclerview2.smoothScrollToPosition(i);
                            setOnDataOnClick(i);
                            return;
                          }
                        }
                        String parent = file.getParent();
                        if (parent != null && !parent.equals(Folder)) {
                          Folder = parent;
                          reLoadFile();
                          new Handler()
                              .postDelayed(
                                  () -> {
                                    for (int i = 0; i < fileModels.size(); i++) {
                                      if (fileModels.get(i).getFilePath().equals(filePath)) {
                                        fileListItem.highlightFile(filePath);
                                        bind.recyclerview2.smoothScrollToPosition(i);
                                        setOnDataOnClick(i);
                                        break;
                                      }
                                    }
                                  },
                                  500);
                        }
                      }
                    });
                bottomSheet.show(getSupportFragmentManager(), "global_search");
                sh1.getDismiss(true);
                break;
              }
          }
        });
  }

  public void setDialogGitDownload() {
    GitClone mygit = new GitClone();
    mygit.clone(Folder, this);
    mygit.setCall(
        () -> {
          reLoadFile();
        });
  }

  public void bookmark(int position) {
    listBookmark =
        new Gson()
            .fromJson(
                book.getString(FileBookmarkActivity.keybookmark, "[]"),
                new TypeToken<ArrayList<HashMap<String, Object>>>() {}.getType());
    mapz32 = new HashMap<>();
    mapz32.put("list", fileModels.get(position).getFilePath());
    listBookmark.add(mapz32);
    book.edit()
        .putString(FileBookmarkActivity.keybookmark, new Gson().toJson(listBookmark))
        .apply();
    showMessage("Added!");
  }

  @Override
  public boolean onKeyDown(int keyCode, KeyEvent event) {
    if (event.isCtrlPressed()) {
      switch (keyCode) {
        case KeyEvent.KEYCODE_S:
          loadAnim(new Intent(getApplicationContext(), SettingAppActivity.class));
          return true;
        case KeyEvent.KEYCODE_F:
          FolderMaker();
          return true;
        case KeyEvent.KEYCODE_F1:
          FileMaker();
          return true;
        case KeyEvent.KEYCODE_G:
          setDialogGitDownload();
          return true;
        case KeyEvent.KEYCODE_D:
          if (!bind.Drawer.isOpen()) {
            bind.Drawer.open();
          }
          return true;
        case KeyEvent.KEYCODE_J:
          var jsonToJava =
              new GsonToClass(
                  FileManagerActivity.this,
                  Folder,
                  () -> {
                    reLoadFile();
                  });
          jsonToJava.run();
          return true;
        case KeyEvent.KEYCODE_T:
          loadAnim(new Intent(getApplicationContext(), TerminalActivity.class));
          return true;
        case KeyEvent.KEYCODE_A:
          loadAnim(new Intent(getApplicationContext(), ApkViewActivity.class));
          return true;
        case KeyEvent.KEYCODE_ESCAPE:
          BackPressed();
          return true;
      }
    }
    return super.onKeyDown(keyCode, event);
  }

  @Override
  protected void onStart() {
    super.onStart();
    EventBus.getDefault().register(this);
  }

  @Override
  protected void onStop() {
    EventBus.getDefault().unregister(this);
    super.onStop();
  }

  @Subscribe(threadMode = ThreadMode.MAIN)
  public void onOpenFileWithSearch(OpenFileWithSearchEvent event) {
    Intent intent = new Intent(this, CodeEditorActivity.class);
    intent.putExtra("open_file_direct", event.filePath);
    intent.putExtra("search_query", event.query);
    intent.putExtra("search_regex", event.regexMode);
    intent.putExtra("search_case", event.caseSensitive);
    intent.putExtra("search_line", event.lineNumber);
    loadAnim(intent);
  }

  private void addNewFileToList(String filePath) {
    FileManagerModel newItem = new FileManagerModel(filePath, FileState.ADD);
    fileModels.add(newItem);
    Collections.sort(
        fileModels,
        (o1, o2) -> {
          String path1 = o1.getFilePath();
          String path2 = o2.getFilePath();
          boolean isDir1 = FileUtil.isDirectory(path1);
          boolean isDir2 = FileUtil.isDirectory(path2);

          if (isDir1 && !isDir2) return -1;
          if (!isDir1 && isDir2) return 1;
          return path1.compareToIgnoreCase(path2);
        });

    fileListItem.addNewFile(newItem);
    runOnUiThread(
        () -> {
          if (fileModels.isEmpty()) {
            if (!bind.emptyview.isShowing()) {
              bind.emptyview.show();
            }
          } else {
            if (bind.emptyview.isShowing()) {
              bind.emptyview.hide();
            }
          }
        });
  }
}
