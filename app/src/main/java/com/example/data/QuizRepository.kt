package com.example.data

import com.example.model.BankQuizQuestion
import com.example.model.QuizCategory

/**
 * Repository for HarmoniPedia's 20-question curated quiz bank (Teori, Chord Family, Harmoni, & Audio Ear Training).
 */
object QuizRepository {

    val allQuestions: List<BankQuizQuestion>
        get() = QuizDatabase.questions

    fun getQuestions(category: QuizCategory? = null): List<BankQuizQuestion> {
        return if (category == null) {
            allQuestions
        } else {
            allQuestions.filter { it.category == category }
        }
    }

    fun getQuestionByNumber(number: Int): BankQuizQuestion? {
        return allQuestions.firstOrNull { it.number == number }
    }
}
