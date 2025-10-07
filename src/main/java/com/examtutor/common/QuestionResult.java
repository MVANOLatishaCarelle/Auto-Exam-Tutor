package com.examtutor.common;

import java.io.Serializable;

public class QuestionResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String questionText;
    private double score;
    private String feedback;
    
    public QuestionResult(String questionText, double score, String feedback) {
        this.questionText = questionText;
        this.score = score;
        this.feedback = feedback;
    }
    
    public String getQuestionText() {
        return questionText;
    }
    
    public double getScore() {
        return score;
    }
    
    public String getFeedback() {
        return feedback;
    }
}
