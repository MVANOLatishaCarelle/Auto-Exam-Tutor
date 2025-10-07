package com.examtutor.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ExamTutorService extends Remote {
    ExamResult submitExam(Exam exam) throws RemoteException;
    
    String askTutor(String question) throws RemoteException;
}
