package com.examtutor.client;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;

import com.examtutor.common.*;

public class ExamTutorClient extends JFrame {
    private ExamTutorService service;
    private JTextField studentNameField;
    private JTextArea examResultsArea;
    private JTextArea tutorResponseArea;

    public ExamTutorClient() {
        setTitle("Exam Tutor System");
        setSize(900, 650);
        setLocationRelativeTo(null); // center window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(245, 245, 245));
        setLayout(new BorderLayout());

        initializeComponents();
        connectToServer();
    }

    private void initializeComponents() {
        // ===== Student name panel at top =====
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(220, 220, 250));
        topPanel.setBorder(new MatteBorder(0, 0, 2, 0, Color.GRAY));

        JLabel nameLabel = new JLabel("Student Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        studentNameField = new JTextField(25);
        studentNameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        topPanel.add(nameLabel);
        topPanel.add(studentNameField);

        add(topPanel, BorderLayout.NORTH);

        // ===== Tabbed pane =====
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Exam", createExamPanel());
        tabbedPane.addTab("Virtual Tutor", createTutorPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ===== Exam Panel =====
    private JPanel createExamPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(240, 255, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Buttons & instructions at top
        JPanel topSection = new JPanel(new GridLayout(1, 2, 10, 10));
        topSection.setOpaque(false);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        buttonPanel.setOpaque(false);

        JButton sampleExamBtn = new JButton("Take Sample Exam");
        JButton customExamBtn = new JButton("Create Custom Exam");

        sampleExamBtn.setBackground(new Color(100, 149, 237));
        sampleExamBtn.setForeground(Color.WHITE);
        sampleExamBtn.setFocusPainted(false);
        sampleExamBtn.addActionListener(e -> takeSampleExam());

        customExamBtn.setBackground(new Color(60, 179, 113));
        customExamBtn.setForeground(Color.WHITE);
        customExamBtn.setFocusPainted(false);
        customExamBtn.addActionListener(e -> createCustomExam());

        buttonPanel.add(sampleExamBtn);
        buttonPanel.add(customExamBtn);

        JTextArea examInfo = new JTextArea(
                "The exam system supports:\n\n" +
                        "• Multiple Choice Questions\n" +
                        "• Short Answer Questions\n" +
                        "• Essay Questions\n\n" +
                        "Click 'Take Sample Exam' to try a pre-configured exam."
        );
        examInfo.setEditable(false);
        examInfo.setBackground(panel.getBackground());
        examInfo.setLineWrap(true);
        examInfo.setWrapStyleWord(true);
        examInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        topSection.add(buttonPanel);
        topSection.add(examInfo);

        panel.add(topSection, BorderLayout.NORTH);

        // Exam results area at bottom
        examResultsArea = new JTextArea(12, 60);
        examResultsArea.setEditable(false);
        examResultsArea.setLineWrap(true);
        examResultsArea.setWrapStyleWord(true);
        examResultsArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        examResultsArea.setBackground(new Color(245, 255, 250));

        JScrollPane examScrollPane = new JScrollPane(examResultsArea);
        examScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GREEN.darker(), 1),
                "Exam Results",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                Color.GREEN.darker()
        ));

        panel.add(examScrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ===== Virtual Tutor Panel =====
    private JPanel createTutorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(255, 245, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea questionArea = new JTextArea(5, 30);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane questionScroll = new JScrollPane(questionArea);

        JButton askBtn = new JButton("Ask Virtual Tutor");
        askBtn.setBackground(new Color(255, 140, 0));
        askBtn.setForeground(Color.WHITE);
        askBtn.setFocusPainted(false);
        askBtn.addActionListener(e -> {
            String question = questionArea.getText().trim();
            if (question.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a question!");
                return;
            }
            askTutor(question);
            questionArea.setText("");
        });

        tutorResponseArea = new JTextArea(15, 40);
        tutorResponseArea.setEditable(false);
        tutorResponseArea.setLineWrap(true);
        tutorResponseArea.setWrapStyleWord(true);
        tutorResponseArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tutorResponseArea.setBackground(new Color(255, 250, 205)); // light yellow
        tutorResponseArea.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.ORANGE.darker(), 1),
                "Tutor Response",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                Color.ORANGE.darker()
        ));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(new JLabel("Your Question:"), BorderLayout.NORTH);
        topPanel.add(questionScroll, BorderLayout.CENTER);
        topPanel.add(askBtn, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(tutorResponseArea), BorderLayout.CENTER);

        return panel;
    }

    // ===== Server connection =====
    private void connectToServer() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            service = (ExamTutorService) registry.lookup("ExamTutorService");
            examResultsArea.setText("✓ Connected to Exam Tutor Server successfully!\n");
        } catch (Exception e) {
            examResultsArea.setText("ERROR: Could not connect to server!\n" +
                    "Make sure the server is running.\n" +
                    "Error: " + e.getMessage() + "\n");
        }
    }

    // ===== Ask Tutor =====
    private void askTutor(String question) {
        if (service == null) {
            tutorResponseArea.setText("ERROR: Not connected to server!\n");
            return;
        }
        try {
            tutorResponseArea.setText("Asking virtual tutor...\n");
            String response = service.askTutor(question);

            StringBuilder output = new StringBuilder();
            output.append("Your Question:\n").append(question).append("\n\n");
            output.append("Tutor's Answer:\n").append(response).append("\n");

            tutorResponseArea.setText(output.toString());

        } catch (Exception e) {
            tutorResponseArea.setText("ERROR asking tutor: " + e.getMessage() + "\n");
            e.printStackTrace();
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
    
    private void submitExam(Exam exam) {
        if (service == null) {
            examResultsArea.setText("ERROR: Not connected to server!\n");
            return;
        }
        
        try {
            examResultsArea.setText("Submitting exam for grading...\n");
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
            
            examResultsArea.setText(output.toString());
            
        } catch (Exception e) {
            examResultsArea.setText("ERROR submitting exam: " + e.getMessage() + "\n");
            e.printStackTrace();
        }
    }

    private void createCustomExam() {
        JDialog dialog = new JDialog(this, "Create Custom Exam", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(6, 1, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Question text
        JTextArea questionArea = new JTextArea(3, 40);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        JScrollPane questionScroll = new JScrollPane(questionArea);
        inputPanel.add(new JLabel("Question Text:"));
        inputPanel.add(questionScroll);

        // Question type
        String[] types = {"multiple_choice", "short_answer", "essay"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        inputPanel.add(new JLabel("Question Type:"));
        inputPanel.add(typeCombo);

        // Multiple choice options (optional)
        JTextField optionsField = new JTextField();
        inputPanel.add(new JLabel("Options (comma separated, only for multiple choice):"));
        inputPanel.add(optionsField);

        // Correct answer
        JTextField answerField = new JTextField();
        inputPanel.add(new JLabel("Correct Answer:"));
        inputPanel.add(answerField);

        dialog.add(inputPanel, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addQuestionBtn = new JButton("Add Question");
        JButton finishBtn = new JButton("Finish Exam");

        List<Question> customQuestions = new ArrayList<>();

        addQuestionBtn.addActionListener(e -> {
            String text = questionArea.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            String correct = answerField.getText().trim();
            String optionsText = optionsField.getText().trim();

            if (text.isEmpty() || correct.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill question text and correct answer.");
                return;
            }

            String[] options = null;
            if ("multiple_choice".equals(type)) {
                if (optionsText.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please enter options for multiple choice question.");
                    return;
                }
                options = optionsText.split(",");
            }

            Question q = new Question(type, text, options, correct);
            customQuestions.add(q);

            // Clear inputs for next question
            questionArea.setText("");
            optionsField.setText("");
            answerField.setText("");

            JOptionPane.showMessageDialog(dialog, "Question added!");
        });

        finishBtn.addActionListener(e -> {
            if (customQuestions.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please add at least one question.");
                return;
            }
            String studentName = studentNameField.getText().trim();
            if (studentName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter your name first!");
                return;
            }
            Exam exam = new Exam(studentName, customQuestions);
            submitExam(exam);
            dialog.dispose();
        });

        buttonPanel.add(addQuestionBtn);
        buttonPanel.add(finishBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // ===== Main =====
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ExamTutorClient client = new ExamTutorClient();
            client.setVisible(true);
        });
    }
}
