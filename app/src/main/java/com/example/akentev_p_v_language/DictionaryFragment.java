package com.example.akentev_p_v_language;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.example.akentev_p_v_language.DatabaseHelper;
import java.util.ArrayList;
import java.util.List;

public class DictionaryFragment extends Fragment {

    private TextView categoriesCount;
    private TextView languagesCount;
    private TextView languageTextView;
    private RecyclerView recyclerView;
    private List<Category> categories;
    private int languageCount = 3;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dictionary, container, false);

        categoriesCount = view.findViewById(R.id.categories_count);
        languagesCount = view.findViewById(R.id.languages_count);
        recyclerView = view.findViewById(R.id.recycler_view);
        languageTextView = view.findViewById(R.id.language_title);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        String currentLanguage = getCurrentSelectedLanguage();
        updateSelectedLanguageInUI(currentLanguage);

        languagesCount.setOnClickListener(v -> showLanguageSelectionDialog());

        loadCategoriesFromDatabase();
        updateLanguagesCount();

        return view;
    }

    private void showLanguageSelectionDialog() {
        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        List<String> languages = dbHelper.getLanguages();

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Выберите язык");

        LanguageAdapter adapter = new LanguageAdapter(languages, selectedLanguage -> {
            changeLanguage(selectedLanguage);
        });

        RecyclerView recyclerView = new RecyclerView(getContext());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        builder.setView(recyclerView);
        builder.setNegativeButton("Отмена", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }
    private String getCurrentSelectedLanguage() {
        SharedPreferences preferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        return preferences.getString("selected_language", "default_language");
    }

    private void changeLanguage(String selectedLanguage) {
        SharedPreferences preferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("selected_language", selectedLanguage);
        editor.apply();

        updateSelectedLanguageInUI(selectedLanguage);
        updateWordsForSelectedLanguage(selectedLanguage);
    }

    private void updateWordsForSelectedLanguage(String selectedLanguage) {
        DatabaseHelper dbHelper = new DatabaseHelper(getContext());

        int currentCategoryId = getCurrentSelectedCategoryId();
        if (currentCategoryId != -1) {
            List<Word> words = dbHelper.getWordsByCategoryIdAndLanguage(currentCategoryId, getLanguageIdByName(selectedLanguage));

            WordAdapter adapter = new WordAdapter(words, new WordAdapter.OnWordClickListener() {
                @Override
                public void onDeleteButtonClick(Word word) {
                }
            });
            recyclerView.setAdapter(adapter);
        }
    }

    private String getLanguageIdByName(String languageName) {
        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        List<Language> languages = dbHelper.getAllLanguages();

        for (Language language : languages) {
            if (language.getName().equals(languageName)) {
                return String.valueOf(language.getId());
            }
        }
        return null;
    }

    private void updateSelectedLanguageInUI(String language) {
        if (languageTextView != null) {
            languageTextView.setText(language);
        } else {
            Log.e("DictionaryFragment", "languageTextView is null. Check if it is initialized properly.");
        }
    }

    private void updateLanguagesCount() {
        DatabaseHelper dbHelper = new DatabaseHelper(getContext());

        int languagesCountValue = dbHelper.getLanguagesCount();

        languagesCount.setText(String.valueOf(languagesCountValue));
    }

    private int getCurrentSelectedCategoryId() {
        SharedPreferences preferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        return preferences.getInt("current_category_id", -1);
    }

    private void loadCategoriesFromDatabase() {
        DatabaseHelper dbHelper = new DatabaseHelper(getContext());

        categories = dbHelper.getAllCategories();
        if (categories == null) {
            categories = new ArrayList<>();
        }

        categoriesCount.setText(String.valueOf(categories.size()));
        languagesCount.setText("1");

        CategoryAdapter adapter = new CategoryAdapter(categories, dbHelper, new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(Category category) {
            }
        });

        recyclerView.setAdapter(adapter);
    }
    private void navigateToWordsPage(Category category) {
        String selectedLanguage = getCurrentSelectedLanguage();
        String languageId = getLanguageIdByName(selectedLanguage);

        Log.d("DictionaryFragment", "Navigating to Words Page: Category ID = " + category.getId() + ", Language ID = " + languageId);

        Intent intent = new Intent(getActivity(), TestActivity.class);
        intent.putExtra("CATEGORY_ID", category.getId());
        intent.putExtra("LANGUAGE_ID", languageId);
        startActivity(intent);
    }

}