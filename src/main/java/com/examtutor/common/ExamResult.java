package com.examtutor.common;

import java.io.Serializable;
import java.util.List;

public class ExamResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String studentName;
    private double totalScore;
    private List<QuestionResult> questionResults;
    
    public ExamResult(String studentName, double totalScore, List<QuestionResult> questionResults) {
        this.studentName = studentName;
        this.totalScore = totalScore;
        this.questionResults = questionResults;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public double getTotalScore() {
        return totalScore;
    }
    
    public List<QuestionResult> getQuestionResults() {
        return questionResults;
    }
}
