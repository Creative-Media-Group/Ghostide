package ir.ninjacoder.ghostide.core.config.tab;

import android.widget.ImageView;
import ir.ninjacoder.ghostide.core.folder.FileIconHelper;
import ir.ninjacoder.ghostide.core.glidecompat.GlideCompat;
import java.io.File;

public class TabLayoutIcon {
  private String pathFile;
  private ImageView iconLoader;

  public TabLayoutIcon(String pathFile, ImageView iconLoader) {
    this.pathFile = pathFile;
    this.iconLoader = iconLoader;
  }

  public void bindIconManager() {
    if (iconLoader == null) {
      return;
    }
    if (pathFile.endsWith(".svg")) {
      GlideCompat.LoadSvg(pathFile, iconLoader);
    } else if (pathFile.endsWith(".xml")) {
      GlideCompat.LoadVector(pathFile, iconLoader);
    } else if (pathFile.endsWith(".java")) {
      GlideCompat.setLoadJavaModel(iconLoader, new File(pathFile));
    } else if (pathFile.endsWith(".scala")) {
      GlideCompat.LoadSvgInAsster("icon/scala.svg", iconLoader);
    } else {
      var icon = new FileIconHelper(pathFile);
      icon.setDynamicFolderEnabled(false);
      icon.setEnvironmentEnabled(false);
      icon.bindIcon(iconLoader);
    }
  }

  public void reloadIcon() {
    if (pathFile.endsWith(".svg")) {
      GlideCompat.LoadSvg(pathFile, iconLoader);
    } else if (pathFile.endsWith(".xml")) {
      GlideCompat.LoadVector(pathFile, iconLoader);
    } else if (pathFile.endsWith(".java")) {
      GlideCompat.setLoadJavaModel(iconLoader, new File(pathFile));
    }
  }
}
