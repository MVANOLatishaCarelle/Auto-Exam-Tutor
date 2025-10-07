# Exam Correction and Virtual Tutor System

## Overview
Java RMI-based educational system with automatic exam correction using OpenNLP and an AI virtual tutor powered by Google Gemini API.

## Project Architecture
- **Technology Stack**: Java 19, Maven, RMI, OpenNLP, Google Gemini API
- **Architecture**: Client-Server using Java RMI
- **NLP**: Apache OpenNLP for exam analysis
- **AI**: Google Gemini API (free tier) for virtual tutor

## Structure
- Server handles exam grading and virtual tutor requests
- Client provides GUI for students to submit exams and ask questions
- Supports multiple question types: multiple choice, short answer, essay

## How to Run
1. Server runs automatically in background via workflow
2. To run client: `./run-client.sh`
3. See USAGE.txt for detailed instructions

## Components
- **Common**: RMI interfaces and data models (Exam, Question, ExamResult, QuestionResult)
- **Server**: RMI server implementation with registry on port 1099
- **NLP**: ExamGrader with tokenization-based grading logic
- **AI**: GeminiService for AI-powered tutoring
- **Client**: Swing GUI for exam submission and tutor interaction

## Recent Changes
- Complete implementation of RMI-based exam tutor system
- Server successfully running with continuous operation
- Client GUI with exam submission and virtual tutor features
- NLP-based grading for multiple question types
- AI integration with Google Gemini API
- System tested and verified working end-to-end
