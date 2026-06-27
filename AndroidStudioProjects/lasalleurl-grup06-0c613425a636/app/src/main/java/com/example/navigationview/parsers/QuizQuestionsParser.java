package com.example.navigationview.parsers;

import android.content.Context;

import com.example.navigationview.models.QuizQuestion;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizQuestionsParser {
    private static final String QUIZ_ASSET_FILE = "quiz_questions.json";

    private final Gson gson;

    public QuizQuestionsParser() {
        this.gson = new Gson();
    }

    public List<QuizQuestion> loadFromAssets(Context context) throws IOException {
        try (InputStream inputStream = context.getAssets().open(QUIZ_ASSET_FILE);
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {
            StringBuilder jsonBuilder = new StringBuilder();
            String line;

            while ((line = bufferedReader.readLine()) != null) {
                jsonBuilder.append(line);
            }

            QuizQuestionFile quizQuestionFile = gson.fromJson(jsonBuilder.toString(), QuizQuestionFile.class);
            if (quizQuestionFile == null || quizQuestionFile.questions == null) {
                return Collections.emptyList();
            }
            return new ArrayList<>(quizQuestionFile.questions);
        }
    }

    private static class QuizQuestionFile {
        List<QuizQuestion> questions;
    }
}
