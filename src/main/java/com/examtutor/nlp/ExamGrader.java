package com.examtutor.nlp;

import com.examtutor.common.Question;
import com.examtutor.common.QuestionResult;
import opennlp.tools.tokenize.SimpleTokenizer;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ExamGrader {
    private final SimpleTokenizer tokenizer;
    
    public ExamGrader() {
        this.tokenizer = SimpleTokenizer.INSTANCE;
    }
    
    public QuestionResult gradeQuestion(Question question) {
        String type = question.getType();
        
        switch (type.toLowerCase()) {
            case "multiple_choice":
                return gradeMultipleChoice(question);
            case "short_answer":
                return gradeShortAnswer(question);
            case "essay":
                return gradeEssay(question);
            default:
                return new QuestionResult(question.getQuestionText(), 0, "Unknown question type");
        }
    }
    
    private QuestionResult gradeMultipleChoice(Question question) {
        String studentAnswer = question.getStudentAnswer();
        String correctAnswer = question.getCorrectAnswer();
        
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            return new QuestionResult(
                question.getQuestionText(),
                0,
                "No answer provided. Correct answer: " + correctAnswer
            );
        }
        
        boolean isCorrect = studentAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
        double score = isCorrect ? 1.0 : 0.0;
        String feedback = isCorrect 
            ? "Correct!" 
            : "Incorrect. Correct answer: " + correctAnswer;
        
        return new QuestionResult(question.getQuestionText(), score, feedback);
    }
    
    private QuestionResult gradeShortAnswer(Question question) {
        String studentAnswer = question.getStudentAnswer();
        String correctAnswer = question.getCorrectAnswer();
        
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            return new QuestionResult(
                question.getQuestionText(),
                0,
                "No answer provided."
            );
        }
        
        String[] studentTokens = tokenizer.tokenize(studentAnswer.toLowerCase());
        String[] correctTokens = tokenizer.tokenize(correctAnswer.toLowerCase());
        
        Set<String> studentWords = new HashSet<>(Arrays.asList(studentTokens));
        Set<String> correctWords = new HashSet<>(Arrays.asList(correctTokens));
        
        Set<String> intersection = new HashSet<>(studentWords);
        intersection.retainAll(correctWords);
        
        double similarity = correctWords.isEmpty() ? 0 : 
            (double) intersection.size() / correctWords.size();
        
        double score = Math.min(1.0, similarity);
        
        String feedback;
        if (score >= 0.8) {
            feedback = "Excellent! Your answer is correct.";
        } else if (score >= 0.5) {
            feedback = "Good attempt! Your answer is partially correct.";
        } else if (score > 0) {
            feedback = "Your answer needs improvement. Key points missing.";
        } else {
            feedback = "Incorrect. Please review the topic.";
        }
        
        return new QuestionResult(question.getQuestionText(), score, feedback);
    }
    
    private QuestionResult gradeEssay(Question question) {
        String studentAnswer = question.getStudentAnswer();
        String expectedContent = question.getCorrectAnswer();
        
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            return new QuestionResult(
                question.getQuestionText(),
                0,
                "No answer provided."
            );
        }
        
        String[] studentTokens = tokenizer.tokenize(studentAnswer.toLowerCase());
        String[] expectedTokens = tokenizer.tokenize(expectedContent.toLowerCase());
        
        Set<String> studentWords = new HashSet<>(Arrays.asList(studentTokens));
        Set<String> expectedWords = new HashSet<>(Arrays.asList(expectedTokens));
        
        Set<String> intersection = new HashSet<>(studentWords);
        intersection.retainAll(expectedWords);
        
        double contentCoverage = expectedWords.isEmpty() ? 0 : 
            (double) intersection.size() / expectedWords.size();
        
        int wordCount = studentTokens.length;
        int expectedMinWords = 50;
        double lengthScore = Math.min(1.0, (double) wordCount / expectedMinWords);
        
        double score = (contentCoverage * 0.7) + (lengthScore * 0.3);
        score = Math.min(1.0, score);
        
        String feedback;
        if (score >= 0.8) {
            feedback = "Excellent essay! Well-written with good coverage of key concepts.";
        } else if (score >= 0.6) {
            feedback = "Good essay, but could include more key concepts or details.";
        } else if (score >= 0.4) {
            feedback = "Fair attempt. Consider expanding your answer with more relevant content.";
        } else {
            feedback = "Needs significant improvement. Review the topic and provide more detailed analysis.";
        }
        
        return new QuestionResult(question.getQuestionText(), score, feedback);
    }
}
