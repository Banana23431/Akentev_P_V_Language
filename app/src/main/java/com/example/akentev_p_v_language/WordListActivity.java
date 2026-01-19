package com.example.akentev_p_v_language;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import java.util.List;

public class WordListActivity extends AppCompatActivity implements WordAdapter.OnWordClickListener {
    private TextView categoryName;
    private TextView wordsCount;
    private TextView progressText;
    private RecyclerView wordsRecyclerView;
    private ProgressBar progressBar;

    private List<Word> words;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_list);

        categoryName = findViewById(R.id.category_name);
        wordsCount = findViewById(R.id.words_count);
        progressText = findViewById(R.id.progress_text);
        wordsRecyclerView = findViewById(R.id.words_recycler_view);
        progressBar = findViewById(R.id.progress_bar);

        dbHelper = new DatabaseHelper(this);
        int categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
        String categoryTitle = getIntent().getStringExtra("CATEGORY_TITLE");

        categoryName.setText(categoryTitle);

        String languageId = getCurrentSelectedLanguage();
        String languageIdFromPrefs = getLanguageIdByName(languageId);

        words = dbHelper.getWordsByCategoryIdAndLanguage(categoryId, languageIdFromPrefs);
        wordsCount.setText(String.valueOf(words.size()));

        String languageName = getLanguageNameById(Integer.parseInt(languageIdFromPrefs));
        if (languageName != null) {
            TextView languageTextView = findViewById(R.id.language);
            if (languageTextView != null) {
                languageTextView.setText(languageName);
            } else {
                Log.e("WordListActivity", "language TextView is null!");
            }
        }

        int studiedWordsCount = (int) words.stream().filter(word -> word.isStudied()).count();
        progressText.setText(studiedWordsCount + "/" + words.size());
        progressBar.setMax(words.size());
        progressBar.setProgress(studiedWordsCount);

        WordAdapter wordAdapter = new WordAdapter(words, this);
        wordsRecyclerView.setAdapter(wordAdapter);
        wordsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private String getLanguageIdByName(String languageName) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Language> languages = dbHelper.getAllLanguages();

        for (Language language : languages) {
            if (language.getName().equals(languageName)) {
                return String.valueOf(language.getId());
            }
        }
        return null;
    }

    private String getLanguageNameById(int languageId) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Language> languages = dbHelper.getAllLanguages();

        for (Language language : languages) {
            if (language.getId() == languageId) {
                return language.getName();
            }
        }
        return null;
    }
    private void updateUIWithSelectedLanguage() {
        String languageName = getCurrentSelectedLanguage();
        if (languageName != null) {
            TextView languageNameTextView = findViewById(R.id.language);
            languageNameTextView.setText(languageName);
        }
    }
    @Override
    public void onDeleteButtonClick(Word word) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить слово")
                .setMessage("Вы уверены, что хотите удалить слово '" + word.getWord() + "'?")
                .setPositiveButton("Да", (dialog, which) -> {
                    if (dbHelper.deleteWordById(word.getId())) {
                        Toast.makeText(this, "Слово удалено успешно!", Toast.LENGTH_SHORT).show();
                        words.remove(word);
                        updateWordList();
                    } else {
                        Toast.makeText(this, "Ошибка при удалении слова!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void updateWordList() {
        wordsCount.setText(String.valueOf(words.size()));
        int studiedWordsCount = (int) words.stream().filter(Word::isStudied).count();
        progressText.setText(studiedWordsCount + "/" + words.size());
        progressBar.setMax(words.size());
        progressBar.setProgress(studiedWordsCount);

        WordAdapter wordAdapter = new WordAdapter(words, this);
        wordsRecyclerView.setAdapter(wordAdapter);
        wordsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private String getCurrentSelectedLanguage() {
        SharedPreferences preferences = getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        return preferences.getString("selected_language", "default_language");
    }
}