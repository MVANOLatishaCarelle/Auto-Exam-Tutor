package com.examtutor.common;

import java.io.Serializable;

public class Question implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String type;
    private String questionText;
    private String[] options;
    private String studentAnswer;
    private String correctAnswer;
    
    public Question(String type, String questionText, String[] options, String correctAnswer) {
        this.type = type;
        this.questionText = questionText;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }
    
    public String getType() {
        return type;
    }
    
    public String getQuestionText() {
        return questionText;
    }
    
    public String[] getOptions() {
        return options;
    }
    
    public String getStudentAnswer() {
        return studentAnswer;
    }
    
    public void setStudentAnswer(String studentAnswer) {
        this.studentAnswer = studentAnswer;
    }
    
    public String getCorrectAnswer() {
        return correctAnswer;
    }
}
