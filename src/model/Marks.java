package model;

import java.time.LocalDate;

/**
 * Marks model class representing student marks/grades
 * Implements encapsulation with private fields and getters/setters
 */
public class Marks {
    private int markId;
    private int studentId;
    private String subject;
    private double marksObtained;
    private double totalMarks;
    private LocalDate examDate;

    public Marks() {
    }

    public Marks(int studentId, String subject, double marksObtained, double totalMarks, LocalDate examDate) {
        this.studentId = studentId;
        this.subject = subject;
        this.marksObtained = marksObtained;
        this.totalMarks = totalMarks;
        this.examDate = examDate;
    }

    public Marks(int markId, int studentId, String subject, double marksObtained, double totalMarks, LocalDate examDate) {
        this.markId = markId;
        this.studentId = studentId;
        this.subject = subject;
        this.marksObtained = marksObtained;
        this.totalMarks = totalMarks;
        this.examDate = examDate;
    }

    // Getters and Setters
    public int getMarkId() {
        return markId;
    }

    public void setMarkId(int markId) {
        this.markId = markId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public double getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(double marksObtained) {
        this.marksObtained = marksObtained;
    }

    public double getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(double totalMarks) {
        this.totalMarks = totalMarks;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    // Calculate percentage
    public double getPercentage() {
        if (totalMarks == 0) return 0;
        return (marksObtained / totalMarks) * 100;
    }

    // Calculate grade
    public String getGrade() {
        double percentage = getPercentage();
        if (percentage >= 90) return "A+";
        else if (percentage >= 80) return "A";
        else if (percentage >= 70) return "B";
        else if (percentage >= 60) return "C";
        else if (percentage >= 50) return "D";
        else return "F";
    }

    @Override
    public String toString() {
        return "Marks{" +
                "markId=" + markId +
                ", studentId=" + studentId +
                ", subject='" + subject + '\'' +
                ", marksObtained=" + marksObtained +
                ", totalMarks=" + totalMarks +
                ", percentage=" + String.format("%.2f", getPercentage()) +
                ", grade='" + getGrade() + '\'' +
                '}';
    }
}
