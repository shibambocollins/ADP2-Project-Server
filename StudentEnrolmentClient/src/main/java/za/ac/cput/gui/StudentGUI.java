package za.ac.cput.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import za.ac.cput.client.Client;
import za.ac.cput.model.Student;
import za.ac.cput.model.Course;
import za.ac.cput.model.EnrolmentPOJO;

public class StudentGUI extends JFrame {

    private JPanel mainPanel;
    private Client client;
    private Student student;

    public StudentGUI(Client client, Student student) {
        this.client = client;
        this.student = student;
        setTitle("Student Dashboard");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.out.println("Nimbus not available, using default.");
        }

        setLayout(new BorderLayout());
        initSidebar();
        initMainPanel();
        showDashboard();
        setVisible(true);
    }

    private void initSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBackground(new Color(45, 62, 80));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        String[] buttons = {"Dashboard", "Profile", "Courses", "My Enrolments", "Logout"};
        for (String text : buttons) {
            JButton btn = new JButton(text);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(160, 40));
            btn.setFocusPainted(false);
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
            sidebar.add(btn);

            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    switch (text) {
                        case "Dashboard" -> showDashboard();
                        case "Profile" -> showProfile();
                        case "Courses" -> showCourses();
                        case "My Enrolments" -> showMyEnrolments();
                        case "Logout" -> logout();
                    }
                }
            });
        }
        add(sidebar, BorderLayout.WEST);
    }

    private void initMainPanel() {
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(230, 240, 250));
        add(mainPanel, BorderLayout.CENTER);
    }

    //DASHBOARD
    private void showDashboard() {
        mainPanel.removeAll();

        ImageIcon bgIcon = new ImageIcon("C:/myWork/StudentEnrolmentClient/images/pic3.jpg");
        JLabel bgLabel = new JLabel(bgIcon);
        bgLabel.setLayout(new BoxLayout(bgLabel, BoxLayout.Y_AXIS));

        //Student info
        JTextArea studentInfoArea = new JTextArea("Student: " + student.getStudentId() + " - " + student.getName());
        studentInfoArea.setFont(new Font("Segoe UI", Font.BOLD, 18));
        studentInfoArea.setForeground(Color.WHITE);
        studentInfoArea.setBackground(new Color(0, 0, 0, 0));
        studentInfoArea.setOpaque(false);
        studentInfoArea.setEditable(false);
        studentInfoArea.setFocusable(false);
        studentInfoArea.setMaximumSize(new Dimension(300, 30));
        studentInfoArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        //Enrolled courses
        List<EnrolmentPOJO> enrolments = client.retrieveEnrolmentsForStudent(student.getStudentId());
        JTextField totalCoursesField = new JTextField(String.valueOf(enrolments.size()));
        totalCoursesField.setEditable(false);
        totalCoursesField.setMaximumSize(new Dimension(100, 30));
        totalCoursesField.setHorizontalAlignment(JTextField.CENTER);
        totalCoursesField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea enrolledCourses = new JTextArea();
        enrolledCourses.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        enrolledCourses.setEditable(false);
        enrolledCourses.setLineWrap(true);
        enrolledCourses.setWrapStyleWord(true);
        for (EnrolmentPOJO e : enrolments) {
            enrolledCourses.append("- " + e.getCourseId() + ": " + e.getCourseName() + "\n");
        }
        JScrollPane scrollPane = new JScrollPane(enrolledCourses);
        scrollPane.setMaximumSize(new Dimension(350, 100));
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JLabel totalCoursesLabel = new JLabel("Total Enrolled Courses:");
        totalCoursesLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalCoursesLabel.setForeground(Color.WHITE);
        totalCoursesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        bgLabel.add(Box.createRigidArea(new Dimension(0, 40)));
        bgLabel.add(studentInfoArea);
        bgLabel.add(Box.createRigidArea(new Dimension(0, 15)));
        bgLabel.add(totalCoursesLabel);
        bgLabel.add(Box.createRigidArea(new Dimension(0, 5)));
        bgLabel.add(totalCoursesField);
        bgLabel.add(Box.createRigidArea(new Dimension(0, 15)));
        bgLabel.add(scrollPane);

        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(bgLabel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    //PROFILE 
    private void showProfile() {
        mainPanel.removeAll();
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(230, 240, 250));

        JPanel idPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        idPanel.setBackground(new Color(230, 240, 250));
        JLabel idLabel = new JLabel("Student ID:");
        JTextField idField = new JTextField(student.getStudentId(), 15);
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));
        idPanel.add(idLabel);
        idPanel.add(idField);

        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        namePanel.setBackground(new Color(230, 240, 250));
        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField(student.getName(), 15);
        namePanel.add(nameLabel);
        namePanel.add(nameField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnPanel.setBackground(new Color(230, 240, 250));
        JButton saveBtn = new JButton("Save Changes");
        JButton cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        saveBtn.addActionListener(e -> {
            String newName = nameField.getText().trim();
            if (!newName.isEmpty()) {
                student.setName(newName);
                boolean updated = client.updateStudent(student);
                if (updated) {
                    JOptionPane.showMessageDialog(null, "Profile updated successfully!");
                    showDashboard(); // refresh dashboard name
                } else {
                    JOptionPane.showMessageDialog(null, "Update failed.");
                }
            }
        });

        cancelBtn.addActionListener(e -> nameField.setText(student.getName()));

        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(idPanel);
        panel.add(namePanel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(btnPanel);

        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    //COURSES 
    private void showCourses() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new JLabel("Search by ID/Name:"));
        JTextField searchField = new JTextField(10);
        topPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        topPanel.add(searchBtn);
        topPanel.add(new JLabel("Enter Course ID to Enrol:"));
        JTextField courseIdField = new JTextField(10);
        topPanel.add(courseIdField);
        JButton enrolBtn = new JButton("Enrol");
        topPanel.add(enrolBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        //Table
        String[] columns = {"Course ID", "Course Name"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        //Populate table
        List<Course> courses = client.retrieveCourses();
        for (Course c : courses) {
            model.addRow(new Object[]{c.getCourseId(), c.getCourseName()});
        }

        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim().toLowerCase();
            model.setRowCount(0);
            for (Course c : courses) {
                if (c.getCourseId().toLowerCase().contains(keyword) || c.getCourseName().toLowerCase().contains(keyword)) {
                    model.addRow(new Object[]{c.getCourseId(), c.getCourseName()});
                }
            }
        });

        enrolBtn.addActionListener(e -> {
            String courseId = courseIdField.getText().trim();
            if (courseId.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Enter Course ID to enrol.");
                return;
            }
            Course selectedCourse = courses.stream().filter(c -> c.getCourseId().equalsIgnoreCase(courseId)).findFirst().orElse(null);
            if (selectedCourse == null) {
                JOptionPane.showMessageDialog(null, "Course not found.");
                return;
            }

            EnrolmentPOJO enrol = new EnrolmentPOJO(0, student.getStudentId(), selectedCourse.getCourseId());
            boolean added = client.addEnrolment(enrol);
            if (added) {
                JOptionPane.showMessageDialog(null, "Enrolled successfully!");
                showDashboard(); // refresh dashboard
                showMyEnrolments(); // refresh my enrolments
            } else {
                JOptionPane.showMessageDialog(null, "You are already enrolled in this course.");
            }
        });

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void showMyEnrolments() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton exportBtn = new JButton("Export to TXT");
        topPanel.add(exportBtn);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Course ID", "Course Name"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        List<EnrolmentPOJO> enrolments = client.retrieveEnrolmentsForStudent(student.getStudentId());
        for (EnrolmentPOJO e : enrolments) {
            model.addRow(new Object[]{e.getCourseId(), e.getCourseName()});
        }

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Logout Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(null, "You have been logged out.");
            dispose();
            new LoginGUI().setVisible(true);
        }
    }

    /*public static void main(String[] args) {
        // Replace with real client and logged-in student
        Client client = new Client();
        Student student = client.getStudentById("219876543"); // example
        new StudentGUI(client, student);
    }*/
}
