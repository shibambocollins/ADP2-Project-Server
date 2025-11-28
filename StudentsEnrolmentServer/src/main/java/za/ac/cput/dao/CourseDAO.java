package za.ac.cput.dao;

import za.ac.cput.model.Course;
import za.ac.cput.connection.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class CourseDAO {

    private Connection connection;
    private PreparedStatement preStmt;

    public CourseDAO() {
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

    //Add Course
    public boolean addCourse(Course course) {
        String query = "INSERT INTO COURSE (COURSE_ID, COURSE_NAME) VALUES (?, ?)";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, course.getCourseId());
            preStmt.setString(2, course.getCourseName());
            return preStmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding course: " + e.getMessage());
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

    //Get Course by ID
    public Course getCourse(String courseId) {
        Course course = null;
        ResultSet rs = null;
        String query = "SELECT * FROM COURSE WHERE COURSE_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, courseId);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                course = new Course(rs.getString("COURSE_ID"), rs.getString("COURSE_NAME"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving course: " + e.getMessage());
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
        return course;
    }

    //Get All Courses
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        ResultSet rs = null;
        String query = "SELECT * FROM COURSE";
        try {
            preStmt = connection.prepareStatement(query);
            rs = preStmt.executeQuery();
            while (rs.next()) {
                courses.add(new Course(rs.getString("COURSE_ID"), rs.getString("COURSE_NAME")));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving courses: " + e.getMessage());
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
        return courses;
    }

    //Delete Courses
    public boolean delete(List<Course> courses) {
        String query = "DELETE FROM COURSE WHERE COURSE_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            for (Course course : courses) {
                preStmt.setString(1, course.getCourseId());
                preStmt.addBatch();
            }
            int[] rows = preStmt.executeBatch();
            return rows.length > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error deleting courses: " + e.getMessage());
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

    //Check Unique Course ID
    public boolean isCourseIdUnique(String courseId) {
        ResultSet rs = null;
        boolean unique = true;
        String query = "SELECT 1 FROM COURSE WHERE COURSE_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, courseId);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                unique = false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error checking course ID: " + e.getMessage());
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
}
