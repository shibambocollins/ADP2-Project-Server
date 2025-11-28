package za.ac.cput.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import za.ac.cput.client.Client;
import za.ac.cput.model.Admin;
import za.ac.cput.model.Student;

public class LoginGUI extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JRadioButton adminRadio, studentRadio;
    private JButton loginButton, exitButton;
    private Client client;

    public LoginGUI() {
        setTitle("Student Enrolment System - Login");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.out.println("Nimbus not available, using default.");
        }

        JPanel backgroundPanel = new JPanel() {
            private final Image bg = new ImageIcon("C:\\myWork\\StudentEnrolmentClient\\images\\pic.jpeg").getImage();

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        setContentPane(backgroundPanel);

        // Heading
        JLabel heading = new JLabel("Welcome to Student Enrolment System", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        backgroundPanel.add(heading, BorderLayout.NORTH);

    
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        backgroundPanel.add(rightPanel, BorderLayout.EAST);

        JPanel formPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        formPanel.setPreferredSize(new Dimension(350, 0)); // keeps width consistent
        formPanel.setBackground(new Color(255, 255, 255, 230));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Username
        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        // Password
        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        // Role
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rolePanel.setOpaque(false);
        rolePanel.add(new JLabel("Select Role:"));
        adminRadio = new JRadioButton("Admin");
        studentRadio = new JRadioButton("Student");
        adminRadio.setOpaque(false);
        studentRadio.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        group.add(adminRadio);
        group.add(studentRadio);
        rolePanel.add(adminRadio);
        rolePanel.add(studentRadio);
        formPanel.add(rolePanel);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setOpaque(false);
        loginButton = new JButton("Login");
        exitButton = new JButton("Exit");
        buttonPanel.add(loginButton);
        buttonPanel.add(exitButton);
        formPanel.add(buttonPanel);

        rightPanel.add(formPanel, BorderLayout.CENTER);

        setVisible(true);

        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword()).trim();
                boolean isAdmin = adminRadio.isSelected();
                boolean isStudent = studentRadio.isSelected();

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter username & password");
                    return;
                }
                if (!isAdmin && !isStudent) {
                    JOptionPane.showMessageDialog(null, "Select a role");
                    return;
                }

                client = new Client();
                boolean success = false;
                if (isAdmin) {
                    success = client.authenticateAdmin(new Admin(username, password));
                    if (success) {
                        dispose();
                        new AdminGUI(client); // pass active client
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid admin credentials");
                        passwordField.setText("");
                       // client.disconnect();
                    }
                } else if (isStudent) {
                    Student student = new Student(username, "", password);
                    success = client.authenticateStudent(student);
                    if (success) {
                        dispose();
                        new StudentGUI(client, student); // pass active client
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid student credentials");
                        passwordField.setText("");
                        //client.disconnect();
                    }
                }
            }
        });

    }

    public static void main(String[] args) {
        LoginGUI login = new LoginGUI();
    }
}
