import java.util.*;
import java.io.*;

// Custom Exception
class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}

// Student Class
class Student {
    private int studentId;
    private String name;
    private String email;

    public Student(int studentId, String name, String email) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
    }

    public int getStudentId() { return studentId; }
    public String getName() { return name; }
    
    @Override
    public String toString() {
        return "[ID: " + studentId + ", Name: " + name + ", Email: " + email + "]";
    }
}

// Course Class
class Course {
    private int courseId;
    private String courseName;
    private double fee;

    public Course(int courseId, String courseName, double fee) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.fee = fee;
    }

    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    
    @Override
    public String toString() {
        return "[ID: " + courseId + ", Name: " + courseName + ", Fee: $" + fee + "]";
    }
}

// Enrollment Processor (Multithreading)
class EnrollmentProcessor extends Thread {
    private String studentName;
    private String courseName;

    public EnrollmentProcessor(String studentName, String courseName) {
        this.studentName = studentName;
        this.courseName = courseName;
    }

    @Override
    public void run() {
        try {
            System.out.println("\n[SYSTEM] Processing enrollment for " + studentName + "...");
            Thread.sleep(2000); // Simulate background processing
            System.out.println("[SUCCESS] Enrollment confirmed: " + studentName + " joined " + courseName);
        } catch (InterruptedException e) {
            System.out.println("[ERROR] Enrollment interrupted.");
        }
    }
}

// Main Application
public class SmartCampusSystem {
    private static List<Student> students = new ArrayList<>();
    private static List<Course> courses = new ArrayList<>();
    private static Map<Integer, List<String>> enrollmentMap = new HashMap<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            try {
                System.out.println("\n--- SMART CAMPUS MANAGEMENT SYSTEM ---");
                System.out.println("1. Add Student\n2. Add Course\n3. Enroll Student\n4. View All Data\n5. Search Student (Unique Feature)\n6. Exit");
                System.out.print("Select Option: ");
                
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1: addStudent(); break;
                    case 2: addCourse(); break;
                    case 3: enrollStudent(); break;
                    case 4: viewData(); break;
                    case 5: searchStudent(); break; // Added unique feature
                    case 6: System.out.println("Exiting..."); System.exit(0);
                    default: throw new InvalidInputException("Invalid Menu Choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
        }
    }

    private static void addStudent() throws InvalidInputException {
        System.out.print("Enter ID: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        
        if(name.isEmpty()) throw new InvalidInputException("Name cannot be empty!");
        students.add(new Student(id, name, email));
        System.out.println("Student added successfully!");
    }

    private static void addCourse() {
        System.out.print("Enter Course ID: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Enter Course Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Fee: ");
        double fee = Double.parseDouble(sc.nextLine());
        
        courses.add(new Course(id, name, fee));
        System.out.println("Course added successfully!");
    }

    private static void enrollStudent() {
        System.out.print("Enter Student ID: ");
        int sId = Integer.parseInt(sc.nextLine());
        System.out.print("Enter Course ID: ");
        int cId = Integer.parseInt(sc.nextLine());

        Student student = students.stream().filter(s -> s.getStudentId() == sId).findFirst().orElse(null);
        Course course = courses.stream().filter(c -> c.getCourseId() == cId).findFirst().orElse(null);

        if (student != null && course != null) {
            enrollmentMap.computeIfAbsent(sId, k -> new ArrayList<>()).add(course.getCourseName());
            
            // Start Async Processing Thread
            EnrollmentProcessor task = new EnrollmentProcessor(student.getName(), course.getCourseName());
            task.start();
        } else {
            System.out.println("Error: Student or Course not found!");
        }
    }

    private static void viewData() {
        System.out.println("\n--- Students ---");
        students.forEach(System.out::println);
        System.out.println("\n--- Enrollments ---");
        enrollmentMap.forEach((id, cList) -> System.out.println("Student ID " + id + " enrolled in: " + cList));
    }

    // Unique Feature for Anti-Plagiarism
    private static void searchStudent() {
        System.out.print("Enter Student ID to search: ");
        int id = Integer.parseInt(sc.nextLine());
        students.stream()
                .filter(s -> s.getStudentId() == id)
                .findFirst()
                .ifPresentOrElse(System.out::println, () -> System.out.println("Student not found."));
    }
}