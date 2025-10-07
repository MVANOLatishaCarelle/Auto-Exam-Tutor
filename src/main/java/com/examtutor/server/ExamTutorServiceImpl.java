package com.examtutor.server;

import com.examtutor.ai.GeminiService;
import com.examtutor.common.*;
import com.examtutor.nlp.ExamGrader;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class ExamTutorServiceImpl extends UnicastRemoteObject implements ExamTutorService {
    private final ExamGrader examGrader;
    private final GeminiService geminiService;
    
    public ExamTutorServiceImpl(String geminiApiKey) throws RemoteException {
        super();
        this.examGrader = new ExamGrader();
        this.geminiService = new GeminiService(geminiApiKey);
    }
    
    @Override
    public ExamResult submitExam(Exam exam) throws RemoteException {
        System.out.println("Grading exam for student: " + exam.getStudentName());
        
        List<QuestionResult> results = new ArrayList<>();
        double totalScore = 0;
        
        for (Question question : exam.getQuestions()) {
            QuestionResult result = examGrader.gradeQuestion(question);
            results.add(result);
            totalScore += result.getScore();
        }
        
        int totalQuestions = exam.getQuestions().size();
        double percentageScore = totalQuestions > 0 ? (totalScore / totalQuestions) * 100 : 0;
        
        System.out.println("Exam graded. Score: " + String.format("%.2f", percentageScore) + "%");
        
        return new ExamResult(exam.getStudentName(), percentageScore, results);
    }
    
    @Override
    public String askTutor(String question) throws RemoteException {
        System.out.println("Virtual tutor received question: " + question);
        
        String prompt = "You are a helpful educational tutor. Please answer the following student question in a clear and educational manner:\n\n" + question;
        
        String response = geminiService.askQuestion(prompt);
        
        System.out.println("Virtual tutor responded");
        return response;
    }
}
