package com.example.photosynthesisapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuizActivity extends AppCompatActivity {

    private AppDatabase db;
    private QuestionDao questionDao;
    private List<Question> allQuestions;

    // Game State Variables
    private int currentQuestionIndex = 0;
    private int score = 0;

    // UI Elements
    private TextView textQuestion;
    private Button btnOptionA, btnOptionB, btnOptionC, btnOptionD;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // 1. Link XML UI elements to Java
        textQuestion = findViewById(R.id.text_question);
        btnOptionA = findViewById(R.id.btn_option_a);
        btnOptionB = findViewById(R.id.btn_option_b);
        btnOptionC = findViewById(R.id.btn_option_c);
        btnOptionD = findViewById(R.id.btn_option_d);

        // 2. Build the Database connection
        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "junior-botanist-db").build();
        questionDao = db.questionDao();

        // 3. Fetch data on a Background Thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                // Seed data if the database is empty
                if (questionDao.getAllQuestions().isEmpty()) {
                    questionDao.insertQuestion(new Question("What gas do plants absorb from the air?", "Oxygen", "Carbon Dioxide", "Nitrogen", "Hydrogen", "B"));
                    questionDao.insertQuestion(new Question("Which part of the plant absorbs water?", "Leaves", "Stem", "Roots", "Flowers", "C"));
                }

                // Grab all questions from the database
                allQuestions = questionDao.getAllQuestions();

                // 4. Push the data to the UI on the Main Thread!
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (allQuestions != null && !allQuestions.isEmpty()) {
                            loadQuestionIntoUI();
                        } else {
                            textQuestion.setText("Error loading questions!");
                        }
                    }
                });
            }
        });

        // 5. Setup the Button Click Listeners
        btnOptionA.setOnClickListener(v -> checkAnswer("A"));
        btnOptionB.setOnClickListener(v -> checkAnswer("B"));
        btnOptionC.setOnClickListener(v -> checkAnswer("C"));
        btnOptionD.setOnClickListener(v -> checkAnswer("D"));
    }

    // Method to display the current question
    private void loadQuestionIntoUI() {
        Question currentQ = allQuestions.get(currentQuestionIndex);

        textQuestion.setText(currentQ.questionText);
        btnOptionA.setText("A: " + currentQ.optionA);
        btnOptionB.setText("B: " + currentQ.optionB);
        btnOptionC.setText("C: " + currentQ.optionC);
        btnOptionD.setText("D: " + currentQ.optionD);
    }

    // Method to check if they got it right and load the next one
    private void checkAnswer(String selectedOption) {
        Question currentQ = allQuestions.get(currentQuestionIndex);

        if (selectedOption.equals(currentQ.correctAnswer)) {
            score++;
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Wrong! It was " + currentQ.correctAnswer, Toast.LENGTH_SHORT).show();
        }

        // Move to the next question
        currentQuestionIndex++;

        if (currentQuestionIndex < allQuestions.size()) {
            loadQuestionIntoUI(); // Load the next one
        } else {
            // Quiz is over! Lock the buttons and show the score.
            textQuestion.setText("Quiz Finished!\nYour Score: " + score + " / " + allQuestions.size());
            btnOptionA.setEnabled(false);
            btnOptionB.setEnabled(false);
            btnOptionC.setEnabled(false);
            btnOptionD.setEnabled(false);
        }
    }
}