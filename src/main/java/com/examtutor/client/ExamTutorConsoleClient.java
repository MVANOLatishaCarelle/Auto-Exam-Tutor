package com.examtutor.client;

import com.examtutor.common.*;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ExamTutorConsoleClient {
    private ExamTutorService service;
    private Scanner scanner;
    
    public ExamTutorConsoleClient() {
        this.scanner = new Scanner(System.in);
    }
    
    private void connectToServer() {
        try {
            System.out.println("Connecting to Exam Tutor Server...");
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            service = (ExamTutorService) registry.lookup("ExamTutorService");
            System.out.println("✓ Connected successfully!\n");
        } catch (Exception e) {
            System.err.println("ERROR: Could not connect to server!");
            System.err.println("Make sure the server is running.");
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
    
    public void run() {
        connectToServer();
        
        System.out.println("╔═══════════════════════════════════════════════════╗");
        System.out.println("║    EXAM TUTOR SYSTEM - RMI Client Console        ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        System.out.println();
        
        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Take Sample Exam");
            System.out.println("2. Ask Virtual Tutor");
            System.out.println("3. Exit");
            System.out.print("\nChoose an option (1-3): ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    takeSampleExam();
                    break;
                case "2":
                    askVirtualTutor();
                    break;
                case "3":
                    System.out.println("\nThank you for using Exam Tutor System!");
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1, 2, or 3.");
            }
        }
    }
    
    private void takeSampleExam() {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║              SAMPLE EXAM                          ║");
        System.out.println("╚═══════════════════════════════════════════════════╝\n");
        
        System.out.print("Enter your name: ");
        String studentName = scanner.nextLine().trim();
        
        if (studentName.isEmpty()) {
            System.out.println("Name cannot be empty!");
            return;
        }
        
        List<Question> questions = new ArrayList<>();
        
        System.out.println("\n--- Question 1: Multiple Choice ---");
        System.out.println("What is the capital of France?");
        System.out.println("A) London");
        System.out.println("B) Paris");
        System.out.println("C) Berlin");
        System.out.println("D) Madrid");
        System.out.print("Your answer: ");
        String answer1 = scanner.nextLine().trim().toUpperCase();
        Question q1 = new Question(
            "multiple_choice",
            "What is the capital of France?",
            new String[]{"A) London", "B) Paris", "C) Berlin", "D) Madrid"},
            "B"
        );
        q1.setStudentAnswer(answer1);
        questions.add(q1);
        
        System.out.println("\n--- Question 2: Short Answer ---");
        System.out.println("What is the process by which plants make their food?");
        System.out.print("Your answer: ");
        String answer2 = scanner.nextLine().trim();
        Question q2 = new Question(
            "short_answer",
            "What is the process by which plants make their food?",
            null,
            "photosynthesis using sunlight water and carbon dioxide"
        );
        q2.setStudentAnswer(answer2);
        questions.add(q2);
        
        System.out.println("\n--- Question 3: Essay ---");
        System.out.println("Explain the importance of education in society.");
        System.out.println("(Write your essay, type END on a new line when done)");
        StringBuilder essayBuilder = new StringBuilder();
        while (true) {
            String line = scanner.nextLine();
            if (line.trim().equalsIgnoreCase("END")) {
                break;
            }
            essayBuilder.append(line).append(" ");
        }
        Question q3 = new Question(
            "essay",
            "Explain the importance of education in society.",
            null,
            "education development knowledge skills society progress economy literacy critical thinking opportunities equality future generations learning teaching schools universities"
        );
        q3.setStudentAnswer(essayBuilder.toString().trim());
        questions.add(q3);
        
        submitExam(new Exam(studentName, questions));
    }
    
    private void submitExam(Exam exam) {
        try {
            System.out.println("\n⏳ Submitting exam for grading...");
            ExamResult result = service.submitExam(exam);
            
            System.out.println("\n╔═══════════════════════════════════════════════════╗");
            System.out.println("║              EXAM RESULTS                         ║");
            System.out.println("╚═══════════════════════════════════════════════════╝");
            System.out.println("\nStudent: " + result.getStudentName());
            System.out.println(String.format("Total Score: %.2f%%", result.getTotalScore()));
            System.out.println("\n--- Detailed Results ---");
            
            int questionNum = 1;
            for (QuestionResult qr : result.getQuestionResults()) {
                System.out.println("\nQuestion " + questionNum++ + ":");
                System.out.println(qr.getQuestionText());
                System.out.println(String.format("Score: %.0f%%", qr.getScore() * 100));
                System.out.println("Feedback: " + qr.getFeedback());
            }
            
            System.out.println("\n" + "=".repeat(55));
            
        } catch (Exception e) {
            System.err.println("ERROR submitting exam: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void askVirtualTutor() {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║            VIRTUAL TUTOR                          ║");
        System.out.println("╚═══════════════════════════════════════════════════╝\n");
        
        System.out.println("Ask any educational question (or type 'back' to return):");
        System.out.print("> ");
        String question = scanner.nextLine().trim();
        
        if (question.isEmpty()) {
            System.out.println("Question cannot be empty!");
            return;
        }
        
        if (question.equalsIgnoreCase("back")) {
            return;
        }
        
        try {
            System.out.println("\n⏳ Asking virtual tutor...");
            String response = service.askTutor(question);
            
            System.out.println("\n--- Tutor's Response ---");
            System.out.println(response);
            System.out.println("\n" + "=".repeat(55));
            
        } catch (Exception e) {
            System.err.println("ERROR asking tutor: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        ExamTutorConsoleClient client = new ExamTutorConsoleClient();
        client.run();
    }
}
