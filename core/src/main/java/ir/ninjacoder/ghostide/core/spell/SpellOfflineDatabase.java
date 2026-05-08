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
  private static final int DATABASE_VERSION = 2;
  private static final String TABLE_WORDS = "offline_words";
  private static final String TABLE_CUSTOM = "custom_words";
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
    // Main words table
    String createWordsTable =
        "CREATE TABLE "
            + TABLE_WORDS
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
    db.execSQL(createWordsTable);

    // Custom user words table
    String createCustomTable =
        "CREATE TABLE "
            + TABLE_CUSTOM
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
    db.execSQL(createCustomTable);
  }

  @Override
  public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    if (oldVersion < 2) {
      String createCustomTable =
          "CREATE TABLE IF NOT EXISTS "
              + TABLE_CUSTOM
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
      db.execSQL(createCustomTable);
    }
  }

  public void addWord(String word, int frequency, String locale) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(COL_WORD, word.toLowerCase());
    values.put(COL_FREQ, frequency);
    values.put(COL_LOCALE, locale);
    db.insertWithOnConflict(TABLE_WORDS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
  }

  public void addCustomWord(String word, int frequency, String locale) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(COL_WORD, word.toLowerCase());
    values.put(COL_FREQ, frequency);
    values.put(COL_LOCALE, locale);
    db.insertWithOnConflict(TABLE_CUSTOM, null, values, SQLiteDatabase.CONFLICT_IGNORE);
  }

  public void removeWord(String word) {
    SQLiteDatabase db = getWritableDatabase();
    db.delete(TABLE_WORDS, COL_WORD + " = ?", new String[] {word.toLowerCase()});
    db.delete(TABLE_CUSTOM, COL_WORD + " = ?", new String[] {word.toLowerCase()});
  }

  public boolean isWordExists(String word) {
    SQLiteDatabase db = getReadableDatabase();
    word = word.toLowerCase();

    // Check main table
    Cursor cursor =
        db.query(
            TABLE_WORDS,
            new String[] {COL_ID},
            COL_WORD + " = ?",
            new String[] {word},
            null,
            null,
            null);
    boolean exists = cursor.getCount() > 0;
    cursor.close();

    if (!exists) {
      // Check custom table
      cursor =
          db.query(
              TABLE_CUSTOM,
              new String[] {COL_ID},
              COL_WORD + " = ?",
              new String[] {word},
              null,
              null,
              null);
      exists = cursor.getCount() > 0;
      cursor.close();
    }

    return exists;
  }

  public int getWordCount() {
    SQLiteDatabase db = getReadableDatabase();
    Cursor cursor =
        db.rawQuery(
            "SELECT COUNT(*) FROM (SELECT "
                + COL_WORD
                + " FROM "
                + TABLE_WORDS
                + " UNION SELECT "
                + COL_WORD
                + " FROM "
                + TABLE_CUSTOM
                + ")",
            null);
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

    // Get from main table
    Cursor cursor = db.query(TABLE_WORDS, null, null, null, null, null, COL_WORD + " ASC");
    while (cursor.moveToNext()) {
      SpellOfflineWord word = new SpellOfflineWord();
      word.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
      word.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COL_WORD)));
      word.setFrequency(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FREQ)));
      word.setLocale(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCALE)));
      words.add(word);
    }
    cursor.close();

    // Get from custom table
    cursor = db.query(TABLE_CUSTOM, null, null, null, null, null, COL_WORD + " ASC");
    while (cursor.moveToNext()) {
      SpellOfflineWord word = new SpellOfflineWord();
      word.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)) + 1000000);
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
    word = word.toLowerCase();

    Cursor cursor =
        db.query(TABLE_WORDS, null, COL_WORD + " = ?", new String[] {word}, null, null, null);

    SpellOfflineWord result = null;
    if (cursor.moveToFirst()) {
      result = cursorToWord(cursor);
    }
    cursor.close();

    if (result == null) {
      cursor =
          db.query(TABLE_CUSTOM, null, COL_WORD + " = ?", new String[] {word}, null, null, null);
      if (cursor.moveToFirst()) {
        result = cursorToWord(cursor);
      }
      cursor.close();
    }

    return result;
  }

  private SpellOfflineWord cursorToWord(Cursor cursor) {
    SpellOfflineWord word = new SpellOfflineWord();
    word.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
    word.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COL_WORD)));
    word.setFrequency(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FREQ)));
    word.setLocale(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCALE)));
    return word;
  }

  public List<SpellOfflineWord> searchWords(String query, int limit) {
    List<SpellOfflineWord> words = new ArrayList<>();
    SQLiteDatabase db = getReadableDatabase();
    query = "%" + query.toLowerCase() + "%";

    Cursor cursor =
        db.rawQuery(
            "SELECT * FROM "
                + TABLE_WORDS
                + " WHERE "
                + COL_WORD
                + " LIKE ? "
                + "UNION SELECT * FROM "
                + TABLE_CUSTOM
                + " WHERE "
                + COL_WORD
                + " LIKE ? "
                + "ORDER BY "
                + COL_WORD
                + " ASC LIMIT ?",
            new String[] {query, query, String.valueOf(limit)});

    while (cursor.moveToNext()) {
      words.add(cursorToWord(cursor));
    }
    cursor.close();

    return words;
  }
}
