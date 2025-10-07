package com.examtutor.server;

import com.examtutor.common.ExamTutorService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ExamTutorServer {
    private static final int PORT = 1099;
    private static final String SERVICE_NAME = "ExamTutorService";
    
    public static void main(String[] args) {
        try {
            String geminiApiKey = System.getenv("GEMINI_API_KEY");
            if (geminiApiKey == null || geminiApiKey.trim().isEmpty()) {
                System.err.println("ERROR: GEMINI_API_KEY environment variable not set!");
                System.exit(1);
            }
            
            System.out.println("Starting Exam Tutor Server...");
            
            Registry registry = LocateRegistry.createRegistry(PORT);
            System.out.println("RMI Registry created on port " + PORT);
            
            ExamTutorService service = new ExamTutorServiceImpl(geminiApiKey);
            
            registry.rebind(SERVICE_NAME, service);
            
            System.out.println("Exam Tutor Service is running!");
            System.out.println("Service bound as: " + SERVICE_NAME);
            System.out.println("Waiting for client connections...");
            
            while (true) {
                Thread.sleep(1000);
            }
            
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
