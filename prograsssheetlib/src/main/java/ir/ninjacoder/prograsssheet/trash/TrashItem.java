package ir.ninjacoder.prograsssheet.trash;

import java.io.File;

public class TrashItem {
  public File file;
  public String originalName;
  public long timestamp;

  public TrashItem(File file, String originalName, long timestamp) {
    this.file = file;
    this.originalName = originalName;
    this.timestamp = timestamp;
  }
}
