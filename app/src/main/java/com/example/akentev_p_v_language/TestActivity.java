package com.example.akentev_p_v_language;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TestActivity extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = "TestActivity";
    private DatabaseHelper dbHelper;
    private TextView questionTextView;
    private TextView wordTextView;
    private Button answerButton1, answerButton2, answerButton3, answerButton4;
    private Button nextButton;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int correctAnswersCount = 0;
    private int categoryId;
    private String languageId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        dbHelper = new DatabaseHelper(this);
        questionTextView = findViewById(R.id.questionTextView);
        wordTextView = findViewById(R.id.wordTextView);
        answerButton1 = findViewById(R.id.answerButton1);
        answerButton2 = findViewById(R.id.answerButton2);
        answerButton3 = findViewById(R.id.answerButton3);
        answerButton4 = findViewById(R.id.answerButton4);
        nextButton = findViewById(R.id.nextButton);

        answerButton1.setOnClickListener(this);
        answerButton2.setOnClickListener(this);
        answerButton3.setOnClickListener(this);
        answerButton4.setOnClickListener(this);
        nextButton.setOnClickListener(this);

        questions = new ArrayList<>();

        Intent intent = getIntent();
        categoryId = intent.getIntExtra("CATEGORY_ID", 0);
        languageId = intent.getStringExtra("LANGUAGE_ID");

        new LoadQuestionsTask(this).execute();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.nextButton) {
            loadNextQuestion();
        } else if (v instanceof Button) {
            Button clickedButton = (Button) v;
            checkAnswer(clickedButton.getText().toString());
        }
    }

    private class LoadQuestionsTask extends AsyncTask<Void, Void, Void> {
        private final Context context;

        public LoadQuestionsTask(Context context) {
            this.context = context;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            loadQuestionsFromDatabase();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (!questions.isEmpty()) {
                displayQuestion(questions.get(currentQuestionIndex));
            } else {
                Toast.makeText(TestActivity.this, "No questions found in the database!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadQuestionsFromDatabase() {
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = dbHelper.getReadableDatabase();
            if (db != null) {
                String query = "SELECT * FROM words WHERE category_id = ? AND language_id = ? ORDER BY RANDOM() LIMIT 10";
                cursor = db.rawQuery(query, new String[]{String.valueOf(categoryId), languageId});

                if (cursor != null && cursor.moveToFirst()) {
                    do {
                        int wordId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                        String wordNative = cursor.getString(cursor.getColumnIndexOrThrow("word_native"));
                        String wordTarget = cursor.getString(cursor.getColumnIndexOrThrow("word_target"));

                        String questionText = "Как переводится слово '" + wordNative + "'?";
                        List<String> incorrectAnswers = getIncorrectAnswers(db, wordTarget);
                        List<String> answers = new ArrayList<>();
                        answers.add(wordTarget);
                        answers.addAll(incorrectAnswers);
                        Collections.shuffle(answers);

                        Question question = new Question(wordId, questionText, wordNative, wordTarget, answers);
                        questions.add(question);
                    } while (cursor.moveToNext());
                } else {
                    Log.w(TAG, "No words found in the database for category_id " + categoryId);
                    runOnUiThread(() -> Toast.makeText(TestActivity.this, "No words found for category_id " + categoryId + "!", Toast.LENGTH_SHORT).show());
                }
            } else {
                Log.e(TAG, "Database is null!");
                runOnUiThread(() -> Toast.makeText(TestActivity.this, "Database is null!", Toast.LENGTH_SHORT).show());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading words", e);
            runOnUiThread(() -> Toast.makeText(TestActivity.this, "Error loading words!", Toast.LENGTH_SHORT).show());
        } finally {
            if (cursor != null) { cursor.close(); }
            if (db != null) { db.close(); }
        }
    }

    private List<String> getIncorrectAnswers(SQLiteDatabase db, String correctWordTarget) {
        List<String> incorrectAnswers = new ArrayList<>();
        Cursor cursor = null;

        try {
            String query = "SELECT word_target FROM words WHERE word_target != ? AND category_id = ? AND language_id = ? ORDER BY RANDOM() LIMIT 3";
            cursor = db.rawQuery(query, new String[]{correctWordTarget, String.valueOf(categoryId), languageId});
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String wordTarget = cursor.getString(cursor.getColumnIndexOrThrow("word_target"));
                    incorrectAnswers.add(wordTarget);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting incorrect answers", e);
        } finally {
            if (cursor != null) { cursor.close(); }
        }

        return incorrectAnswers;
    }

    private void displayQuestion(Question question) {
        questionTextView.setText(question.getQuestionText());
        wordTextView.setText(question.getWordNative());
        answerButton1.setText(question.getAnswers().get(0));
        answerButton2.setText(question.getAnswers().get(1));
        answerButton3.setText(question.getAnswers().get(2));
        answerButton4.setText(question.getAnswers().get(3));
    }

    private void checkAnswer(String selectedAnswer) {
        Question currentQuestion = questions.get(currentQuestionIndex);
        if (selectedAnswer.equals(currentQuestion.getCorrectAnswer())) {
            correctAnswersCount++;
            Toast.makeText(this, "Правильно!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Неправильно. Правильный ответ: " + currentQuestion.getCorrectAnswer(), Toast.LENGTH_SHORT).show();
        }
        loadNextQuestion();
    }

    private void loadNextQuestion() {
        currentQuestionIndex++;
        if (currentQuestionIndex < questions.size()) {
            displayQuestion(questions.get(currentQuestionIndex));
        } else {
            int masteryLevel = getMasteryLevel();
            saveProgressToDatabase(masteryLevel);
            String score = calculateScore();
            String message = "Тест завершен!\nПравильных ответов: " + correctAnswersCount + " из " + questions.size() + "\nОценка: " + score;

            new AlertDialog.Builder(this)
                    .setTitle("Результат теста")
                    .setMessage(message)
                    .setPositiveButton("OK", (dialog, which) -> finish())
                    .setCancelable(false)
                    .show();
        }
    }

    private String calculateScore() {
        float percentage = (float) correctAnswersCount / questions.size() * 100;
        String grade;
        if (percentage >= 90) {
            grade = "Отлично!";
        } else if (percentage >= 80) {
            grade = "Хорошо!";
        } else if (percentage >= 70) {
            grade = "Неплохо!";
        } else if (percentage >= 60) {
            grade = "Удовлетворительно!";
        } else {
            grade = "Попробуйте еще раз!";
        }
        return grade + " (" + String.format("%.2f", percentage) + "%)";
    }

    private int getMasteryLevel() {
        float percentage = (float) correctAnswersCount / questions.size() * 100;
        int masteryLevel;
        if (percentage >= 90) {
            masteryLevel = 5;
        } else if (percentage >= 80) {
            masteryLevel = 4;
        } else if (percentage >= 70) {
            masteryLevel = 3;
        } else if (percentage >= 60) {
            masteryLevel = 2;
        } else {
            masteryLevel = 1;
        }
        return masteryLevel;
    }

    private void saveProgressToDatabase(int masteryLevel) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long currentTimeMillis = System.currentTimeMillis();
        try {
            for (Question question : questions) {
                ContentValues values = new ContentValues();
                values.put("word_id", question.getWordId());
                values.put("last_review_date", currentTimeMillis);
                values.put("mastery_level", masteryLevel);

                Cursor cursor = db.rawQuery("SELECT correct_attempts, incorrect_attempts FROM progress WHERE word_id = ?",
                        new String[]{String.valueOf(question.getWordId())});

                int correctAttempts = 0;
                int incorrectAttempts = 0;

                if (cursor != null && cursor.moveToFirst()) {
                    correctAttempts = cursor.getInt(cursor.getColumnIndexOrThrow("correct_attempts"));
                    incorrectAttempts = cursor.getInt(cursor.getColumnIndexOrThrow("incorrect_attempts"));
                    cursor.close();
                }

                if (isCorrectAnswer(question)) {
                    correctAttempts++;
                } else {
                    incorrectAttempts++;
                }
                values.put("correct_attempts", correctAttempts);
                values.put("incorrect_attempts", incorrectAttempts);

                int rowsAffected = db.update("progress", values, "word_id = ?",
                        new String[]{String.valueOf(question.getWordId())});
                if (rowsAffected == 0) {
                    db.insert("progress", null, values);
                }
            }
            Toast.makeText(this, "Progress saved to database!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error saving progress", e);
            Toast.makeText(this, "Error saving progress!", Toast.LENGTH_SHORT).show();
        } finally {
            db.close();
        }
    }

    private boolean isCorrectAnswer(Question question) {
        return question.getCorrectAnswer().equals(getAnswerForQuestion(question));
    }

    private String getAnswerForQuestion(Question question) {
        if (answerButton1.getText().equals(question.getCorrectAnswer())) {
            return answerButton1.getText().toString();
        } else if (answerButton2.getText().equals(question.getCorrectAnswer())) {
            return answerButton2.getText().toString();
        } else if (answerButton3.getText().equals(question.getCorrectAnswer())) {
            return answerButton3.getText().toString();
        } else if (answerButton4.getText().equals(question.getCorrectAnswer())) {
            return answerButton4.getText().toString();
        }
        return "";
    }

    private static class Question {
        private int wordId;
        private String questionText;
        private String wordNative;
        private String correctAnswer;
        private List<String> answers;

        public Question(int wordId, String questionText, String wordNative, String correctAnswer, List<String> answers) {
            this.wordId = wordId;
            this.questionText = questionText;
            this.wordNative = wordNative;
            this.correctAnswer = correctAnswer;
            this.answers = answers;
        }

        public int getWordId() {
            return wordId;
        }

        public String getQuestionText() {
            return questionText;
        }

        public String getWordNative() {
            return wordNative;
        }

        public String getCorrectAnswer() {
            return correctAnswer;
        }

        public List<String> getAnswers() {
            return answers;
        }
    }
}
