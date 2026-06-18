package com.example.photosynthesisapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface QuestionDao {

    // Insert a single question into the database
    @Insert
    void insertQuestion(Question question);

    // Insert a whole list of questions at once (perfect for initial setup)
    @Insert
    void insertAll(List<Question> questions);

    // Grab all questions to populate your quiz UI
    @Query("SELECT * FROM quiz_questions")
    List<Question> getAllQuestions();

    // Optional: Nuke the table if you need to reset the quiz
    @Query("DELETE FROM quiz_questions")
    void deleteAll();
}