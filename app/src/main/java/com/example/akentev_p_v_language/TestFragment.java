package com.example.akentev_p_v_language;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import java.util.List;

public class TestFragment extends Fragment {

    private TextView nextLessonTitle, studyWords1, studyWords2, studyWords3, studyWords4;
    private CardView nextLessonCard, studyWordsCard1, studyWordsCard2, studyWordsCard3, studyWordsCard4;
    private Button startButtonNextLesson, startButtonStudyWords1, startButtonStudyWords2, startButtonStudyWords3, startButtonStudyWords4;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_test, container, false);

        nextLessonTitle = view.findViewById(R.id.nextLessonTitle);
        studyWords1 = view.findViewById(R.id.studyWords1);
        studyWords2 = view.findViewById(R.id.studyWords2);
        studyWords3 = view.findViewById(R.id.studyWords3);
        studyWords4 = view.findViewById(R.id.studyWords4);

        nextLessonCard = view.findViewById(R.id.nextLessonCard);
        studyWordsCard1 = view.findViewById(R.id.studyWordsCard1);
        studyWordsCard2 = view.findViewById(R.id.studyWordsCard2);
        studyWordsCard3 = view.findViewById(R.id.studyWordsCard3);
        studyWordsCard4 = view.findViewById(R.id.studyWordsCard4);

        startButtonNextLesson = view.findViewById(R.id.startButtonNextLesson);
        startButtonStudyWords1 = view.findViewById(R.id.startButtonStudyWords1);
        startButtonStudyWords2 = view.findViewById(R.id.startButtonStudyWords2);
        startButtonStudyWords3 = view.findViewById(R.id.startButtonStudyWords3);
        startButtonStudyWords4 = view.findViewById(R.id.startButtonStudyWords4);

        nextLessonTitle.setOnClickListener(v -> toggleButtonVisibility(startButtonNextLesson));
        studyWords1.setOnClickListener(v -> toggleButtonVisibility(startButtonStudyWords1));
        studyWords2.setOnClickListener(v -> toggleButtonVisibility(startButtonStudyWords2));
        studyWords3.setOnClickListener(v -> toggleButtonVisibility(startButtonStudyWords3));
        studyWords4.setOnClickListener(v -> toggleButtonVisibility(startButtonStudyWords4));

        startButtonNextLesson.setOnClickListener(v -> startTestActivity(11));
        startButtonStudyWords1.setOnClickListener(v -> startTestActivity(11));
        startButtonStudyWords2.setOnClickListener(v -> startTestActivity(7));
        startButtonStudyWords3.setOnClickListener(v -> startTestActivity(7));
        startButtonStudyWords4.setOnClickListener(v -> startTestActivity(2));

        return view;
    }

    private void toggleButtonVisibility(Button button) {
        button.setVisibility(button.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    private void startTestActivity(int categoryId) {
        Intent intent = new Intent(getActivity(), TestActivity.class);
        intent.putExtra("CATEGORY_ID", categoryId);

        SharedPreferences preferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        String selectedLanguage = preferences.getString("selected_language", "default_language");

        intent.putExtra("LANGUAGE_ID", getLanguageIdByName(selectedLanguage));
        startActivity(intent);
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
}