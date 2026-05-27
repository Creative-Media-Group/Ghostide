package ir.ninjacoder.ghostide.core.model.fileeventbs;

public class FileChangeEvent {
  public static final int DELETE = 0;
  public static final int COPY = 1;
  public static final int MOVE = 2;
  public static final int RENAME = 3;

  public final int type;
  public final String oldPath;
  public final String newPath;

  public FileChangeEvent(int type, String oldPath, String newPath) {
    this.type = type;
    this.oldPath = oldPath;
    this.newPath = newPath;
  }
}
