package za.ac.cput.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.Socket;
import javax.swing.table.DefaultTableModel;
import za.ac.cput.client.Client;
import za.ac.cput.model.Admin;
import za.ac.cput.model.Course;
import za.ac.cput.model.EnrolmentPOJO;
import za.ac.cput.model.Student;

public class AdminGUI extends JFrame {

    private JPanel sidebarPanel;
    private JPanel mainPanel;
    private Client client;
    private Socket socket;

    public AdminGUI(Socket socket) {
        this.socket = socket;

    }

    public AdminGUI(Client client) {
        this.client = client;
        setTitle("Admin Dashboard");
        setSize(1400, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

      
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.out.println("Nimbus not available, using default.");
        }

        setLayout(new BorderLayout());

        initMenuBar();      
        initHeading();      
        initSidebar();      
        initMainPanel();    
        showDashboard();
        setVisible(true);
    }

    //Menu Bar
    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        //File Menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");  
        JMenuItem exitItem = new JMenuItem("Exit");      
        fileMenu.add(logoutItem);
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        //Help Menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");    
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);

        logoutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (client != null) {
                    client.disconnect(); 
                    client = null;
                }
                dispose();         // close current GUI
                new LoginGUI();    // open a fresh login screen
            }
        });

        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(AdminGUI.this, "ADP ASSIGNMENT", "About", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    //Heading
    private void initHeading() {
        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        headingPanel.setBackground(new Color(216, 232, 240));

        JLabel headingLabel = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        headingLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        headingPanel.add(headingLabel, BorderLayout.CENTER);

        ImageIcon originalIcon = new ImageIcon("C:\\myWork\\StudentEnrolmentClient\\images\\pic2.jpg");
        Image scaledImage = originalIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
        ImageIcon logoIcon = new ImageIcon(scaledImage);
        JLabel logoLabel = new JLabel(logoIcon);
        headingPanel.add(logoLabel, BorderLayout.EAST);

        add(headingPanel, BorderLayout.NORTH);
    }

    //Sidebar
    private void initSidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setPreferredSize(new Dimension(200, 0));
        sidebarPanel.setBackground(new Color(45, 62, 80));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        add(sidebarPanel, BorderLayout.WEST);

        initSidebarButtons(); //Add buttons
    }

    //Sidebar Buttons
    private void initSidebarButtons() {
        // Dashboard
        JButton btnDashboard = new JButton("Dashboard");
        btnDashboard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnDashboard.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showDashboard();
            }
        });
        sidebarPanel.add(btnDashboard);

        // Students
        JButton btnStudents = new JButton("Students");
        btnStudents.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnStudents.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showStudents();
            }
        });
        sidebarPanel.add(btnStudents);

        // Courses
        JButton btnCourses = new JButton("Courses");
        btnCourses.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnCourses.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCourses();
            }
        });
        sidebarPanel.add(btnCourses);

        //Enrolments
        JButton btnEnrolments = new JButton("Enrolments");
        btnEnrolments.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnEnrolments.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showEnrolments();
            }
        });
        sidebarPanel.add(btnEnrolments);

        //Import/Export
       /* JButton btnImportExport = new JButton("Import/Export");
        btnImportExport.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnImportExport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showImportExport();
            }
        });
        sidebarPanel.add(btnImportExport);*/

        //Admin Management
        JButton btnAdminManagement = new JButton("Admin Management");
        btnAdminManagement.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnAdminManagement.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAdminManagement();
            }
        });
        sidebarPanel.add(btnAdminManagement);

        //Show Dashboard by default
    }

    //Main Panel
    private void initMainPanel() {
        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(230, 240, 250));
        mainPanel.setLayout(new BorderLayout());

        add(mainPanel, BorderLayout.CENTER);
    }

    private void showDashboard() {
        mainPanel.removeAll();
        mainPanel.setLayout(new GridLayout(3, 2, 20, 20)); 

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI", Font.BOLD, 14);
        Color fieldColor = new Color(235, 235, 235);

        //Total Student
        JLabel lblStudents = new JLabel("Total Students:");
        lblStudents.setFont(labelFont);

        JTextArea totalStudents = new JTextArea("0");
        totalStudents.setFont(fieldFont);
        totalStudents.setEditable(false);
        totalStudents.setBackground(fieldColor);
        totalStudents.setLineWrap(true);
        totalStudents.setWrapStyleWord(true);
        totalStudents.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        totalStudents.setOpaque(true);
        totalStudents.setFocusable(false);
        totalStudents.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(lblStudents);
        mainPanel.add(totalStudents);

        //Total Courses
        JLabel lblCourses = new JLabel("Total Courses:");
        lblCourses.setFont(labelFont);

        JTextArea totalCourses = new JTextArea("0");
        totalCourses.setFont(fieldFont);
        totalCourses.setEditable(false);
        totalCourses.setBackground(fieldColor);
        totalCourses.setLineWrap(true);
        totalCourses.setWrapStyleWord(true);
        totalCourses.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        totalCourses.setOpaque(true);
        totalCourses.setFocusable(false);
        totalCourses.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(lblCourses);
        mainPanel.add(totalCourses);

        //Total Enrolments
        JLabel lblEnrolments = new JLabel("Total Enrolments:");
        lblEnrolments.setFont(labelFont);

        JTextArea totalEnrolments = new JTextArea("0");
        totalEnrolments.setFont(fieldFont);
        totalEnrolments.setEditable(false);
        totalEnrolments.setBackground(fieldColor);
        totalEnrolments.setLineWrap(true);
        totalEnrolments.setWrapStyleWord(true);
        totalEnrolments.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        totalEnrolments.setOpaque(true);
        totalEnrolments.setFocusable(false);
        totalEnrolments.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(lblEnrolments);
        mainPanel.add(totalEnrolments);

       
        mainPanel.revalidate();
        mainPanel.repaint();

        //Initial counts
        refreshDashboardCounts(totalStudents, totalCourses, totalEnrolments);
    }

//Helper method to refresh counts
    private void refreshDashboardCounts(JTextArea totalStudents, JTextArea totalCourses, JTextArea totalEnrolments) {
        //Count students
        int studentCount = client.retrieveStudents().size();

        //Count courses
        int courseCount = client.retrieveCourses().size();

        //Count enrolments
        int enrolmentCount = 0;
        for (Student s : client.retrieveStudents()) {
            enrolmentCount += client.retrieveEnrolmentsForStudent(s.getStudentId()).size();
        }

        //Update text areas
        totalStudents.setText(String.valueOf(studentCount));
        totalCourses.setText(String.valueOf(courseCount));
        totalEnrolments.setText(String.valueOf(enrolmentCount));
    }

    // Students***********************************************************************************************************
    private void showStudents() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

      
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        
        topPanel.add(new JLabel("Add Student:"));
        JTextField idField = new JTextField(8);
        topPanel.add(new JLabel("ID:"));
        topPanel.add(idField);

        JTextField nameField = new JTextField(10);
        topPanel.add(new JLabel("Name:"));
        topPanel.add(nameField);

        // Password Field
        JTextField passField = new JTextField(10);
        topPanel.add(new JLabel("Create Password:"));
        topPanel.add(passField);

        JButton addBtn = new JButton("Add");
        topPanel.add(addBtn);

        topPanel.add(new JLabel(" | Delete by ID:"));
        JTextField deleteIdField = new JTextField(8);
        topPanel.add(deleteIdField);
        JButton deleteBtn = new JButton("Delete");
        topPanel.add(deleteBtn);

        topPanel.add(new JLabel(" | Search:"));
        JTextField searchField = new JTextField(10);
        topPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        topPanel.add(searchBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Name",};
        Object[][] data = {};
        JTable table = new JTable(data, columns);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();

        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String password = passField.getText().trim();

                if (id.isEmpty() || name.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "All fields must be filled!");
                    return;
                }

                // Create Student
                Student newStudent = new Student(id, name, password);

                // Send to server via client
                boolean added = client.addStudent(newStudent);

                if (added) {
                    JOptionPane.showMessageDialog(null, "Student added successfully!");                
                    List<Student> students = client.retrieveStudents();

                    Object[][] newData = new Object[students.size()][2];
                    for (int i = 0; i < students.size(); i++) {
                        Student s = students.get(i);
                        newData[i][0] = s.getStudentId();
                        newData[i][1] = s.getName();
                    }

                    // Update table model
                    String[] columns = {"Student ID", "Name"};
                    javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(newData, columns);
                    table.setModel(model);

                } else {
                    JOptionPane.showMessageDialog(null, "Failed to add student. ID may already exist.");
                }

                // Clear input fields
                idField.setText("");
                nameField.setText("");
                passField.setText("");
            }
        });

        //DELETE BUTTON
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String deleteId = deleteIdField.getText().trim();

                if (deleteId.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter a Student ID to delete.");
                    return;
                }

                boolean deleted = client.deleteStudent(deleteId);

                if (deleted) {
                    JOptionPane.showMessageDialog(null, "Student deleted successfully!");
                    List<Student> students = client.retrieveStudents();

                    Object[][] newData = new Object[students.size()][2];
                    for (int i = 0; i < students.size(); i++) {
                        Student s = students.get(i);
                        newData[i][0] = s.getStudentId();
                        newData[i][1] = s.getName();
                    }

                    String[] columns = {"Student ID", "Name"};
                    javax.swing.table.DefaultTableModel model
                            = new javax.swing.table.DefaultTableModel(newData, columns);
                    table.setModel(model);

                } else {
                    JOptionPane.showMessageDialog(null, "Failed to delete. Student ID not found.");
                }

                deleteIdField.setText("");
            }
        });

        //SEARCH BUTTON
        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String keyword = searchField.getText().trim();

                if (keyword.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter a name or ID to search.");
                    return;
                }

                List<Student> results = client.searchStudents(keyword);

                if (results == null || results.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No students found.");
                    return;
                }

                Object[][] newData = new Object[results.size()][2];
                for (int i = 0; i < results.size(); i++) {
                    Student s = results.get(i);
                    newData[i][0] = s.getStudentId();
                    newData[i][1] = s.getName();
                }

                String[] columns = {"Student ID", "Name"};
                javax.swing.table.DefaultTableModel model
                        = new javax.swing.table.DefaultTableModel(newData, columns);
                table.setModel(model);
            }
        });
        List<Student> students = client.retrieveStudents();
        Object[][] initialData = new Object[students.size()][2];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            initialData[i][0] = s.getStudentId();
            initialData[i][1] = s.getName();
        }
        table.setModel(new javax.swing.table.DefaultTableModel(initialData, new String[]{"Student ID", "Name"}));

    }//****************************************************************************************************************

    // Courses********************************************************************************************************
    private void showCourses() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

        //Top Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        //Add Section
        topPanel.add(new JLabel("Add Course:"));
        topPanel.add(new JLabel("ID:"));
        JTextField courseIdField = new JTextField(8);
        topPanel.add(courseIdField);

        topPanel.add(new JLabel("Name:"));
        JTextField courseNameField = new JTextField(10);
        topPanel.add(courseNameField);

        JButton addBtn = new JButton("Add");
        topPanel.add(addBtn);

        //Delete Section
        topPanel.add(new JLabel(" | Delete by ID:"));
        JTextField deleteIdField = new JTextField(8);
        topPanel.add(deleteIdField);
        JButton deleteBtn = new JButton("Delete");
        topPanel.add(deleteBtn);

        //Search Section
        topPanel.add(new JLabel(" | Search by ID:"));
        JTextField searchField = new JTextField(10);
        topPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        topPanel.add(searchBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        //Table Section
        String[] columns = {"Course ID", "Course Name"};
        Object[][] data = {};
        JTable table = new JTable(data, columns);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();

        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String id = courseIdField.getText().trim();
                String name = courseNameField.getText().trim();

                if (id.isEmpty() || name.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "All fields must be filled!");
                    return;
                }

                Course newCourse = new Course(id, name);
                boolean added = client.addCourse(newCourse);

                if (added) {
                    JOptionPane.showMessageDialog(null, "Course added successfully!");
                    List<Course> courses = client.retrieveCourses();
                    Object[][] newData = new Object[courses.size()][2];
                    for (int i = 0; i < courses.size(); i++) {
                        Course c = courses.get(i);
                        newData[i][0] = c.getCourseId();
                        newData[i][1] = c.getCourseName();
                    }
                    table.setModel(new javax.swing.table.DefaultTableModel(newData, columns));
                } else {
                    JOptionPane.showMessageDialog(null, "Failed to add course. ID may already exist.");
                }

                courseIdField.setText("");
                courseNameField.setText("");
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String deleteId = deleteIdField.getText().trim();

                if (deleteId.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter a Course ID to delete.");
                    return;
                }

                boolean deleted = client.deleteCourse(deleteId);

                if (deleted) {
                    JOptionPane.showMessageDialog(null, "Course deleted successfully!");
                    List<Course> courses = client.retrieveCourses();
                    Object[][] newData = new Object[courses.size()][2];
                    for (int i = 0; i < courses.size(); i++) {
                        Course c = courses.get(i);
                        newData[i][0] = c.getCourseId();
                        newData[i][1] = c.getCourseName();
                    }
                    table.setModel(new javax.swing.table.DefaultTableModel(newData, columns));
                } else {
                    JOptionPane.showMessageDialog(null, "Failed to delete. Course ID not found.");
                }

                deleteIdField.setText("");
            }
        });

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String keyword = searchField.getText().trim();

                if (keyword.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter an ID or name to search.");
                    return;
                }

                List<Course> results = client.searchCourses(keyword);

                if (results == null || results.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No courses found.");
                    return;
                }

                Object[][] newData = new Object[results.size()][2];
                for (int i = 0; i < results.size(); i++) {
                    Course c = results.get(i);
                    newData[i][0] = c.getCourseId();
                    newData[i][1] = c.getCourseName();
                }

                table.setModel(new javax.swing.table.DefaultTableModel(newData, columns));
            }
        });

        List<Course> courses = client.retrieveCourses();
        Object[][] initialData = new Object[courses.size()][2];
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            initialData[i][0] = c.getCourseId();
            initialData[i][1] = c.getCourseName();
        }
        table.setModel(new javax.swing.table.DefaultTableModel(initialData, columns));
    }
//***********************************************************************************************************************

    private void showEnrolments() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

        // Top panel for buttons and input fields
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        // Student ComboBox
        topPanel.add(new JLabel("Select Student:"));
        JComboBox<String> studentCombo = new JComboBox<>();
        studentCombo.addItem("- Select Student -");
        topPanel.add(studentCombo);

        // Course ComboBox
        topPanel.add(new JLabel("Select Course:"));
        JComboBox<String> courseCombo = new JComboBox<>();
        courseCombo.addItem("- Select Course -");
        topPanel.add(courseCombo);

        // Enrol Button
        JButton enrolBtn = new JButton("Enrol");
        topPanel.add(enrolBtn);

        // Delete Section
        topPanel.add(new JLabel(" | Delete by Student ID:"));
        JTextField deleteField = new JTextField(8);
        topPanel.add(deleteField);
        JButton deleteBtn = new JButton("Delete");
        topPanel.add(deleteBtn);

        // Search Section
        topPanel.add(new JLabel(" | Search by Student ID:"));
        JTextField searchField = new JTextField(10);
        topPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        topPanel.add(searchBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Table Section
        String[] columns = {"Student ID", "Student Name", "Course ID", "Course Name"};
        DefaultTableModel model = new DefaultTableModel(new Object[][]{}, columns);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();

        // Populate Student ComboBox
        studentCombo.removeAllItems();
        studentCombo.addItem("- Select Student -");
        List<Student> students = client.retrieveStudents();
        for (Student s : students) {
            studentCombo.addItem(s.getStudentId() + " - " + s.getName());
        }

        // Populate Course ComboBox
        courseCombo.removeAllItems();
        courseCombo.addItem("- Select Course -");
        List<Course> courses = client.retrieveCourses();
        for (Course c : courses) {
            courseCombo.addItem(c.getCourseId() + " - " + c.getCourseName());
        }

        model.setRowCount(0);
        for (Student s : students) {
            List<EnrolmentPOJO> enrolments = client.retrieveEnrolmentsForStudent(s.getStudentId());
            for (EnrolmentPOJO enrol : enrolments) {
                model.addRow(new Object[]{enrol.getStudentId(), enrol.getStudentName(), enrol.getCourseId(), enrol.getCourseName()});
            }
        }

        enrolBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (studentCombo.getSelectedIndex() <= 0 || courseCombo.getSelectedIndex() <= 0) {
                    JOptionPane.showMessageDialog(null, "Select both student and course");
                    return;
                }

                String studentId = studentCombo.getSelectedItem().toString().split(" - ")[0];
                String courseId = courseCombo.getSelectedItem().toString().split(" - ")[0];

                EnrolmentPOJO enrolment = new EnrolmentPOJO(0, studentId, courseId);
                boolean added = client.addEnrolment(enrolment);

                if (added) {
                    JOptionPane.showMessageDialog(null, "Student enrolled successfully!");
                } else {
                    JOptionPane.showMessageDialog(null, "Enrolment failed. Student may already be enrolled.");
                }

                model.setRowCount(0);
                for (Student s : students) {
                    List<EnrolmentPOJO> enrolments = client.retrieveEnrolmentsForStudent(s.getStudentId());
                    for (EnrolmentPOJO enrol : enrolments) {
                        model.addRow(new Object[]{enrol.getStudentId(), enrol.getStudentName(), enrol.getCourseId(), enrol.getCourseName()});
                    }
                }
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = deleteField.getText().trim();
                if (studentId.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter a Student ID to delete enrolment");
                    return;
                }

                List<EnrolmentPOJO> enrolments = client.retrieveEnrolmentsForStudent(studentId);
                boolean allDeleted = true;
                for (EnrolmentPOJO enrol : enrolments) {
                    boolean deleted = client.cancelEnrolment(enrol.getStudentId(), enrol.getCourseId());
                    if (!deleted) {
                        allDeleted = false;
                    }
                }

                if (allDeleted) {
                    JOptionPane.showMessageDialog(null, "All enrolments for student deleted successfully!");
                } else {
                    JOptionPane.showMessageDialog(null, "Some enrolments could not be deleted.");
                }

                deleteField.setText("");

                model.setRowCount(0);
                for (Student s : students) {
                    List<EnrolmentPOJO> enrols = client.retrieveEnrolmentsForStudent(s.getStudentId());
                    for (EnrolmentPOJO enrol : enrols) {
                        model.addRow(new Object[]{enrol.getStudentId(), enrol.getStudentName(), enrol.getCourseId(), enrol.getCourseName()});
                    }
                }
            }
        });

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = searchField.getText().trim();
                if (studentId.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter a Student ID to search enrolments");
                    return;
                }

                List<EnrolmentPOJO> enrolments = client.retrieveEnrolmentsForStudent(studentId);

                model.setRowCount(0);
                for (EnrolmentPOJO enrol : enrolments) {
                    model.addRow(new Object[]{enrol.getStudentId(), enrol.getStudentName(), enrol.getCourseId(), enrol.getCourseName()});
                }
            }
        });
    }

/*
    private void showImportExport() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

        // ===== Top Panel (Buttons) =====
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JButton displayBtn = new JButton("Display");
        topPanel.add(displayBtn);

        JButton importBtn = new JButton("Import TXT");
        topPanel.add(importBtn);

        JButton exportBtn = new JButton("Export TXT");
        topPanel.add(exportBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ===== Table Section =====
        String[] columns = {"Student ID", "Student Name", "Course ID", "Course Name"};
        Object[][] data = {};
        JTable table = new JTable(data, columns);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();
    }*/

    // Admin Management
    private void showAdminManagement() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        topPanel.add(new JLabel("Admin ID:"));
        JTextField adminIdField = new JTextField(8);
        topPanel.add(adminIdField);

        topPanel.add(new JLabel("Admin Name:"));
        JTextField adminNameField = new JTextField(10);
        topPanel.add(adminNameField);

        JButton addBtn = new JButton("Add");
        topPanel.add(addBtn);

        //
        topPanel.add(new JLabel(" | Delete by ID:"));
        JTextField deleteIdField = new JTextField(8);
        topPanel.add(deleteIdField);

        JButton deleteBtn = new JButton("Delete");
        topPanel.add(deleteBtn);

        //
        topPanel.add(new JLabel(" | Search by Admin ID:"));
        JTextField searchField = new JTextField(10);
        topPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        topPanel.add(searchBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Admin ID", "Admin Name"};
        Object[][] data = {};
        JTable table = new JTable(data, columns);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();

        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String adminId = adminIdField.getText().trim();
                String adminName = adminNameField.getText().trim();

                if (adminId.isEmpty() || adminName.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "All fields must be filled!");
                    return;
                }

                String defaultPassword = "admin123";
                Admin newAdmin = new Admin(adminId, adminName, defaultPassword);

                boolean added = client.addAdmin(newAdmin);
                if (added) {
                    JOptionPane.showMessageDialog(null, "Admin added successfully!");
                    // Refresh table
                    List<Admin> admins = client.retrieveAdmins();
                    Object[][] newData = new Object[admins.size()][2];
                    for (int i = 0; i < admins.size(); i++) {
                        Admin a = admins.get(i);
                        newData[i][0] = a.getAdminId();
                        newData[i][1] = a.getName();
                    }
                    table.setModel(new javax.swing.table.DefaultTableModel(newData, new String[]{"Admin ID", "Admin Name"}));
                } else {
                    JOptionPane.showMessageDialog(null, "Failed to add admin. ID may already exist.");
                }

                adminIdField.setText("");
                adminNameField.setText("");
            }
        });


        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String deleteId = deleteIdField.getText().trim();
                if (deleteId.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter an Admin ID to delete.");
                    return;
                }

                boolean deleted = client.deleteAdmin(deleteId);
                if (deleted) {
                    JOptionPane.showMessageDialog(null, "Admin deleted successfully!");
                    // Refresh table
                    List<Admin> admins = client.retrieveAdmins();
                    Object[][] newData = new Object[admins.size()][2];
                    for (int i = 0; i < admins.size(); i++) {
                        Admin a = admins.get(i);
                        newData[i][0] = a.getAdminId();
                        newData[i][1] = a.getName();
                    }
                    table.setModel(new javax.swing.table.DefaultTableModel(newData, new String[]{"Admin ID", "Admin Name"}));
                } else {
                    JOptionPane.showMessageDialog(null, "Failed to delete. Admin ID not found.");
                }

                deleteIdField.setText("");
            }
        });

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String keyword = searchField.getText().trim();
                if (keyword.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter an Admin ID or Name to search.");
                    return;
                }

                List<Admin> results = client.searchAdmins(keyword);
                if (results == null || results.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No admins found.");
                    return;
                }

                Object[][] newData = new Object[results.size()][2];
                for (int i = 0; i < results.size(); i++) {
                    Admin a = results.get(i);
                    newData[i][0] = a.getAdminId();
                    newData[i][1] = a.getName();
                }
                table.setModel(new javax.swing.table.DefaultTableModel(newData, new String[]{"Admin ID", "Admin Name"}));
            }
        });
        
        List<Admin> admins = client.retrieveAdmins();
        Object[][] initialData = new Object[admins.size()][2];
        for (int i = 0; i < admins.size(); i++) {
            Admin a = admins.get(i);
            initialData[i][0] = a.getAdminId();
            initialData[i][1] = a.getName();
        }
        table.setModel(new javax.swing.table.DefaultTableModel(initialData, columns));

    }

}
