package com.example.akentev_p_v_language;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

import java.util.List;

public class PlusFragment extends Fragment {

    private static final String TAG = "PlusFragment";
    private DatabaseHelper dbHelper;
    private Spinner languageSpinner;
    private EditText foreignWordEditText, translationEditText, categoryEditText;
    private Button addButton, cancelButton;
    private List<Language> languageList;
    private ArrayAdapter<Language> languageAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_plus, container, false);

        languageSpinner = view.findViewById(R.id.languageSpinner);
        foreignWordEditText = view.findViewById(R.id.foreignWordEditText);
        translationEditText = view.findViewById(R.id.translationEditText);
        categoryEditText = view.findViewById(R.id.categoryEditText);
        addButton = view.findViewById(R.id.addButton);
        cancelButton = view.findViewById(R.id.cancelButton);

        dbHelper = new DatabaseHelper(getContext());

        loadLanguages();

        languageAdapter = new ArrayAdapter<>(getContext(), R.layout.spinner_item, languageList);
        languageAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        languageSpinner.setAdapter(languageAdapter);

        addButton.setOnClickListener(v -> addWordToDatabase());
        cancelButton.setOnClickListener(v -> clearFields());
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Language selectedLanguage = (Language) parent.getItemAtPosition(position);
                Log.d(TAG, "Selected language: " + selectedLanguage.getName() + " (ID: " + selectedLanguage.getId() + ")");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        return view;
    }

    private void loadLanguages() {
        languageList = dbHelper.getAllLanguages();
        languageAdapter = new ArrayAdapter<>(getContext(), R.layout.spinner_item, languageList);
        languageAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        languageSpinner.setAdapter(languageAdapter);
        languageAdapter.notifyDataSetChanged();
    }

    private void addWordToDatabase() {
        String wordNative = foreignWordEditText.getText().toString().trim();
        String wordTarget = translationEditText.getText().toString().trim();
        String categoryName = categoryEditText.getText().toString().trim();

        if (wordNative.isEmpty() || wordTarget.isEmpty()) {
            Toast.makeText(getContext(), "Пожалуйста, заполните все обязательные поля", Toast.LENGTH_SHORT).show();
            return;
        }

        Language selectedLanguage = (Language) languageSpinner.getSelectedItem();
        if (selectedLanguage == null) {
            Toast.makeText(getContext(), "Пожалуйста, выберите язык", Toast.LENGTH_SHORT).show();
            return;
        }

        int languageId = selectedLanguage.getId();
        Integer categoryId = null;
        if (!categoryName.isEmpty()) {
            int catId = dbHelper.getCategoryIdByName(categoryName);
            if (catId == -1) {
                catId = dbHelper.insertCategory(categoryName);
            }
            categoryId = catId;
        }

        Log.d(TAG, "Adding word: languageId=" + languageId + ", wordNative=" + wordNative +
                ", wordTarget=" + wordTarget + ", categoryId=" + categoryId);

        long newWordId = dbHelper.insertWord(languageId, wordNative, wordTarget, categoryId);
        if (newWordId != -1) {
            Toast.makeText(getContext(), "Слово успешно добавлено", Toast.LENGTH_SHORT).show();
            clearFields();
        } else {
            Toast.makeText(getContext(), "Ошибка при добавлении слова", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        foreignWordEditText.setText("");
        translationEditText.setText("");
        categoryEditText.setText("");
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (dbHelper == null) {
            dbHelper = new DatabaseHelper(context);
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        if (dbHelper != null) {
            dbHelper.close();
            dbHelper = null;
        }
    }
}