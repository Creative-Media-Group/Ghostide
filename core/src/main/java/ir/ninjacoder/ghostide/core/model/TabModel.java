package ir.ninjacoder.ghostide.core.model;

import java.io.File;
import java.util.UUID;

public class TabModel {
  private String id;
  private String path;
  private String name;
  private boolean pinned;
  private boolean textChanged;

  public TabModel(String path) {
    this.id = UUID.randomUUID().toString();
    this.path = path;
    this.name = new File(path).getName();
    this.pinned = false;
    this.textChanged = false;
  }

  public TabModel(String id, String path, String name, boolean pinned, boolean textChanged) {
    this.id = id;
    this.path = path;
    this.name = name;
    this.pinned = pinned;
    this.textChanged = textChanged;
  }

  public String getId() {
    return id;
  }

  public String getPath() {
    return path;
  }

  public void setPath(String path) {
    this.path = path;
    this.name = new File(path).getName();
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public boolean isPinned() {
    return pinned;
  }

  public void setPinned(boolean pinned) {
    this.pinned = pinned;
  }

  public boolean isTextChanged() {
    return textChanged;
  }

  public void setTextChanged(boolean textChanged) {
    this.textChanged = textChanged;
  }
}
