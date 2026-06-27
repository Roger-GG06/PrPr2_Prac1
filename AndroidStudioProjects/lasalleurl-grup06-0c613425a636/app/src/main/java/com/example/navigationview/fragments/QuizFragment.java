package com.example.navigationview.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.navigationview.R;
import com.example.navigationview.models.QuizQuestion;
import com.example.navigationview.parsers.QuizQuestionsParser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizFragment extends Fragment {

    private static final String TYPE_A = "A";
    private static final int TOTAL_QUESTIONS = 10;
    private static final long ANSWER_FEEDBACK_DELAY_MS = 1200L;
    private static final long RESULT_REDIRECT_DELAY_MS = 3000L;

    private static int lastScore = -1;

    private LinearLayout layoutQuizStart;
    private LinearLayout layoutQuizQuestion;
    private LinearLayout layoutQuizResult;
    private LinearLayout layoutEpisodeInfo;
    private TextView tvLastResult;
    private TextView tvQuizProgress;
    private TextView tvQuizPrompt;
    private TextView tvEpisodeTitle;
    private TextView tvQuizResultScore;
    private TextView tvQuizResultOutOf;
    private ImageView ivQuizCharacter;
    private Button btnStartQuiz;
    private Button btnPlayAgain;
    private Button[] optionButtons;

    private final List<QuizQuestion> allQuestions = new ArrayList<>();
    private final QuizQuestionsParser quizQuestionsParser = new QuizQuestionsParser();

    private int currentQuestionIndex = 0;
    private int correctAnswers = 0;
    private boolean answerLocked = false;

    private final Runnable autoBackToStartRunnable = this::showStartScreen;
    private final Runnable autoAdvanceToNextRunnable = this::moveToNextQuestion;

    public QuizFragment() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz, container, false);

        bindViews(view);
        loadQuestionsFromJson();
        setupListeners();
        showStartScreen();

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (layoutQuizResult != null) {
            layoutQuizResult.removeCallbacks(autoBackToStartRunnable);
        }
        if (layoutQuizQuestion != null) {
            layoutQuizQuestion.removeCallbacks(autoAdvanceToNextRunnable);
        }
    }

    private void bindViews(View view) {
        layoutQuizStart = view.findViewById(R.id.layoutQuizStart);
        layoutQuizQuestion = view.findViewById(R.id.layoutQuizQuestion);
        layoutQuizResult = view.findViewById(R.id.layoutQuizResult);
        layoutEpisodeInfo = view.findViewById(R.id.layoutEpisodeInfo);

        tvLastResult = view.findViewById(R.id.tvLastResult);
        tvQuizProgress = view.findViewById(R.id.tvQuizProgress);
        tvQuizPrompt = view.findViewById(R.id.tvQuizPrompt);
        tvEpisodeTitle = view.findViewById(R.id.tvEpisodeTitle);
        tvQuizResultScore = view.findViewById(R.id.tvQuizResultScore);
        tvQuizResultOutOf = view.findViewById(R.id.tvQuizResultOutOf);

        ivQuizCharacter = view.findViewById(R.id.ivQuizCharacter);

        btnStartQuiz = view.findViewById(R.id.btnStartQuiz);
        btnPlayAgain = view.findViewById(R.id.btnPlayAgain);

        optionButtons = new Button[]{
                view.findViewById(R.id.btnOption1),
                view.findViewById(R.id.btnOption2),
                view.findViewById(R.id.btnOption3),
                view.findViewById(R.id.btnOption4)
        };
    }

    private void setupListeners() {
        btnStartQuiz.setOnClickListener(v -> startQuiz());
        btnPlayAgain.setOnClickListener(v -> showStartScreen());

        for (int i = 0; i < optionButtons.length; i++) {
            final int selectedIndex = i;
            optionButtons[i].setOnClickListener(v -> evaluateAnswer(selectedIndex));
        }
    }

    private void loadQuestionsFromJson() {
        allQuestions.clear();

        try {
            allQuestions.addAll(quizQuestionsParser.loadFromAssets(requireContext()));
        } catch (IOException e) {
            Toast.makeText(requireContext(), R.string.quiz_load_error, Toast.LENGTH_LONG).show();
        }
    }

    private void startQuiz() {
        if (allQuestions.size() < TOTAL_QUESTIONS) {
            Toast.makeText(requireContext(), R.string.quiz_not_enough_questions, Toast.LENGTH_LONG).show();
            return;
        }

        layoutQuizResult.removeCallbacks(autoBackToStartRunnable);

        Collections.shuffle(allQuestions);
        for (QuizQuestion question : allQuestions) {
            Collections.shuffle(question.getOptions());
        }

        currentQuestionIndex = 0;
        correctAnswers = 0;

        layoutQuizStart.setVisibility(View.GONE);
        layoutQuizResult.setVisibility(View.GONE);
        layoutQuizQuestion.setVisibility(View.VISIBLE);

        showCurrentQuestion();
    }

    private void showCurrentQuestion() {
        answerLocked = false;
        layoutQuizQuestion.removeCallbacks(autoAdvanceToNextRunnable);

        QuizQuestion question = allQuestions.get(currentQuestionIndex);
        tvQuizProgress.setText(getString(R.string.quiz_progress_format, currentQuestionIndex + 1, TOTAL_QUESTIONS));
        tvQuizPrompt.setText(question.getPrompt());

        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setEnabled(true);
            optionButtons[i].setClickable(true);
            optionButtons[i].setFocusable(true);
            optionButtons[i].setBackgroundResource(R.drawable.quiz_option_default);
            optionButtons[i].setText(question.getOptions().get(i));
        }

        if (TYPE_A.equalsIgnoreCase(question.getType())) {
            ivQuizCharacter.setVisibility(View.VISIBLE);
            layoutEpisodeInfo.setVisibility(View.GONE);
            Glide.with(this)
                    .load(question.getImageUrl())
                    .into(ivQuizCharacter);
        } else {
            ivQuizCharacter.setVisibility(View.GONE);
            layoutEpisodeInfo.setVisibility(View.VISIBLE);
            tvEpisodeTitle.setText(question.getEpisodeTitle());
        }
    }

    private void evaluateAnswer(int selectedIndex) {
        if (answerLocked) {
            return;
        }
        answerLocked = true;

        QuizQuestion question = allQuestions.get(currentQuestionIndex);
        int correctIndex = question.getOptions().indexOf(question.getCorrectOption());
        boolean isCorrect = selectedIndex == correctIndex;

        if (isCorrect) {
            correctAnswers++;
        }

        for (Button optionButton : optionButtons) {
            optionButton.setClickable(false);
            optionButton.setFocusable(false);
        }

        applyAnswerColors(selectedIndex, correctIndex);

        if (isCorrect) {
            Toast.makeText(requireContext(), R.string.quiz_feedback_correct, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), R.string.quiz_feedback_wrong, Toast.LENGTH_SHORT).show();
        }

        layoutQuizQuestion.postDelayed(autoAdvanceToNextRunnable, ANSWER_FEEDBACK_DELAY_MS);
    }

    private void applyAnswerColors(int selectedIndex, int correctIndex) {
        if (correctIndex < 0 || correctIndex >= optionButtons.length) {
            return;
        }

        if (selectedIndex == correctIndex) {
            optionButtons[selectedIndex].setBackgroundResource(R.drawable.quiz_option_correct);
            return;
        }

        optionButtons[selectedIndex].setBackgroundResource(R.drawable.quiz_option_wrong);
        optionButtons[correctIndex].setBackgroundResource(R.drawable.quiz_option_correct);
    }

    private void moveToNextQuestion() {
        currentQuestionIndex++;
        if (currentQuestionIndex >= TOTAL_QUESTIONS) {
            showResultScreen();
            return;
        }
        showCurrentQuestion();
    }

    private void showResultScreen() {
        lastScore = correctAnswers;
        layoutQuizQuestion.removeCallbacks(autoAdvanceToNextRunnable);

        layoutQuizQuestion.setVisibility(View.GONE);
        layoutQuizStart.setVisibility(View.GONE);
        layoutQuizResult.setVisibility(View.VISIBLE);

        tvQuizResultScore.setText(String.valueOf(correctAnswers));
        tvQuizResultOutOf.setText(getString(R.string.quiz_result_out_of, TOTAL_QUESTIONS));

        layoutQuizResult.removeCallbacks(autoBackToStartRunnable);
        layoutQuizResult.postDelayed(autoBackToStartRunnable, RESULT_REDIRECT_DELAY_MS);
    }

    private void showStartScreen() {
        layoutQuizResult.removeCallbacks(autoBackToStartRunnable);
        layoutQuizQuestion.setVisibility(View.GONE);
        layoutQuizResult.setVisibility(View.GONE);
        layoutQuizStart.setVisibility(View.VISIBLE);
        refreshLastResult();
    }

    private void refreshLastResult() {
        if (lastScore >= 0) {
            tvLastResult.setText(getString(R.string.quiz_last_result_value, lastScore, TOTAL_QUESTIONS));
        } else {
            tvLastResult.setText(R.string.quiz_no_last_result);
        }
    }
}
