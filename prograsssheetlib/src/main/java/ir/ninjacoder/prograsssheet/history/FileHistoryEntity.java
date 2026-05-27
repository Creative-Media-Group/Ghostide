package ir.ninjacoder.prograsssheet.history;

public class FileHistoryEntity {
  private long id;
  private String path;
  private long timestamp;

  public FileHistoryEntity(String path, long timestamp) {
    this.path = path;
    this.timestamp = timestamp;
  }

  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }

  public String getPath() {
    return path;
  }

  public void setPath(String path) {
    this.path = path;
  }

  public long getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(long timestamp) {
    this.timestamp = timestamp;
  }
}
