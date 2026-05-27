package ir.ninjacoder.prograsssheet.search.events;

import org.greenrobot.eventbus.EventBus;

public class OpenFileWithSearchEvent {
  public final String filePath;
  public final String query;
  public final boolean regexMode;
  public final boolean caseSensitive;
  public final int lineNumber;

  public OpenFileWithSearchEvent(
      String filePath, String query, boolean regexMode, boolean caseSensitive, int lineNumber) {
    this.filePath = filePath;
    this.query = query;
    this.regexMode = regexMode;
    this.caseSensitive = caseSensitive;
    this.lineNumber = lineNumber;
  }

  public static void post(
      String filePath, String query, boolean regexMode, boolean caseSensitive, int lineNumber) {
    EventBus.getDefault()
        .post(new OpenFileWithSearchEvent(filePath, query, regexMode, caseSensitive, lineNumber));
  }
}
