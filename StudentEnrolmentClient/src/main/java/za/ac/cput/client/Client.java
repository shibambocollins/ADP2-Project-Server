package za.ac.cput.client;

import za.ac.cput.model.Admin;
import za.ac.cput.model.Student;
import za.ac.cput.model.Course;
import za.ac.cput.model.EnrolmentPOJO;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.List;

/**
 * 
 *
 * 
 */
public class Client {

    // Connection to the server
    private Socket server;

    // Communication streams
    private ObjectOutputStream out;
    private ObjectInputStream in;

    // Server details
    private static final String SERVER_IP = "127.0.0.1";
    private static final int SERVER_PORT = 8008;

    /**
     * Creates a new instance of Client
     */
    public Client() {
        try {
            //Establish connection
            server = new Socket(SERVER_IP, SERVER_PORT);
            System.out.println("Connected to server on port " + SERVER_PORT);

          
            out = new ObjectOutputStream(server.getOutputStream());
            out.flush();
            in = new ObjectInputStream(server.getInputStream());
        } catch (IOException ioe) {
            System.out.println("IOException: " + ioe.getMessage());
        }
    }

    
    public boolean sendAndReceiveBoolean(Object obj) {
        try {
            //Send data
            out.writeObject(obj);
            out.flush();

            // Receive response
            Object response = in.readObject();
            if (response instanceof Boolean) {
                return (Boolean) response;
            }
        } catch (IOException ioe) {
            System.out.println("IO Exception: " + ioe.getMessage());
        } catch (ClassNotFoundException cnfe) {
            System.out.println("Class not found: " + cnfe.getMessage());
        }
        return false;
    }

    /**
     * Sends a request to the server and receives a List of objects
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> sendAndReceiveList(Object obj, Class<T> type) {
        try {
            //Send data
            out.writeObject(obj);
            out.flush();

            //Receive response
            Object response = in.readObject();
            if (response instanceof List<?>) {
                return (List<T>) response;
            }
        } catch (IOException ioe) {
            System.out.println("IO Exception: " + ioe.getMessage());
        } catch (ClassNotFoundException cnfe) {
            System.out.println("Class not found: " + cnfe.getMessage());
        }
        return null;
    }

    //   ADMIN OPERATIONS
    public boolean authenticateAdmin(Admin admin) {
        return sendAndReceiveBoolean(admin);
    }

    // Retrieve all admins
    public List<Admin> retrieveAdmins() {
        return sendAndReceiveList("Retrieve Admins", Admin.class);
    }

    //Delete admin by ID
    public boolean deleteAdmin(String adminId) {
        return sendAndReceiveBoolean("Delete Admin:" + adminId);
    }

    //Search admins by ID or Name
    public List<Admin> searchAdmins(String keyword) {
        return sendAndReceiveList("Search Admin:" + keyword, Admin.class);
    }

    //Add admin
    public boolean addAdmin(Admin admin) {
        return sendAndReceiveBoolean(admin);
    }

    //STUDENT OPERATIONS
    public boolean authenticateStudent(Student student) {
        return sendAndReceiveBoolean(student);
    }

    public boolean addStudent(Student student) {
        return sendAndReceiveBoolean(student);
    }

    public List<Student> retrieveStudents() {
        return sendAndReceiveList("Retrieve Students", Student.class);
    }

    //Delete student by ID
    public boolean deleteStudent(String studentId) {
        return sendAndReceiveBoolean("Delete Student:" + studentId);
    }

    //Search students
    public List<Student> searchStudents(String keyword) {
        return sendAndReceiveList("Search Student:" + keyword, Student.class);
    }

    //COURSE OPERATIONS
    public boolean addCourse(Course course) {
        return sendAndReceiveBoolean(course);
    }
    
    //Delete course by ID
    public boolean deleteCourse(String courseId) {
        return sendAndReceiveBoolean("Delete Course:" + courseId);
    }

    //Search courses 
    public List<Course> searchCourses(String keyword) {
        return sendAndReceiveList("Search Course:" + keyword, Course.class);
    }

    public List<Course> retrieveCourses() {
        return sendAndReceiveList("Retrieve Courses", Course.class);
    }

    //ENROLMENT OPERATIONS
    public boolean addEnrolment(EnrolmentPOJO enrolment) {
        return sendAndReceiveBoolean(enrolment);
    }

    public List<EnrolmentPOJO> retrieveEnrolmentsForStudent(String studentId) {
        return sendAndReceiveList("Retrieve Enrolments:" + studentId, EnrolmentPOJO.class);
    }

    public boolean cancelEnrolment(String studentId, String courseId) {
        return sendAndReceiveBoolean("Cancel Enrolment:" + studentId + "," + courseId);
    }
 
    /**
     * Closes connection to the server
     */
    public void disconnect() {
        try {
            out.writeObject("Exit");
            out.flush();

            out.close();
            in.close();
            server.close();
            System.out.println("Disconnected from server.");
        } catch (IOException ioe) {
            System.out.println("IO Exception while closing: " + ioe.getMessage());
        }
    }

    public static void main(String[] args) {
        Client client = new Client();
        boolean response = client.sendAndReceiveBoolean("TestConnection");
        System.out.println("Server Response: " + response);

        // Disconnect
        client.disconnect();
    }


}
