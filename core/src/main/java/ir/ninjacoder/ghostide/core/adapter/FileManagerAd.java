package ir.ninjacoder.ghostide.core.adapter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.view.LayoutInflater;
import ir.ninjacoder.ghostide.core.activities.FileManagerActivity;
import ir.ninjacoder.ghostide.core.model.dataobject.ShortcutInfoImpl;
import ir.ninjacoder.ghostide.core.pl.PluginLoaderImpl;
import ir.ninjacoder.ghostide.core.editor.PluginCompressorPgb;
import ir.ninjacoder.ghostide.core.editor.PluginextractorFace;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.selection.ItemDetailsLookup;
import androidx.recyclerview.selection.ItemKeyProvider;
import androidx.recyclerview.selection.SelectionTracker;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ClipboardUtils;
import com.google.android.material.color.MaterialColors;
import com.skydoves.powermenu.MenuAnimation;
import com.skydoves.powermenu.PowerMenu;
import com.skydoves.powermenu.PowerMenuItem;

import ir.ninjacoder.prograsssheet.effect.ParticleSmasher;
import ir.ninjacoder.prograsssheet.effect.SmashAnimator;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.BackgroundColorSpan;
import android.util.Log;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import ir.ninjacoder.ghostide.core.R;
import ir.ninjacoder.ghostide.core.enums.FileConentChange;
import ir.ninjacoder.ghostide.core.marco.ColorView;
import ir.ninjacoder.ghostide.core.marco.FileShareManager;
import ir.ninjacoder.ghostide.core.marco.binder.bindchilder.GhostToast;
import ir.ninjacoder.ghostide.core.marco.binder.bindchilder.RecyclerviewViewHolderBinder;
import ir.ninjacoder.ghostide.core.marco.binder.BlurMaterialCardView;
import ir.ninjacoder.ghostide.core.model.filemanager.FileManagerModel;
import ir.ninjacoder.ghostide.core.model.filemanager.FileState;
import ir.ninjacoder.ghostide.core.mult.MultiSelectionAction;
import ir.ninjacoder.ghostide.core.utils.FileUtil;
import ir.ninjacoder.ghostide.core.utils.ObjectUtils;
import ir.ninjacoder.ghostide.core.widget.component.fastscrollcompat.PopupTextProvider;
import ir.ninjacoder.prograsssheet.GTheme;
import ir.ninjacoder.prograsssheet.listchild.Child;
import ir.ninjacoder.prograsssheet.perfence.ListItemView;

public class FileManagerAd extends RecyclerView.Adapter<FileManagerAd.VH>
    implements PopupTextProvider, Filterable {

  private static final int TYPE_HEADER_FOLDER = 0;
  private static final int TYPE_HEADER_FILE = 1;
  private static final int TYPE_ITEM_ROW = 2;
  private static final int TYPE_ITEM_GRID = 3;

  private Context context;
  private onClick click;
  private ViewType viewType = ViewType.ROW;
  private List<Child> listChild = new ArrayList<>();
  private List<FileManagerModel> allFiles = new ArrayList<>();
  private List<FileManagerModel> filteredFiles = new ArrayList<>();
  private List<Object> displayItems = new ArrayList<>();
  private String currentFilter = "";
  private Map<String, FileConentChange> fileContentStates = new HashMap<>();
  private OnFileOperationStateChangeListener stateChangeListener;
  private boolean isAnimating = false;
  private int animationStartOffset = 0;
  private final Handler stopAnimationHandler = new Handler(Looper.getMainLooper());
  private final Runnable stopAnimationRunnable = this::stopAnimation;
  private RecyclerView recyclerView;
  private ParticleSmasher particleSmasher;
  private final RecyclerView.OnScrollListener clearAnimationListener =
      new RecyclerView.OnScrollListener() {
        @Override
        public void onScrollStateChanged(@NonNull RecyclerView rv, int newState) {
          if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
            clearAnimation();
          }
        }
      };
  private SelectionTracker<Long> selectionTracker;
  private OnMultiSelectionListener multiSelectionListener;

  public static class HeaderItem {
    private String title;

    public HeaderItem(String title) {
      this.title = title;
    }

    public String getTitle() {
      return title;
    }
  }

  public interface OnMultiSelectionListener {
    void onSelectionChanged(int count);

    void onPerformAction(MultiSelectionAction action, List<String> selectedPaths);
  }

  public interface OnFileOperationStateChangeListener {
    void onStateChanged(FileConentChange newState);
  }

  public void setOnFileOperationStateChangeListener(OnFileOperationStateChangeListener listener) {
    this.stateChangeListener = listener;
  }

  public void setOnMultiSelectionListener(OnMultiSelectionListener listener) {
    this.multiSelectionListener = listener;
  }

  public void setSelectionTracker(SelectionTracker<Long> selectionTracker) {
    this.selectionTracker = selectionTracker;
  }

  public SelectionTracker<Long> getSelectionTracker() {
    return selectionTracker;
  }

  public boolean isSelectionActive() {
    return selectionTracker != null && selectionTracker.hasSelection();
  }

  public int getSelectedCount() {
    return selectionTracker != null ? selectionTracker.getSelection().size() : 0;
  }

  public List<String> getSelectedPaths() {
    List<String> paths = new ArrayList<>();
    if (selectionTracker != null && selectionTracker.hasSelection()) {
      for (Long key : selectionTracker.getSelection()) {
        int pos = getPositionForKey(key);
        if (pos >= 0 && pos < displayItems.size()) {
          Object item = displayItems.get(pos);
          if (item instanceof FileManagerModel) {
            paths.add(((FileManagerModel) item).getFilePath());
          }
        }
      }
    }
    return paths;
  }

  public void clearSelection() {
    if (selectionTracker != null) {
      selectionTracker.clearSelection();
    }
  }

  public enum SearchMode {
    NORMAL,
    REGEX,
    REGEX_CASE_INSENSITIVE,
    REGEX_MULTILINE,
    REGEX_DOTALL,
    REGEX_UNICODE_CASE
  }

  private SearchMode currentSearchMode = SearchMode.NORMAL;

  public FileManagerAd(Context context, onClick click, List<Child> listChild) {
    this.context = context;
    this.click = click;
    this.listChild = listChild;
    this.filteredFiles = new ArrayList<>();
    this.particleSmasher = new ParticleSmasher((Activity) context);
    setHasStableIds(true);
  }

  @Override
  public long getItemId(int position) {
    if (position >= 0 && position < displayItems.size()) {
      Object item = displayItems.get(position);
      if (item instanceof FileManagerModel) {
        return ((FileManagerModel) item).getFilePath().hashCode();
      } else if (item instanceof HeaderItem) {
        return -((HeaderItem) item).getTitle().hashCode();
      }
    }
    return RecyclerView.NO_ID;
  }

  @Override
  public int getItemViewType(int position) {
    if (position < 0 || position >= displayItems.size()) {
      return viewType == ViewType.ROW ? TYPE_ITEM_ROW : TYPE_ITEM_GRID;
    }

    if (viewType == ViewType.GRID) {
      return TYPE_ITEM_GRID;
    }

    Object item = displayItems.get(position);
    if (item instanceof HeaderItem) {
      String title = ((HeaderItem) item).getTitle();
      return title.equals("Folder") ? TYPE_HEADER_FOLDER : TYPE_HEADER_FILE;
    }

    return TYPE_ITEM_ROW;
  }

  @NonNull
  @Override
  public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view;
    boolean isHeader = false;

    if (viewType == TYPE_HEADER_FOLDER || viewType == TYPE_HEADER_FILE) {
      view =
          LayoutInflater.from(parent.getContext())
              .inflate(R.layout.header_item_layout, parent, false);
      isHeader = true;
    } else if (viewType == TYPE_ITEM_ROW) {
      view =
          LayoutInflater.from(parent.getContext()).inflate(R.layout.folder_remster, parent, false);
    } else {
      view =
          LayoutInflater.from(parent.getContext())
              .inflate(R.layout.folder_layout_grid, parent, false);
    }
    return new VH(view, isHeader);
  }

  @Override
  public void onBindViewHolder(@NonNull VH holder, int position) {
    bind(holder, position);
    if (!holder.isHeader) {
      bindViewHolderAnimation(holder);
    }
  }

  @Override
  public void onBindViewHolder(@NonNull VH holder, int position, @NonNull List<Object> payloads) {
    if (payloads.isEmpty()) {
      onBindViewHolder(holder, position);
    } else {
      if (!holder.isHeader) {
        boolean isSelected =
            selectionTracker != null && selectionTracker.isSelected(getItemId(position));
        holder.roots.setItemSelect(isSelected);
        bindViewHolderAnimation(holder);
      }
    }
  }

  @Override
  public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
    super.onAttachedToRecyclerView(recyclerView);
    this.recyclerView = recyclerView;
    recyclerView.addOnScrollListener(clearAnimationListener);
    resetAnimation();
  }

  @Override
  public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
    super.onDetachedFromRecyclerView(recyclerView);
    recyclerView.removeOnScrollListener(clearAnimationListener);
    this.recyclerView = null;
    stopAnimation();
  }

  private void bindViewHolderAnimation(VH holder) {
    holder.itemView.clearAnimation();
    if (isAnimating) {
      Animation animation =
          AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.list_item);
      animation.setStartOffset(animationStartOffset);
      animationStartOffset += 20;
      holder.itemView.startAnimation(animation);
      postStopAnimation();
    }
  }

  private void stopAnimation() {
    stopAnimationHandler.removeCallbacks(stopAnimationRunnable);
    isAnimating = false;
    animationStartOffset = 0;
  }

  private void postStopAnimation() {
    stopAnimationHandler.removeCallbacks(stopAnimationRunnable);
    stopAnimationHandler.postDelayed(stopAnimationRunnable, 500);
  }

  private void clearAnimation() {
    stopAnimation();
    if (recyclerView != null) {
      for (int i = 0; i < recyclerView.getChildCount(); i++) {
        recyclerView.getChildAt(i).clearAnimation();
      }
    }
  }

  private void resetAnimation() {
    clearAnimation();
    isAnimating = true;
  }

  private void bind(VH holder, int position) {
    if (position < 0 || position >= displayItems.size()) {
      return;
    }

    if (holder.isHeader) {
      Object item = displayItems.get(position);
      if (item instanceof HeaderItem) {
        holder.headerTitle.setText(((HeaderItem) item).getTitle());

        holder.headerTitle.setTextColor(
            MaterialColors.getColor(holder.headerTitle.getContext(), ObjectUtils.colorPrimary, 0));
      }
      return;
    }

    Object displayItem = displayItems.get(position);
    if (!(displayItem instanceof FileManagerModel)) return;

    FileManagerModel item = (FileManagerModel) displayItem;
    boolean isSelected =
        selectionTracker != null && selectionTracker.isSelected(getItemId(position));
    holder.roots.setItemSelect(isSelected);

    setSettingTextView(holder.folderName);

    File file = new File(item.getFilePath());
    boolean isSearch = !TextUtils.isEmpty(currentFilter);
    holder.folderName.setText(file.getName());

    int allFilesPosition = getOriginalPosition(position);

    if (allFilesPosition >= 0 && allFilesPosition < allFiles.size()) {
      try {
        RecyclerviewViewHolderBinder.bindHolder(
            allFiles,
            holder.folderName,
            holder.tvTools,
            holder.icon,
            viewType,
            allFilesPosition,
            listChild);
      } catch (Exception e) {
        Log.e("FileManagerAd", "Error in binder: " + e.getMessage());
      }
    }

    if (item.getFilestate() != null) {
      switch (item.getFilestate()) {
        case RENAME:
          holder.folderName.setTextColor(FileState.RENAME.getColor());
          break;
        case ADD:
          holder.folderName.setTextColor(FileState.ADD.getColor());
          break;
        case SELECTBELITEM:
          holder.folderName.setTextColor(FileState.SELECTBELITEM.getColor());
          break;
        case ARCHIVES:
          holder.folderName.setTextColor(FileState.ARCHIVES.getColor());
          break;
        case SEARCH:
          if (isSearch) {
            setHighlightSearchText(
                holder.folderName, file.getName(), currentFilter, currentSearchMode);
          } else {
            holder.folderName.setTextColor(FileState.SEARCH.getColor());
          }
          break;
        case DELETED:
          holder.roots.startDisintegration(position);
          break;
        case NORMAL:
        default:
          if (isSearch) {
            setHighlightSearchText(
                holder.folderName, file.getName(), currentFilter, currentSearchMode);
          } else {
            holder.folderName.setTextColor(
                MaterialColors.getColor(holder.folderName, ObjectUtils.colorOnSurface));
          }
          break;
      }
    } else {
      if (isSearch) {
        ObjectUtils.setHighlightSearchText(holder.folderName, file.getName(), currentFilter);
      } else {
        holder.folderName.setTextColor(
            MaterialColors.getColor(holder.folderName, ObjectUtils.colorOnSurface));
      }
    }

    if (viewType == ViewType.ROW) {
      holder.cardblur.setCardBackgroundColor(null);
      holder.cardblur.setRadius(0);
      holder.cardblur.setStrokeWidth(0);
      holder.cardblur.setCardElevation(0);
      holder.cardblur.setBackground(null);
      holder.cardblur.setBackgroundTintList(null);
      holder.cardblur.cancelBlur();
      holder.cardblur.setContentPadding(0, 0, 0, 0);
      holder.roots.setBackground(holder.roots.get(filteredFiles, getModelPosition(position)));
      holder.cardblur.setClickable(false);
      holder.cardblur.setFocusable(false);
    } else if (viewType == ViewType.GRID) {
      holder.cardblur.setClickable(true);
      holder.cardblur.setFocusable(true);
      String filePath = item.getFilePath();
      if (shouldApplyBlur(filePath)) {
        holder.cardblur.setBlurFromImageView(holder.icon, filePath);
      } else {
        holder.cardblur.setCardBackgroundColor(null);
        holder.cardblur.cancelBlur();
      }
    }
  }

  private int getModelPosition(int displayPosition) {
    if (displayPosition < 0 || displayPosition >= displayItems.size()) return -1;
    Object item = displayItems.get(displayPosition);
    if (item instanceof FileManagerModel) {
      return filteredFiles.indexOf(item);
    }
    return -1;
  }

  private int getPositionForKey(Long key) {
    if (key == null || key == RecyclerView.NO_ID) return RecyclerView.NO_POSITION;
    int position = key.intValue();
    return (position >= 0 && position < displayItems.size()) ? position : RecyclerView.NO_POSITION;
  }

  public void highlightFile(String path, FileState state) {
    clearHighlights();
    for (int i = 0; i < allFiles.size(); i++) {
      if (allFiles.get(i).getFilePath().equals(path)) {
        allFiles.get(i).setFilestate(state);
        break;
      }
    }
    for (int i = 0; i < filteredFiles.size(); i++) {
      if (filteredFiles.get(i).getFilePath().equals(path)) {
        filteredFiles.get(i).setFilestate(state);
        notifyDisplayItemChanged(path);
        break;
      }
    }
  }

  public void highlightFile(String path) {
    highlightFile(path, FileState.SELECTBELITEM);
  }

  public Context getContext() {
    return context;
  }

  public void clearHighlights() {
    for (FileManagerModel item : allFiles) {
      if (item.getFilestate() == FileState.SELECTBELITEM
          || item.getFilestate() == FileState.DELETED
          || item.getFilestate() == FileState.ADD
          || item.getFilestate() == FileState.RENAME) {
        item.setFilestate(FileState.NORMAL);
      }
    }
    for (FileManagerModel item : filteredFiles) {
      if (item.getFilestate() == FileState.SELECTBELITEM
          || item.getFilestate() == FileState.DELETED
          || item.getFilestate() == FileState.ADD
          || item.getFilestate() == FileState.RENAME) {
        item.setFilestate(FileState.NORMAL);
      }
    }
    fileContentStates.clear();
    notifyDataSetChanged();
  }

  public void highlightRename(String path) {
    clearHighlightRename();
    for (int i = 0; i < allFiles.size(); i++) {
      if (allFiles.get(i).getFilePath().equals(path)) {
        allFiles.get(i).setFilestate(FileState.RENAME);
        break;
      }
    }
    for (int i = 0; i < filteredFiles.size(); i++) {
      if (filteredFiles.get(i).getFilePath().equals(path)) {
        filteredFiles.get(i).setFilestate(FileState.RENAME);
        notifyDisplayItemChanged(path);
        break;
      }
    }
  }

  public void clearHighlightRename() {
    for (FileManagerModel item : allFiles) {
      item.setFilestate(FileState.NORMAL);
    }
    for (FileManagerModel item : filteredFiles) {
      item.setFilestate(FileState.NORMAL);
    }
    notifyDataSetChanged();
  }

  public void markNewFile(String path) {
    for (int i = 0; i < allFiles.size(); i++) {
      if (allFiles.get(i).getFilePath().equals(path)) {
        allFiles.get(i).setFilestate(FileState.ADD);
        break;
      }
    }
    for (int i = 0; i < filteredFiles.size(); i++) {
      if (filteredFiles.get(i).getFilePath().equals(path)) {
        filteredFiles.get(i).setFilestate(FileState.ADD);
        notifyDisplayItemChanged(path);
        break;
      }
    }
  }

  private void notifyDisplayItemChanged(String path) {
    for (int i = 0; i < displayItems.size(); i++) {
      Object item = displayItems.get(i);
      if (item instanceof FileManagerModel
          && ((FileManagerModel) item).getFilePath().equals(path)) {
        notifyItemChanged(i);
        break;
      }
    }
  }

  private void setSettingTextView(TextView tv) {
    if (tv != null) {
      tv.setEllipsize(TextUtils.TruncateAt.MARQUEE);
      tv.setMarqueeRepeatLimit(-1);
      tv.setSelected(true);
      tv.setSingleLine(true);
    }
  }

  @NonNull
  @Override
  public CharSequence getPopupText(int position) {
    if (position < 0 || position >= displayItems.size()) return "";
    Object item = displayItems.get(position);
    if (item instanceof FileManagerModel) {
      String fileName = new File(((FileManagerModel) item).getFilePath()).getName();
      return fileName.length() > 0 ? fileName.substring(0, 1).toUpperCase() : "";
    }
    return "";
  }

  public void setViewType(ViewType viewType) {
    this.viewType = viewType;
    buildDisplayList();
    notifyDataSetChanged();
  }

  public void submitList(List<FileManagerModel> list) {
    currentFilter = "";
    allFiles = (list == null) ? new ArrayList<>() : new ArrayList<>(list);
    filteredFiles = (list == null) ? new ArrayList<>() : new ArrayList<>(list);
    buildDisplayList();
    resetAnimation();
    notifyDataSetChanged();
  }

  private void buildDisplayList() {
    displayItems.clear();

    if (viewType == ViewType.GRID) {

      for (FileManagerModel item : allFiles) {
        displayItems.add(item);
      }
      return;
    }

    List<FileManagerModel> folders = new ArrayList<>();
    List<FileManagerModel> files = new ArrayList<>();

    for (FileManagerModel item : allFiles) {
      if (FileUtil.isDirectory(item.getFilePath())) {
        folders.add(item);
      } else {
        files.add(item);
      }
    }

    if (!folders.isEmpty()) {
      displayItems.add(new HeaderItem("Folder"));
      for (FileManagerModel folder : folders) {
        displayItems.add(folder);
      }
    }

    if (!files.isEmpty()) {
      displayItems.add(new HeaderItem("File"));
      for (FileManagerModel file : files) {
        displayItems.add(file);
      }
    }
  }

  public interface onClick {
    void onClick(View view, int pos);

    void onLongClick(View view, int pos);

    void onChildFile(int pos);
  }

  public class FileItemDetails extends ItemDetailsLookup.ItemDetails<Long> {
    private final int adapterPosition;
    private final Long selectionKey;

    public FileItemDetails(int adapterPosition, Long selectionKey) {
      this.adapterPosition = adapterPosition;
      this.selectionKey = selectionKey;
    }

    @Override
    public Long getSelectionKey() {
      return selectionKey;
    }

    @Override
    public int getPosition() {
      return adapterPosition;
    }
  }

  public FileItemDetailsLookup getFileItemDetailsLookup(RecyclerView recyclerView) {
    return new FileItemDetailsLookup(recyclerView);
  }

  public class FileItemDetailsLookup extends ItemDetailsLookup<Long> {
    private final RecyclerView recyclerView;

    public FileItemDetailsLookup(RecyclerView recyclerView) {
      this.recyclerView = recyclerView;
    }

    @Override
    public ItemDetails<Long> getItemDetails(@NonNull MotionEvent e) {
      View view = recyclerView.findChildViewUnder(e.getX(), e.getY());
      if (view != null) {
        RecyclerView.ViewHolder holder = recyclerView.getChildViewHolder(view);
        if (holder instanceof VH) {
          VH vh = (VH) holder;
          if (!vh.isHeader) {
            int position = holder.getAdapterPosition();
            if (position != RecyclerView.NO_POSITION
                && position >= 0
                && position < displayItems.size()) {
              return new FileItemDetails(position, getItemId(position));
            }
          }
        }
      }
      return null;
    }
  }

  public FileKeyProvider getFileKeyProvider() {
    return new FileKeyProvider();
  }

  public class FileKeyProvider extends ItemKeyProvider<Long> {
    public FileKeyProvider() {
      super(SCOPE_MAPPED);
    }

    @Override
    public Long getKey(int position) {
      return getItemId(position);
    }

    @Override
    public int getPosition(@NonNull Long key) {
      if (key == null || key == RecyclerView.NO_ID) return RecyclerView.NO_POSITION;
      for (int i = 0; i < displayItems.size(); i++) {
        if (getItemId(i) == key) {
          return i;
        }
      }
      return RecyclerView.NO_POSITION;
    }
  }

  public class VH extends RecyclerView.ViewHolder {
    protected TextView folderName, tvTools;
    protected ListItemView roots;
    protected ImageView icon, iconMoreOptions;
    protected BlurMaterialCardView cardblur;
    protected TextView headerTitle;
    public boolean isHeader;

    public VH(View view, boolean isHeader) {
      super(view);
      this.isHeader = isHeader;

      if (isHeader) {
        headerTitle = view.findViewById(R.id.headerTitle);
        return;
      }

      folderName = view.findViewById(R.id.folderName);
      tvTools = view.findViewById(R.id.tvTools);
      roots = view.findViewById(R.id.roots);
      icon = view.findViewById(R.id.icon);
      cardblur = view.findViewById(R.id.cardblur);
      iconMoreOptions = view.findViewById(R.id.iconMoreOptions);

      if (click != null) {
        click.onChildFile(getAdapterPosition());
      }

      iconMoreOptions.setOnClickListener(
          v -> {
            int pos = getRealAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
              showPopupMenu(v, pos);
            }
          });

      roots.setOnLongClickListener(
          v -> {
            int position = getRealAdapterPosition();
            if (position == RecyclerView.NO_POSITION) return false;
            if (selectionTracker != null) {
              selectionTracker.select(FileManagerAd.this.getItemId(position));
            }
            return true;
          });

      roots.setOnClickListener(
          v -> {
            int position = getRealAdapterPosition();
            if (position == RecyclerView.NO_POSITION) return;
            if (selectionTracker != null && selectionTracker.hasSelection()) {
              long itemId = FileManagerAd.this.getItemId(position);
              if (selectionTracker.isSelected(itemId)) selectionTracker.deselect(itemId);
              else selectionTracker.select(itemId);
              FileManagerAd.this.notifyItemChanged(position);
            } else {
              click.onClick(v, position);
            }
          });
    }

    private int getRealAdapterPosition() {
      int pos = getAbsoluteAdapterPosition();
      if (pos == RecyclerView.NO_POSITION || pos < 0 || pos >= displayItems.size())
        return RecyclerView.NO_POSITION;
      if (displayItems.get(pos) instanceof HeaderItem) return RecyclerView.NO_POSITION;
      return pos;
    }

    public ItemDetailsLookup.ItemDetails<Long> getItemDetails() {
      int position = getRealAdapterPosition();
      if (position == RecyclerView.NO_POSITION) {
        return null;
      }
      // اصلاح: استفاده از FileManagerAd.this.getItemId با پاس دادن position
      return new FileItemDetails(position, FileManagerAd.this.getItemId(position));
    }
  }

  private void showPopupMenu(View v, int displayPosition) {
    if (displayPosition == RecyclerView.NO_POSITION || displayPosition >= displayItems.size())
      return;

    Object item = displayItems.get(displayPosition);
    if (!(item instanceof FileManagerModel)) return;

    String filePath = ((FileManagerModel) item).getFilePath();

    var menu =
        new PowerMenu.Builder(v.getContext())
            .setIsMaterial(true)
            .addItem(new PowerMenuItem("Copy name dir or file"))
            .addItem(new PowerMenuItem("Copy"))
            .addItem(new PowerMenuItem("Move"))
            .addItem(new PowerMenuItem("Rename"))
            .addItem(new PowerMenuItem("Removed"))
            .addItem(new PowerMenuItem("Share"))
            .addItem(new PowerMenuItem("Zip"))
            .addItem(new PowerMenuItem("Shortcut"))
            .addItem(new PowerMenuItem("Add to Bookmark"))
            .addItem(new PowerMenuItem("Add to Pgb"))
            .addItem(new PowerMenuItem("JavaRename"))
            .addItem(new PowerMenuItem("Backup theme"))
            .build();

    menu.setShowBackground(false);
    menu.setAnimation(MenuAnimation.FADE);
    menu.setMenuRadius(19f);
    menu.setTextColor(MaterialColors.getColor(v.getContext(), ObjectUtils.colorOnSurface, 0));
    menu.setMenuColor(MaterialColors.getColor(v.getContext(), ObjectUtils.colorSurface, 0));

    menu.setOnMenuItemClickListener(
        (pos, vm) -> {
          switch (pos) {
            case 0 -> {
              ClipboardUtils.copyText(filePath);
              GhostToast.showSuccess(context, "Copying path in -> " + filePath);
              menu.dismiss();
            }
            case 1 -> {
              fileContentStates.put(filePath, FileConentChange.COPYING);
              notifyDisplayItemChanged(filePath);
              if (stateChangeListener != null) {
                stateChangeListener.onStateChanged(FileConentChange.COPYING);
              }
              menu.dismiss();
            }
            case 2 -> {
              fileContentStates.put(filePath, FileConentChange.MOVEING);
              notifyDisplayItemChanged(filePath);
              if (stateChangeListener != null) {
                stateChangeListener.onStateChanged(FileConentChange.MOVEING);
              }
              menu.dismiss();
            }
            case 3 -> {
              int posInFiltered = getFilteredPositionForPath(filePath);
              if (posInFiltered >= 0) {
                ((FileManagerActivity) context).setRenameFile(posInFiltered);
              }
              menu.dismiss();
            }
            case 4 -> {
              int posInFiltered = getFilteredPositionForPath(filePath);
              if (posInFiltered >= 0) {
                ((FileManagerActivity) context).removedFiles(posInFiltered);
              }
              menu.dismiss();
            }
            case 5 -> {
              var fileShareManager = new FileShareManager(context);
              File file = new File(filePath);
              try {
                if (file.isFile()) fileShareManager.shareFile(file);
              } catch (Exception e) {
                e.printStackTrace();
              }
              menu.dismiss();
            }
            case 6 -> {
              int posInFiltered = getFilteredPositionForPath(filePath);
              if (posInFiltered >= 0) {
                ((FileManagerActivity) context).MakeZipFileFromThreads(posInFiltered);
              }
              menu.dismiss();
            }
            case 7 -> {
              ShortcutInfoImpl impl = new ShortcutInfoImpl(context, filePath);
              impl.createFileShortcut(0, filePath, () -> {});
              menu.dismiss();
            }
            case 8 -> {
              int posInFiltered = getFilteredPositionForPath(filePath);
              if (posInFiltered >= 0) {
                ((FileManagerActivity) context).bookmark(posInFiltered);
              }
              menu.dismiss();
            }
            case 9 -> {
              int posInFiltered = getFilteredPositionForPath(filePath);
              if (posInFiltered >= 0) {
                pgbmaker(posInFiltered);
              }
              menu.dismiss();
            }
            case 10 -> {
              ColorView.renameJavaFileImpl(
                  context,
                  filePath,
                  ((FileManagerActivity) context).getFolder(),
                  () -> ((FileManagerActivity) context).reLoadFile());
              menu.dismiss();
            }
            case 11 -> {
              if (FileUtil.isDirectory(filePath)) {
                GTheme.pack(
                    filePath,
                    ((FileManagerActivity) context).getFolder() + "/",
                    context,
                    () -> ((FileManagerActivity) context).reLoadFile());
              }
              menu.dismiss();
            }
            default -> menu.dismiss();
          }
        });

    menu.showAsDropDown(v);
  }

  private int getFilteredPositionForPath(String path) {
    for (int i = 0; i < filteredFiles.size(); i++) {
      if (filteredFiles.get(i).getFilePath().equals(path)) {
        return i;
      }
    }
    return -1;
  }

  void pgbmaker(int pos) {
    String currentPgbPath = filteredFiles.get(pos).getFilePath();
    if (FileUtil.isExistFile(PluginLoaderImpl.DEFAULT_CONFIG_PATH)) {
      var plugin =
          new PluginCompressorPgb(
              new PluginextractorFace() {
                @Override
                public void onPluginExtractorDone() {
                  ((FileManagerActivity) context).reLoadFile();
                }

                @Override
                public void onPluginExtractorError() {}
              },
              context,
              currentPgbPath);
    } else {
      GhostToast.showError(context, "File -> config.json not found");
    }
  }

  @Override
  public int getItemCount() {
    return displayItems.size();
  }

  public FileManagerModel getItem(int position) {
    if (position >= 0 && position < displayItems.size()) {
      Object item = displayItems.get(position);
      if (item instanceof FileManagerModel) {
        return (FileManagerModel) item;
      }
    }
    return null;
  }

  public void addNewFile(FileManagerModel newItem) {
    newItem.setFilestate(FileState.ADD);
    allFiles.add(newItem);
    sortList(allFiles);

    if (!currentFilter.isEmpty()) {
      filter(currentFilter);
    } else {
      filteredFiles = new ArrayList<>(allFiles);
      buildDisplayList();
      notifyDataSetChanged();
    }
  }

  private void sortList(List<FileManagerModel> list) {
    Collections.sort(
        list,
        (o1, o2) -> {
          String path1 = o1.getFilePath();
          String path2 = o2.getFilePath();
          boolean isDir1 = FileUtil.isDirectory(path1);
          boolean isDir2 = FileUtil.isDirectory(path2);

          if (isDir1 && !isDir2) return -1;
          if (!isDir1 && isDir2) return 1;
          return path1.compareToIgnoreCase(path2);
        });
  }

  public List<FileManagerModel> getCurrentList() {
    return isFiltered() ? new ArrayList<>(filteredFiles) : new ArrayList<>(allFiles);
  }

  public List<FileManagerModel> getFilteredList() {
    return new ArrayList<>(filteredFiles);
  }

  public List<FileManagerModel> getAllFilesList() {
    return new ArrayList<>(allFiles);
  }

  public int getOriginalPosition(int displayPosition) {
    if (displayPosition < 0 || displayPosition >= displayItems.size()) return -1;

    Object item = displayItems.get(displayPosition);
    if (!(item instanceof FileManagerModel)) return -1;

    String path = ((FileManagerModel) item).getFilePath();
    for (int i = 0; i < allFiles.size(); i++) {
      if (allFiles.get(i).getFilePath().equals(path)) {
        return i;
      }
    }
    return -1;
  }

  public void updateItem(int position, FileManagerModel newItem) {
    if (position >= 0 && position < allFiles.size()) {
      allFiles.set(position, newItem);
      for (int i = 0; i < filteredFiles.size(); i++) {
        if (filteredFiles.get(i).getFilePath().equals(newItem.getFilePath())) {
          filteredFiles.set(i, newItem);
          notifyDisplayItemChanged(newItem.getFilePath());
          break;
        }
      }
    }
  }

  public void removeItem(int position) {
    if (position >= 0 && position < allFiles.size()) {
      FileManagerModel removedItem = allFiles.get(position);
      removedItem.setFilestate(FileState.DELETED);
      String removedPath = removedItem.getFilePath();
      allFiles.remove(position);
      removeFromFilteredByPath(removedPath);
    }
  }

  private boolean shouldApplyBlur(String filePath) {
    if (filePath == null) return false;
    String lowerPath = filePath.toLowerCase();
    return lowerPath.endsWith(".jpg")
        || lowerPath.endsWith(".jpeg")
        || lowerPath.endsWith(".png")
        || lowerPath.endsWith(".webp")
        || lowerPath.endsWith(".mp4");
  }

  public void removeItemByPath(String path) {
    for (int i = 0; i < allFiles.size(); i++) {
      if (allFiles.get(i).getFilePath().equals(path)) {
        allFiles.remove(i);
        break;
      }
    }
    removeFromFilteredByPath(path);
  }

  private void removeFromFilteredByPath(String path) {
    for (int i = 0; i < filteredFiles.size(); i++) {
      var model = filteredFiles.get(i);
      if (model.getFilePath().equals(path)) {
        model.setFilestate(FileState.DELETED);
        final int filteredPosition = i;

        int displayPos = -1;
        for (int j = 0; j < displayItems.size(); j++) {
          Object item = displayItems.get(j);
          if (item instanceof FileManagerModel
              && ((FileManagerModel) item).getFilePath().equals(path)) {
            displayPos = j;
            break;
          }
        }

        if (displayPos >= 0) {
          final int finalDisplayPos = displayPos;

          if (recyclerView != null && particleSmasher != null) {
            RecyclerView.ViewHolder viewHolder =
                recyclerView.findViewHolderForAdapterPosition(finalDisplayPos);

            if (viewHolder instanceof VH) {
              VH holder = (VH) viewHolder;
              particleSmasher
                  .with(holder.roots)
                  .setStyle(SmashAnimator.STYLE_EXPLOSION)
                  .setDuration(800)
                  .addAnimatorListener(
                      new SmashAnimator.OnAnimatorListener() {
                        @Override
                        public void onAnimatorStart() {}

                        @Override
                        public void onAnimatorEnd() {
                          filteredFiles.remove(filteredPosition);
                          buildDisplayList();
                          notifyDataSetChanged();
                        }
                      })
                  .start();
              return;
            }
          }
        }

        filteredFiles.remove(filteredPosition);
        buildDisplayList();
        notifyDataSetChanged();
        break;
      }
    }
  }

  public void addFiles(List<FileManagerModel> files) {
    for (FileManagerModel file : files) {
      file.setFilestate(FileState.ADD);
    }
    allFiles.addAll(files);
    sortList(allFiles);

    if (!currentFilter.isEmpty()) {
      filter(currentFilter);
    } else {
      filteredFiles = new ArrayList<>(allFiles);
      buildDisplayList();
      notifyDataSetChanged();
    }
  }

  public void setSearchMode(SearchMode mode) {
    this.currentSearchMode = mode;
    if (!TextUtils.isEmpty(currentFilter)) {
      filter(currentFilter);
    }
  }

  @Override
  public Filter getFilter() {
    return new Filter() {
      @Override
      protected FilterResults performFiltering(CharSequence constraint) {
        FilterResults results = new FilterResults();
        List<FileManagerModel> filteredList = new ArrayList<>();

        if (constraint == null || constraint.length() == 0) {
          filteredList.addAll(allFiles);
        } else {
          String filterPattern = constraint.toString();

          for (FileManagerModel item : allFiles) {
            File file = new File(item.getFilePath());
            String fileName = file.getName();
            boolean match = false;

            switch (currentSearchMode) {
              case REGEX:
                try {
                  Pattern pattern = Pattern.compile(filterPattern);
                  match = pattern.matcher(fileName).find();
                } catch (PatternSyntaxException e) {
                  match = false;
                }
                break;
              case REGEX_CASE_INSENSITIVE:
                try {
                  Pattern pattern = Pattern.compile(filterPattern, Pattern.CASE_INSENSITIVE);
                  match = pattern.matcher(fileName).find();
                } catch (PatternSyntaxException e) {
                  match = false;
                }
                break;
              case REGEX_MULTILINE:
                try {
                  Pattern pattern = Pattern.compile(filterPattern, Pattern.MULTILINE);
                  match = pattern.matcher(fileName).find();
                } catch (PatternSyntaxException e) {
                  match = false;
                }
                break;
              case REGEX_DOTALL:
                try {
                  Pattern pattern = Pattern.compile(filterPattern, Pattern.DOTALL);
                  match = pattern.matcher(fileName).find();
                } catch (PatternSyntaxException e) {
                  match = false;
                }
                break;
              case REGEX_UNICODE_CASE:
                try {
                  Pattern pattern = Pattern.compile(filterPattern, Pattern.UNICODE_CASE);
                  match = pattern.matcher(fileName).find();
                } catch (PatternSyntaxException e) {
                  match = false;
                }
                break;
              case NORMAL:
              default:
                match = fileName.toLowerCase().contains(filterPattern.toLowerCase());
                break;
            }

            if (match) {
              FileManagerModel filteredItem =
                  new FileManagerModel(item.getFilePath(), FileState.SEARCH);
              filteredList.add(filteredItem);
            }
          }
        }

        results.values = filteredList;
        results.count = filteredList.size();
        return results;
      }

      @Override
      protected void publishResults(CharSequence constraint, FilterResults results) {
        filteredFiles =
            (results.values != null) ? (List<FileManagerModel>) results.values : new ArrayList<>();
        currentFilter = constraint != null ? constraint.toString() : "";

        buildFilteredDisplayList();
        notifyDataSetChanged();
      }
    };
  }

  private void buildFilteredDisplayList() {
    displayItems.clear();

    if (viewType == ViewType.GRID || currentFilter.isEmpty()) {

      buildDisplayList();
      return;
    }

    List<FileManagerModel> folders = new ArrayList<>();
    List<FileManagerModel> files = new ArrayList<>();

    for (FileManagerModel item : filteredFiles) {
      if (FileUtil.isDirectory(item.getFilePath())) {
        folders.add(item);
      } else {
        files.add(item);
      }
    }

    if (!folders.isEmpty()) {
      displayItems.add(new HeaderItem("Folder"));
      for (FileManagerModel folder : folders) {
        displayItems.add(folder);
      }
    }

    if (!files.isEmpty()) {
      displayItems.add(new HeaderItem("File"));
      for (FileManagerModel file : files) {
        displayItems.add(file);
      }
    }
  }

  public void filter(String text) {
    currentFilter = text != null ? text.trim() : "";
    getFilter().filter(currentFilter);
  }

  public void clearFilter() {
    filter("");
  }

  public boolean isFiltered() {
    return !currentFilter.isEmpty();
  }

  public void clearNewMarks() {
    for (FileManagerModel item : allFiles) {
      item.setFilestate(FileState.NORMAL);
    }
    for (FileManagerModel item : filteredFiles) {
      item.setFilestate(FileState.NORMAL);
    }
    notifyDataSetChanged();
  }

  public FileManagerModel getItemByPath(String path) {
    for (FileManagerModel item : allFiles) {
      if (item.getFilePath().equals(path)) {
        return item;
      }
    }
    return null;
  }

  @Override
  public void onViewRecycled(@NonNull VH holder) {
    super.onViewRecycled(holder);
    if (!holder.isHeader) {
      holder.cardblur.setBackground(null);
      holder.cardblur.cancelBlur();
    }
  }

  public SearchMode getCurrentSearchMode() {
    return currentSearchMode;
  }

  private void setHighlightSearchText(
      TextView textView, String fullText, String searchText, SearchMode searchMode) {
    if (searchText == null || searchText.isEmpty()) {
      textView.setText(fullText);
      return;
    }

    SpannableString spannableString = new SpannableString(fullText);

    if (searchMode == SearchMode.NORMAL) {
      String lowerFullText = fullText.toLowerCase();
      String lowerSearchText = searchText.toLowerCase();

      int startPos = 0;
      while ((startPos = lowerFullText.indexOf(lowerSearchText, startPos)) != -1) {
        int endPos = startPos + searchText.length();
        applyHighlight(spannableString, startPos, endPos);
        startPos = endPos;
      }
    } else {
      try {
        Pattern pattern = createPattern(searchText, searchMode);
        Matcher matcher = pattern.matcher(fullText);

        while (matcher.find()) {
          int startPos = matcher.start();
          int endPos = matcher.end();
          applyHighlight(spannableString, startPos, endPos);
        }
      } catch (PatternSyntaxException e) {
        Log.e("FileManagerAd", "Regex error: " + e.getMessage());
      }
    }

    textView.setText(spannableString);
  }

  private void applyHighlight(SpannableString spannableString, int start, int end) {
    spannableString.setSpan(
        new ForegroundColorSpan(Color.BLACK), start, end, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
    spannableString.setSpan(
        new BackgroundColorSpan(Color.parseColor("#FFFFE0B2")),
        start,
        end,
        SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
  }

  private Pattern createPattern(String searchText, SearchMode searchMode) {
    switch (searchMode) {
      case REGEX_CASE_INSENSITIVE:
        return Pattern.compile(searchText, Pattern.CASE_INSENSITIVE);
      case REGEX_MULTILINE:
        return Pattern.compile(searchText, Pattern.MULTILINE);
      case REGEX_DOTALL:
        return Pattern.compile(searchText, Pattern.DOTALL);
      case REGEX_UNICODE_CASE:
        return Pattern.compile(searchText, Pattern.UNICODE_CASE);
      case REGEX:
      default:
        return Pattern.compile(searchText);
    }
  }

  public FileConentChange getFileContentState(String filePath) {
    return fileContentStates.getOrDefault(filePath, FileConentChange.NONE);
  }

  public void setFileContentState(String filePath, FileConentChange state) {
    fileContentStates.put(filePath, state);
    notifyDisplayItemChanged(filePath);
  }

  public void clearFileContentState(String filePath) {
    fileContentStates.remove(filePath);
    notifyDisplayItemChanged(filePath);
  }

  public Map<String, FileConentChange> getFileContentStatesMap() {
    return this.fileContentStates;
  }
}
