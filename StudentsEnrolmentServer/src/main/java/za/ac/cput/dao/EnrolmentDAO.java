package za.ac.cput.dao;

import za.ac.cput.model.EnrolmentPOJO;
import za.ac.cput.connection.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class EnrolmentDAO {

    private Connection connection;
    private PreparedStatement preStmt;

    public EnrolmentDAO() {
        try {
            this.connection = DBConnection.getConnection();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: Failed to connect to DB: " + e.getMessage());
        }
    }

    public void closeConnections() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    //Add Enrolment
    public boolean addEnrolment(EnrolmentPOJO enrolment) {
        String query = "INSERT INTO ENROLMENT (STUDENT_ID, COURSE_ID) VALUES (?, ?)";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, enrolment.getStudentId());
            preStmt.setString(2, enrolment.getCourseId());
            return preStmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding enrolment: " + e.getMessage());
            return false;
        } finally {
            try {
                if (preStmt != null) {
                    preStmt.close();
                }
            } catch (SQLException ex) {
            }
        }
    }

    //Get Enrolments by Student
    public List<EnrolmentPOJO> getEnrolmentsByStudent(String studentId) {
        List<EnrolmentPOJO> enrolments = new ArrayList<>();
        ResultSet rs = null;
        String query = "SELECT * FROM ENROLMENT WHERE STUDENT_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, studentId);
            rs = preStmt.executeQuery();

            while (rs.next()) {
                enrolments.add(new EnrolmentPOJO(
                        rs.getInt("ENROLMENT_ID"),
                        rs.getString("STUDENT_ID"),
                        rs.getString("COURSE_ID")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving enrolments: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (preStmt != null) {
                    preStmt.close();
                }
            } catch (SQLException ex) {
            }
        }
        return enrolments;
    }

    //Get Enrolments by Course
    public List<EnrolmentPOJO> getEnrolmentsByCourse(String courseId) {
        List<EnrolmentPOJO> enrolments = new ArrayList<>();
        ResultSet rs = null;
        String query = "SELECT * FROM ENROLMENT WHERE COURSE_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, courseId);
            rs = preStmt.executeQuery();

            while (rs.next()) {
                enrolments.add(new EnrolmentPOJO(
                        rs.getInt("ENROLMENT_ID"),
                        rs.getString("STUDENT_ID"),
                        rs.getString("COURSE_ID")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving enrolments: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (preStmt != null) {
                    preStmt.close();
                }
            } catch (SQLException ex) {
            }
        }
        return enrolments;
    }

    //Delete Enrolment
    public boolean deleteEnrolment(int enrolmentId) {
        String query = "DELETE FROM ENROLMENT WHERE ENROLMENT_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setInt(1, enrolmentId);
            return preStmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error deleting enrolment: " + e.getMessage());
            return false;
        } finally {
            try {
                if (preStmt != null) {
                    preStmt.close();
                }
            } catch (SQLException ex) {
            }
        }
    }

    //Check if Student is Enrolled
    public boolean isStudentEnrolled(String studentId, String courseId) {
        ResultSet rs = null;
        boolean enrolled = false;
        String query = "SELECT 1 FROM ENROLMENT WHERE STUDENT_ID=? AND COURSE_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, studentId);
            preStmt.setString(2, courseId);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                enrolled = true;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error checking enrolment: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (preStmt != null) {
                    preStmt.close();
                }
            } catch (SQLException ex) {
            }
        }
        return enrolled;
    }
}
