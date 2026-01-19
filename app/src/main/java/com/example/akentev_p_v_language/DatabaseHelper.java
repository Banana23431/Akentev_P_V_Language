package com.example.akentev_p_v_language;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private final Context myContext;
    public static final String DB_NAME = "lexbase.db";
    private static final int DB_VERSION = 20;
    public static final String TABLE_LANGUAGES = "languages";
    public static final String TABLE_WORDS = "words";
    public static final String TABLE_CATEGORIES = "categories";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_CODE = "code";
    public static final String COLUMN_LANGUAGE_ID = "language_id";
    public static final String COLUMN_WORD_NATIVE = "word_native";
    public static final String COLUMN_WORD_TARGET = "word_target";
    public static final String COLUMN_CATEGORY_ID = "category_id";
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        myContext = context;
        create_db();
    }

    private void create_db() {
        String dbPath = myContext.getDatabasePath(DB_NAME).getPath();
        File dbFile = new File(dbPath);


        if (!dbFile.exists()) {
            File dbDir = dbFile.getParentFile();
            if (dbDir != null && !dbDir.exists()) {
                dbDir.mkdirs();
            }

            try (InputStream myInput = myContext.getAssets().open(DB_NAME);
                 OutputStream myOutput = new FileOutputStream(dbPath)) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = myInput.read(buffer)) > 0) {
                    myOutput.write(buffer, 0, length);
                }
                myOutput.flush();
                Log.d(TAG, "Database copied successfully");

            } catch (IOException e) {
                Log.e(TAG, "Error copying database", e);
                throw new Error("Problem copying database");
            }
        }
    }

    public void onCreate(SQLiteDatabase db) {
        String CREATE_WORDS_TABLE = "CREATE TABLE " + TABLE_WORDS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_WORD_NATIVE + " TEXT,"
                + COLUMN_WORD_TARGET + " TEXT,"
                + COLUMN_LANGUAGE_ID + " TEXT"
                + ")";
        db.execSQL(CREATE_WORDS_TABLE);
    }

    public int getLanguagesCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM languages", null);

        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    public List<String> getLanguages() {
        List<String> languages = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name FROM languages", null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    String language = cursor.getString(0);
                    languages.add(language);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return languages;
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);

        myContext.deleteDatabase(DB_NAME);
        create_db();
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    public List<Language> getAllLanguages() {
        List<Language> languageList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_LANGUAGES, new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_CODE},
                    null, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int idColumnIndex = cursor.getColumnIndex(COLUMN_ID);
                int nameColumnIndex = cursor.getColumnIndex(COLUMN_NAME);
                int codeColumnIndex = cursor.getColumnIndex(COLUMN_CODE);

                if (idColumnIndex >= 0 && nameColumnIndex >= 0 && codeColumnIndex >= 0) {
                    do {
                        int id = cursor.getInt(idColumnIndex);
                        String name = cursor.getString(nameColumnIndex);
                        String code = cursor.getString(codeColumnIndex);
                        Language language = new Language(id, name, code);
                        languageList.add(language);
                    } while (cursor.moveToNext());
                } else {
                    Log.e(TAG, "One or more columns not found in languages table");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all languages", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return languageList;
    }
    public int getCategoryIdByName(String categoryName) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID};
        String selection = COLUMN_NAME + " = ?";
        String[] selectionArgs = {categoryName};
        Cursor cursor = null;
        int categoryId = -1;

        try {
            cursor = db.query(TABLE_CATEGORIES, columns, selection, selectionArgs, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                categoryId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error querying category ID", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return categoryId;
    }

    public int insertCategory(String categoryName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, categoryName);
        long newCategoryId = -1;

        try {
            newCategoryId = db.insert(TABLE_CATEGORIES, null, values);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting category", e);
        } finally {
            db.close();
        }

        return (int) newCategoryId;
    }

    public long insertWord(int languageId, String wordNative, String wordTarget, Integer categoryId) {
        SQLiteDatabase db = null;
        long newWordId = -1;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_LANGUAGE_ID, languageId);
            values.put(COLUMN_WORD_NATIVE, wordNative);
            values.put(COLUMN_WORD_TARGET, wordTarget);

            if (categoryId != null) {
                values.put(COLUMN_CATEGORY_ID, categoryId);
            }

            Log.d(TAG, "insertWord: values=" + values.toString());

            newWordId = db.insert(TABLE_WORDS, null, values);

            Log.d(TAG, "insertWord: newWordId=" + newWordId);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting word", e);
        } finally {
            if (db != null) {
                db.close();
            }
        }
        return newWordId;
    }
    public List<Category> getAllCategories() {
        List<Category> categoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_CATEGORIES, new String[]{COLUMN_ID, COLUMN_NAME},
                    null, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int nameIndex = cursor.getColumnIndex(COLUMN_NAME);

                do {
                    int id = cursor.getInt(idIndex);
                    String name = cursor.getString(nameIndex);
                    categoryList.add(new Category(id, name, new ArrayList<Word>()));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting categories", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return categoryList;
    }
    public List<Word> getWordsByCategoryIdAndLanguage(int categoryId, String languageId) {
        List<Word> wordList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_WORDS,
                    new String[]{COLUMN_ID, COLUMN_WORD_NATIVE, COLUMN_WORD_TARGET, COLUMN_LANGUAGE_ID},
                    COLUMN_CATEGORY_ID + " = ? AND " + COLUMN_LANGUAGE_ID + " = ?",
                    new String[]{String.valueOf(categoryId), languageId},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int wordIndex = cursor.getColumnIndex(COLUMN_WORD_NATIVE);
                int translationIndex = cursor.getColumnIndex(COLUMN_WORD_TARGET);

                do {
                    int id = cursor.getInt(idIndex);
                    String word = cursor.getString(wordIndex);
                    String translation = cursor.getString(translationIndex);
                    wordList.add(new Word(id, word, translation, languageId));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting words for category ID: " + categoryId + " and language: " + languageId, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return wordList;
    }
    public boolean deleteWordById(int wordId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_WORDS, COLUMN_ID + " = ?", new String[]{String.valueOf(wordId)});
        db.close();
        return rowsAffected > 0; // Возвращаем true, если слово было успешно удалено
    }

}