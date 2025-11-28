package za.ac.cput.dao;

import za.ac.cput.model.Student;
import za.ac.cput.connection.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class StudentDAO {

    private Connection connection;
    private PreparedStatement preStmt;

    public StudentDAO() {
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

    //Add Student with password
    public boolean addStudent(Student student) {
        String query = "INSERT INTO STUDENT (STUDENT_ID, NAME, PASSWORD) VALUES (?, ?, ?)";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, student.getStudentId());
            preStmt.setString(2, student.getName());
            preStmt.setString(3, student.getPassword());
            int rows = preStmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding student: " + e.getMessage());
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

    //Get Student by ID
    public Student getStudent(String studentId) {
        Student student = null;
        ResultSet rs = null;
        String query = "SELECT * FROM STUDENT WHERE STUDENT_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, studentId);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                student = new Student(
                        rs.getString("STUDENT_ID"),
                        rs.getString("NAME"),
                        rs.getString("PASSWORD")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving student: " + e.getMessage());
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
        return student;
    }

    //Get All Students
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        ResultSet rs = null;
        String query = "SELECT * FROM STUDENT";
        try {
            preStmt = connection.prepareStatement(query);
            rs = preStmt.executeQuery();
            while (rs.next()) {
                students.add(new Student(
                        rs.getString("STUDENT_ID"),
                        rs.getString("NAME"),
                        rs.getString("PASSWORD")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving students: " + e.getMessage());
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
        return students;
    }

//Delete Single Student by ID
    public boolean delete(String studentId) {
        String query = "DELETE FROM STUDENT WHERE STUDENT_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, studentId);
            int rows = preStmt.executeUpdate();  // executes and returns number of affected rows
            return rows > 0; // true if at least one row was deleted
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error deleting student: " + e.getMessage());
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

    //Check if Student ID is Unique
    public boolean isStudentIdUnique(String studentId) {
        ResultSet rs = null;
        boolean unique = true;
        String query = "SELECT * FROM STUDENT WHERE STUDENT_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, studentId);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                unique = false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error checking student ID: " + e.getMessage());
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
        return unique;
    }

    //Search Students
    public List<Student> searchStudents(String keyword) {
        List<Student> students = new ArrayList<>();
        ResultSet rs = null;
        String query = "SELECT * FROM STUDENT WHERE STUDENT_ID LIKE ? OR NAME LIKE ?";
        try {
            preStmt = connection.prepareStatement(query);
            String likeKeyword = "%" + keyword + "%";
            preStmt.setString(1, likeKeyword);
            preStmt.setString(2, likeKeyword);
            rs = preStmt.executeQuery();
            while (rs.next()) {
                students.add(new Student(
                        rs.getString("STUDENT_ID"),
                        rs.getString("NAME"),
                        rs.getString("PASSWORD")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error searching students: " + e.getMessage());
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
        return students;
    }

    //Get Total Students
    public int getTotalStudents() {
        int total = 0;
        ResultSet rs = null;
        String query = "SELECT COUNT(*) AS total FROM STUDENT";
        try {
            preStmt = connection.prepareStatement(query);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                total = rs.getInt("total");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error getting total students: " + e.getMessage());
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
        return total;
    }
}
