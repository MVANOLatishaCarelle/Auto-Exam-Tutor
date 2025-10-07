package com.examtutor.common;

import java.io.Serializable;
import java.util.List;

public class Exam implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String studentName;
    private List<Question> questions;
    
    public Exam(String studentName, List<Question> questions) {
        this.studentName = studentName;
        this.questions = questions;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public List<Question> getQuestions() {
        return questions;
    }
}
