package com.examtutor.client;

import com.examtutor.common.*;

import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;

public class ExamTutorClient extends JFrame {
    private ExamTutorService service;
    private JTextField studentNameField;
    private JTextArea outputArea;
    
    public ExamTutorClient() {
        setTitle("Exam Tutor System - RMI Client");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        initializeComponents();
        connectToServer();
    }
    
    private void initializeComponents() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Student Name:"));
        studentNameField = new JTextField(20);
        topPanel.add(studentNameField);
        
        add(topPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        
        JPanel examPanel = createExamPanel();
        JPanel tutorPanel = createTutorPanel();
        
        centerPanel.add(examPanel);
        centerPanel.add(tutorPanel);
        
        add(centerPanel, BorderLayout.CENTER);
        
        outputArea = new JTextArea(8, 60);
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Results"));
        
        add(scrollPane, BorderLayout.SOUTH);
    }
    
    private JPanel createExamPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Submit Exam"));
        
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        
        JButton sampleExamBtn = new JButton("Take Sample Exam");
        JButton customExamBtn = new JButton("Create Custom Exam");
        
        sampleExamBtn.addActionListener(e -> takeSampleExam());
        customExamBtn.addActionListener(e -> createCustomExam());
        
        buttonPanel.add(sampleExamBtn);
        buttonPanel.add(customExamBtn);
        buttonPanel.add(new JLabel(""));
        
        JTextArea examInfo = new JTextArea(
            "The exam system supports:\n\n" +
            "• Multiple Choice Questions\n" +
            "• Short Answer Questions\n" +
            "• Essay Questions\n\n" +
            "Click 'Take Sample Exam' to try\na pre-configured exam with\ndifferent question types."
        );
        examInfo.setEditable(false);
        examInfo.setBackground(panel.getBackground());
        examInfo.setLineWrap(true);
        examInfo.setWrapStyleWord(true);
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(examInfo, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTutorPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Virtual Tutor"));
        
        JTextArea questionArea = new JTextArea(5, 30);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(questionArea);
        
        JButton askBtn = new JButton("Ask Virtual Tutor");
        askBtn.addActionListener(e -> {
            String question = questionArea.getText().trim();
            if (question.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a question!");
                return;
            }
            askTutor(question);
            questionArea.setText("");
        });
        
        JTextArea tutorInfo = new JTextArea(
            "Ask the AI-powered virtual tutor\nany educational question!\n\n" +
            "Example questions:\n" +
            "• What is photosynthesis?\n" +
            "• Explain Newton's laws\n" +
            "• How does cellular\n  respiration work?"
        );
        tutorInfo.setEditable(false);
        tutorInfo.setBackground(panel.getBackground());
        
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(new JLabel("Your Question:"), BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(askBtn, BorderLayout.SOUTH);
        
        panel.add(centerPanel, BorderLayout.NORTH);
        panel.add(tutorInfo, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void connectToServer() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            service = (ExamTutorService) registry.lookup("ExamTutorService");
            outputArea.setText("✓ Connected to Exam Tutor Server successfully!\n");
        } catch (Exception e) {
            outputArea.setText("ERROR: Could not connect to server!\n" + 
                             "Make sure the server is running.\n" +
                             "Error: " + e.getMessage() + "\n");
        }
    }
    
    private void takeSampleExam() {
        String studentName = studentNameField.getText().trim();
        if (studentName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your name first!");
            return;
        }
        
        List<Question> questions = new ArrayList<>();
        
        Question q1 = new Question(
            "multiple_choice",
            "What is the capital of France?",
            new String[]{"A) London", "B) Paris", "C) Berlin", "D) Madrid"},
            "B"
        );
        String answer1 = JOptionPane.showInputDialog(
            this,
            q1.getQuestionText() + "\n" +
            String.join("\n", q1.getOptions()),
            "Question 1",
            JOptionPane.QUESTION_MESSAGE
        );
        if (answer1 != null) q1.setStudentAnswer(answer1.trim());
        questions.add(q1);
        
        Question q2 = new Question(
            "short_answer",
            "What is the process by which plants make their food?",
            null,
            "photosynthesis using sunlight water and carbon dioxide"
        );
        String answer2 = JOptionPane.showInputDialog(
            this,
            q2.getQuestionText(),
            "Question 2",
            JOptionPane.QUESTION_MESSAGE
        );
        if (answer2 != null) q2.setStudentAnswer(answer2.trim());
        questions.add(q2);
        
        Question q3 = new Question(
            "essay",
            "Explain the importance of education in society.",
            null,
            "education development knowledge skills society progress economy literacy critical thinking opportunities equality future generations learning teaching schools universities"
        );
        JTextArea essayArea = new JTextArea(8, 40);
        essayArea.setLineWrap(true);
        essayArea.setWrapStyleWord(true);
        int result = JOptionPane.showConfirmDialog(
            this,
            new JScrollPane(essayArea),
            "Question 3 (Essay): " + q3.getQuestionText(),
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            q3.setStudentAnswer(essayArea.getText().trim());
        }
        questions.add(q3);
        
        submitExam(new Exam(studentName, questions));
    }
    
    private void createCustomExam() {
        JOptionPane.showMessageDialog(
            this,
            "Custom exam creation is available!\n\n" +
            "For now, please use the Sample Exam to see\n" +
            "how the system works with different question types.",
            "Custom Exam",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    private void submitExam(Exam exam) {
        if (service == null) {
            outputArea.setText("ERROR: Not connected to server!\n");
            return;
        }
        
        try {
            outputArea.setText("Submitting exam for grading...\n");
            ExamResult result = service.submitExam(exam);
            
            StringBuilder output = new StringBuilder();
            output.append("═══════════════════════════════════════════\n");
            output.append("EXAM RESULTS FOR: ").append(result.getStudentName()).append("\n");
            output.append("═══════════════════════════════════════════\n\n");
            output.append(String.format("TOTAL SCORE: %.2f%%\n\n", result.getTotalScore()));
            
            int questionNum = 1;
            for (QuestionResult qr : result.getQuestionResults()) {
                output.append("Question ").append(questionNum++).append(":\n");
                output.append(qr.getQuestionText()).append("\n");
                output.append(String.format("Score: %.0f%%\n", qr.getScore() * 100));
                output.append("Feedback: ").append(qr.getFeedback()).append("\n\n");
            }
            
            outputArea.setText(output.toString());
            
        } catch (Exception e) {
            outputArea.setText("ERROR submitting exam: " + e.getMessage() + "\n");
            e.printStackTrace();
        }
    }
    
    private void askTutor(String question) {
        if (service == null) {
            outputArea.setText("ERROR: Not connected to server!\n");
            return;
        }
        
        try {
            outputArea.setText("Asking virtual tutor...\n");
            String response = service.askTutor(question);
            
            StringBuilder output = new StringBuilder();
            output.append("═══════════════════════════════════════════\n");
            output.append("VIRTUAL TUTOR RESPONSE\n");
            output.append("═══════════════════════════════════════════\n\n");
            output.append("Your Question:\n").append(question).append("\n\n");
            output.append("Tutor's Answer:\n").append(response).append("\n");
            
            outputArea.setText(output.toString());
            
        } catch (Exception e) {
            outputArea.setText("ERROR asking tutor: " + e.getMessage() + "\n");
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ExamTutorClient client = new ExamTutorClient();
            client.setVisible(true);
        });
    }
}
