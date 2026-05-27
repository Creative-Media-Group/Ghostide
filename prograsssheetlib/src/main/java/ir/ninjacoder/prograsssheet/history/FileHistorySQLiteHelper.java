package ir.ninjacoder.prograsssheet.history;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class FileHistorySQLiteHelper extends SQLiteOpenHelper {

  private static final String DATABASE_NAME = "file_history.db";
  private static final int DATABASE_VERSION = 1;
  private static final String TABLE_NAME = "file_history";
  private static final String COL_ID = "id";
  private static final String COL_PATH = "path";
  private static final String COL_TIMESTAMP = "timestamp";

  public FileHistorySQLiteHelper(Context context) {
    super(context, DATABASE_NAME, null, DATABASE_VERSION);
  }

  @Override
  public void onCreate(SQLiteDatabase db) {
    String createTable =
        "CREATE TABLE "
            + TABLE_NAME
            + " ("
            + COL_ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_PATH
            + " TEXT NOT NULL, "
            + COL_TIMESTAMP
            + " INTEGER NOT NULL)";
    db.execSQL(createTable);
  }

  @Override
  public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
    onCreate(db);
  }

  public void insert(String path, long timestamp) {
    SQLiteDatabase db = getWritableDatabase();
    db.execSQL(
        "INSERT INTO " + TABLE_NAME + " (" + COL_PATH + ", " + COL_TIMESTAMP + ") VALUES (?, ?)",
        new Object[] {path, timestamp});
    db.close();
  }

  public List<FileHistoryEntity> getRecentHistory() {
    List<FileHistoryEntity> list = new ArrayList<>();
    SQLiteDatabase db = getReadableDatabase();
    Cursor cursor =
        db.rawQuery(
            "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_TIMESTAMP + " DESC LIMIT 60", null);
    while (cursor.moveToNext()) {
      long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
      String path = cursor.getString(cursor.getColumnIndexOrThrow(COL_PATH));
      long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COL_TIMESTAMP));
      FileHistoryEntity entity = new FileHistoryEntity(path, timestamp);
      entity.setId(id);
      list.add(entity);
    }
    cursor.close();
    db.close();
    return list;
  }

  public void trimHistory() {
    SQLiteDatabase db = getWritableDatabase();
    db.execSQL(
        "DELETE FROM "
            + TABLE_NAME
            + " WHERE "
            + COL_ID
            + " NOT IN "
            + "(SELECT "
            + COL_ID
            + " FROM "
            + TABLE_NAME
            + " ORDER BY "
            + COL_TIMESTAMP
            + " DESC LIMIT 60)");
    db.close();
  }

  public void clearHistory() {
    SQLiteDatabase db = getWritableDatabase();
    db.execSQL("DELETE FROM " + TABLE_NAME);
    db.close();
  }

  public void deleteById(long id) {
    SQLiteDatabase db = getWritableDatabase();
    db.execSQL("DELETE FROM " + TABLE_NAME + " WHERE " + COL_ID + " = ?", new Object[] {id});
    db.close();
  }

  public void update(FileHistoryEntity entity) {
    SQLiteDatabase db = getWritableDatabase();
    db.execSQL(
        "UPDATE "
            + TABLE_NAME
            + " SET "
            + COL_PATH
            + " = ?, "
            + COL_TIMESTAMP
            + " = ? WHERE "
            + COL_ID
            + " = ?",
        new Object[] {entity.getPath(), entity.getTimestamp(), entity.getId()});
    db.close();
  }
}
