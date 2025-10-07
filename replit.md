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

## Recent Changes
- Initial project setup with Maven dependencies
- Java 19 with GraalVM installed
