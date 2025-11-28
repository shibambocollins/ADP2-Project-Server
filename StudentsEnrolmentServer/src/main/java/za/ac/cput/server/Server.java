package za.ac.cput.server;

import za.ac.cput.dao.AdminDAO;
import za.ac.cput.dao.StudentDAO;
import za.ac.cput.dao.CourseDAO;
import za.ac.cput.dao.EnrolmentDAO;
import za.ac.cput.model.Admin;
import za.ac.cput.model.Student;
import za.ac.cput.model.Course;
import za.ac.cput.model.EnrolmentPOJO;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class Server {

    private ServerSocket listener;
    private Socket client;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private AdminDAO adminDAO = new AdminDAO();
    private StudentDAO studentDAO = new StudentDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private EnrolmentDAO enrolDAO = new EnrolmentDAO();

    /**
     * Creates and starts the server
     */
    public Server() {
        try {
            listener = new ServerSocket(8008, 1);
            System.out.println("Server running on port 8008...");
        } catch (IOException ioe) {
            System.out.println("IO Exception: " + ioe.getMessage());
        }
    }

    /**
     * Waits for client connections
     */
    public void listen() {
        while (true) {
            try {
                System.out.println("Server is listening...");
                client = listener.accept();
                System.out.println("Client connected: " + client.getInetAddress());
               new Thread(() -> processClient(client)).start();
               //processClient();
            } catch (IOException ioe) {
                System.out.println("IO Exception: " + ioe.getMessage());
            }
        }
    }

    /**
     * Handles client communication 
     */
    public void processClient(Socket client) {
        try {
            out = new ObjectOutputStream(client.getOutputStream());
            out.flush();
            in = new ObjectInputStream(client.getInputStream());

            Object received;
            while ((received = in.readObject()) != null) {
                //Admin Operations
                if (received instanceof Admin) {
                    Admin admin = (Admin) received;

                    // If name is null  authentication
                    if (admin.getName() == null) {
                        Admin stored = adminDAO.getAdmin(admin.getAdminId());
                        boolean result = stored != null && stored.getPassword().equals(admin.getPassword());
                        out.writeObject(result);
                        out.flush();
                    } // If name is not null add admin
                    else {
                        boolean added = false;
                        if (adminDAO.isAdminIdUnique(admin.getAdminId())) {
                            added = adminDAO.addAdmin(admin);
                        }
                        out.writeObject(added);
                        out.flush();
                    }
                } //Retrieve Admins
                else if (received instanceof String && ((String) received).equals("Retrieve Admins")) {
                    List<Admin> admins = adminDAO.getAllAdmins();
                    out.writeObject(admins);
                    out.flush();
                } //Delete Admin
                else if (received instanceof String && ((String) received).startsWith("Delete Admin:")) {
                    String adminId = ((String) received).replace("Delete Admin:", "").trim();
                    Admin admin = adminDAO.getAdmin(adminId);
                    boolean deleted = false;
                    if (admin != null) {
                        deleted = adminDAO.delete(List.of(admin));
                    }
                    out.writeObject(deleted);
                    out.flush();
                } //Search Admin
                else if (received instanceof String && ((String) received).startsWith("Search Admin:")) {
                    String keyword = ((String) received).replace("Search Admin:", "").trim();
                    List<Admin> results = adminDAO.searchAdmins(keyword);
                    out.writeObject(results);
                    out.flush();
                } //Student Handling (Add or Authenticate
                else if (received instanceof Student) {
                    Student student = (Student) received;

                    // If student already exists, treat it as authentication
                    Student stored = studentDAO.getStudent(student.getStudentId());
                    if (stored != null) {
                        // Authentication check
                        boolean authResult = stored.getPassword().equals(student.getPassword());
                        out.writeObject(authResult);
                    } else {
                        // Student doesn't exist  treat as Add Student
                        boolean addResult = studentDAO.addStudent(student);
                        out.writeObject(addResult);
                    }
                    out.flush();
                }//Add Course
                else if (received instanceof Course) {
                    Course course = (Course) received;
                    boolean result = courseDAO.addCourse(course);
                    out.writeObject(result);
                    out.flush();
                } //Add Enrolment
                else if (received instanceof EnrolmentPOJO) {
                    EnrolmentPOJO enrol = (EnrolmentPOJO) received;
                    boolean result = enrolDAO.addEnrolment(enrol);
                    out.writeObject(result);
                    out.flush();
                } //Retrieve Students
                else if (received instanceof String && ((String) received).equals("Retrieve Students")) {
                    List<Student> students = studentDAO.getAllStudents();
                    out.writeObject(students);
                    out.flush();
                }//DELETE STUDENT
                else if (received instanceof String && ((String) received).startsWith("Delete Student:")) {
                    String studentId = ((String) received).replace("Delete Student:", "").trim();
                    boolean deleted = studentDAO.delete(studentId); 
                    out.writeObject(deleted);
                    out.flush();
                } //SEARCH STUDENTS
                else if (received instanceof String && ((String) received).startsWith("Search Student:")) {
                    String keyword = ((String) received).replace("Search Student:", "").trim();
                    List<Student> results = studentDAO.searchStudents(keyword);
                    out.writeObject(results);
                    out.flush();
                } //Retrieve Courses
                else if (received instanceof String && ((String) received).equals("Retrieve Courses")) {
                    List<Course> courses = courseDAO.getAllCourses();
                    out.writeObject(courses);
                    out.flush();
                } //DELETE COURSE
                else if (received instanceof String && ((String) received).startsWith("Delete Course:")) {
                    String courseId = ((String) received).replace("Delete Course:", "").trim();
                    Course course = courseDAO.getCourse(courseId);
                    boolean deleted = false;
                    if (course != null) {
                        List<Course> list = new ArrayList<>();
                        list.add(course);
                        deleted = courseDAO.delete(list);
                    }
                    out.writeObject(deleted);
                    out.flush();
                } //SEARCH COURSE
                else if (received instanceof String && ((String) received).startsWith("Search Course:")) {
                    String keyword = ((String) received).replace("Search Course:", "").trim();
                    List<Course> allCourses = courseDAO.getAllCourses();
                    List<Course> results = new ArrayList<>();
                    for (Course c : allCourses) {
                        if (c.getCourseId().contains(keyword) || c.getCourseName().toLowerCase().contains(keyword.toLowerCase())) {
                            results.add(c);
                        }
                    }
                    out.writeObject(results);
                    out.flush();
                } //retrieve enrolments by student
                else if (received instanceof String && ((String) received).startsWith("Retrieve Enrolments:")) {
                    String studentId = ((String) received).replace("Retrieve Enrolments:", "");
                    List<EnrolmentPOJO> enrolments = enrolDAO.getEnrolmentsByStudent(studentId);

                    // Attach readable names
                    for (EnrolmentPOJO enrol : enrolments) {
                        Student s = studentDAO.getStudent(enrol.getStudentId());
                        Course c = courseDAO.getCourse(enrol.getCourseId());
                        if (s != null) {
                            enrol.setStudentName(s.getStudentId()+ " " + s.getName());
                        }
                        if (c != null) {
                            enrol.setCourseName(c.getCourseName());
                        }
                    }

                    out.writeObject(enrolments);
                    out.flush();
                } //Cancel Enrolment
                else if (received instanceof String && ((String) received).startsWith("Cancel Enrolment:")) {
                    String[] parts = ((String) received).replace("Cancel Enrolment:", "").split(",");
                    String studentId = parts[0];
                    String courseId = parts[1];

                    boolean result = enrolDAO.isStudentEnrolled(studentId, courseId)
                            && enrolDAO.deleteEnrolment(enrolDAO.getEnrolmentsByStudent(studentId)
                                    .stream()
                                    .filter(e -> e.getCourseId().equals(courseId))
                                    .findFirst()
                                    .get()
                                    .getEnrolmentId());
                    out.writeObject(result);
                    out.flush();
                } // ===== Exit =====
                else if (received instanceof String && ((String) received).equals("Exit")) {
                    System.out.println("Client disconnected.");
                    break;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            closeConnections();
        }
    }

    /**
     * Closes connections gracefully
     */
    private void closeConnections() {
        try {
            if (in != null) {
                in.close();
            }
            if (out != null) {
                out.close();
            }
            if (client != null) {
                client.close();
            }
            /* if (listener != null) {
                listener.close();
            }*/
            //System.exit(0);
        } catch (IOException ioe) {
            System.out.println("IO Exception: " + ioe.getMessage());
        }
    }

    
    public static void main(String[] args) {
        Server server = new Server();
        server.listen();
    }
}
