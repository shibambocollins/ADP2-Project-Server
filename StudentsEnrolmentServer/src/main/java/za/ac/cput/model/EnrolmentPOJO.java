package za.ac.cput.model;

import java.io.Serializable;

public class EnrolmentPOJO implements Serializable {

    private int enrolmentId;     
    private String studentId;    
    private String courseId;     
    private String studentName;
    private String courseName;

    // Default constructor
    public EnrolmentPOJO() {
    }

    // Constructor with fields
    public EnrolmentPOJO(int enrolmentId, String studentId, String courseId) {
        this.enrolmentId = enrolmentId;
        this.studentId = studentId;
        this.courseId = courseId;
    }

    // Getter and setter for enrolmentId
    public int getEnrolmentId() {
        return enrolmentId;
    }

    public void setEnrolmentId(int enrolmentId) {
        this.enrolmentId = enrolmentId;
    }

    // Getter and setter for studentId
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    // Getter and setter for courseId
    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
    // Getters and Setters

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

   
    @Override
    public String toString() {
        return "Enrolment: " + enrolmentId + " | Student: " + studentId + " | Course: " + courseId;
    }
}
