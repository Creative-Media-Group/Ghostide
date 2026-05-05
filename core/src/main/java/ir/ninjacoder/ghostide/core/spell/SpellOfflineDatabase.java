package ir.ninjacoder.ghostide.core.spell;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class SpellOfflineDatabase extends SQLiteOpenHelper {

  private static final String DATABASE_NAME = "spell_offline.db";
  private static final int DATABASE_VERSION = 1;
  private static final String TABLE_NAME = "offline_words";
  private static final String COL_ID = "id";
  private static final String COL_WORD = "word";
  private static final String COL_FREQ = "frequency";
  private static final String COL_LOCALE = "locale";

  private static SpellOfflineDatabase instance;

  public static synchronized SpellOfflineDatabase getInstance(Context context) {
    if (instance == null) {
      instance = new SpellOfflineDatabase(context.getApplicationContext());
    }
    return instance;
  }

  private SpellOfflineDatabase(Context context) {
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
            + COL_WORD
            + " TEXT UNIQUE NOT NULL, "
            + COL_FREQ
            + " INTEGER DEFAULT 250, "
            + COL_LOCALE
            + " TEXT DEFAULT 'en_US'"
            + ");";
    db.execSQL(createTable);
  }

  @Override
  public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
    onCreate(db);
  }

  public void addWord(String word, int frequency, String locale) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(COL_WORD, word);
    values.put(COL_FREQ, frequency);
    values.put(COL_LOCALE, locale);
    db.insertWithOnConflict(TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_IGNORE);
  }

  public void removeWord(String word) {
    SQLiteDatabase db = getWritableDatabase();
    db.delete(TABLE_NAME, COL_WORD + " = ?", new String[] {word});
  }

  public boolean isWordExists(String word) {
    SQLiteDatabase db = getReadableDatabase();
    Cursor cursor =
        db.query(
            TABLE_NAME,
            new String[] {COL_ID},
            COL_WORD + " = ?",
            new String[] {word},
            null,
            null,
            null);
    boolean exists = cursor.getCount() > 0;
    cursor.close();
    return exists;
  }

  // متد جدید برای گرفتن تعداد کلمات
  public int getWordCount() {
    SQLiteDatabase db = getReadableDatabase();
    Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NAME, null);
    int count = 0;
    if (cursor.moveToFirst()) {
      count = cursor.getInt(0);
    }
    cursor.close();
    return count;
  }

  public List<SpellOfflineWord> getAllWords() {
    List<SpellOfflineWord> words = new ArrayList<>();
    SQLiteDatabase db = getReadableDatabase();
    Cursor cursor = db.query(TABLE_NAME, null, null, null, null, null, COL_WORD + " ASC");

    while (cursor.moveToNext()) {
      SpellOfflineWord word = new SpellOfflineWord();
      word.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
      word.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COL_WORD)));
      word.setFrequency(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FREQ)));
      word.setLocale(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCALE)));
      words.add(word);
    }
    cursor.close();
    return words;
  }

  public SpellOfflineWord getWord(String word) {
    SQLiteDatabase db = getReadableDatabase();
    Cursor cursor =
        db.query(TABLE_NAME, null, COL_WORD + " = ?", new String[] {word}, null, null, null);

    SpellOfflineWord result = null;
    if (cursor.moveToFirst()) {
      result = new SpellOfflineWord();
      result.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
      result.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COL_WORD)));
      result.setFrequency(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FREQ)));
      result.setLocale(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCALE)));
    }
    cursor.close();
    return result;
  }
}
