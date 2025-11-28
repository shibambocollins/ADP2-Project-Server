package za.ac.cput.dao;

import za.ac.cput.model.Admin;
import za.ac.cput.connection.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class AdminDAO {

    private Connection connection;
    private PreparedStatement preStmt;

    public AdminDAO() {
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

    //Add Admin
    public boolean addAdmin(Admin admin) {
        String query = "INSERT INTO ADMIN (ADMIN_ID, NAME, PASSWORD) VALUES (?, ?, ?)";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, admin.getAdminId());
            preStmt.setString(2, admin.getName());
            preStmt.setString(3, admin.getPassword());
            return preStmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding admin: " + e.getMessage());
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

    //Get Admin by ID 
    public Admin getAdmin(String adminId) {
        Admin admin = null;
        ResultSet rs = null;
        String query = "SELECT * FROM ADMIN WHERE ADMIN_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, adminId);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                admin = new Admin(rs.getString("ADMIN_ID"), rs.getString("NAME"), rs.getString("PASSWORD"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving admin: " + e.getMessage());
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
        return admin;
    }

    //Get All Admins
    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        ResultSet rs = null;
        String query = "SELECT * FROM ADMIN";
        try {
            preStmt = connection.prepareStatement(query);
            rs = preStmt.executeQuery();
            while (rs.next()) {
                admins.add(new Admin(rs.getString("ADMIN_ID"), rs.getString("NAME"), rs.getString("PASSWORD")));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving admins: " + e.getMessage());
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
        return admins;
    }

    //Delete Admins
    public boolean delete(List<Admin> admins) {
        String query = "DELETE FROM ADMIN WHERE ADMIN_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            for (Admin admin : admins) {
                preStmt.setString(1, admin.getAdminId());
                preStmt.addBatch();
            }
            int[] rows = preStmt.executeBatch();
            return rows.length > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error deleting admins: " + e.getMessage());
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

    //Check Unique ID for Searching
    public boolean isAdminIdUnique(String adminId) {
        ResultSet rs = null;
        boolean unique = true;
        String query = "SELECT 1 FROM ADMIN WHERE ADMIN_ID=?";
        try {
            preStmt = connection.prepareStatement(query);
            preStmt.setString(1, adminId);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                unique = false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error checking admin ID: " + e.getMessage());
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

    //Search Admins by ID or Name
    public List<Admin> searchAdmins(String keyword) {
        List<Admin> admins = new ArrayList<>();
        ResultSet rs = null;
        String query = "SELECT * FROM ADMIN WHERE ADMIN_ID LIKE ? OR NAME LIKE ?";
        try {
            preStmt = connection.prepareStatement(query);
            String likeKeyword = "%" + keyword + "%";
            preStmt.setString(1, likeKeyword);
            preStmt.setString(2, likeKeyword);
            rs = preStmt.executeQuery();
            while (rs.next()) {
                admins.add(new Admin(rs.getString("ADMIN_ID"), rs.getString("NAME"), rs.getString("PASSWORD")));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error searching admins: " + e.getMessage());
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
        return admins;
    }

    //Get Total Admins
    public int getTotalAdmins() {
        int total = 0;
        ResultSet rs = null;
        String query = "SELECT COUNT(*) AS total FROM ADMIN";
        try {
            preStmt = connection.prepareStatement(query);
            rs = preStmt.executeQuery();
            if (rs.next()) {
                total = rs.getInt("total");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error getting total admins: " + e.getMessage());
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
