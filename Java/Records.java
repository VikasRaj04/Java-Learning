import college.Student;

public class Records {
    public static void main(String[] args) {
        // Creating object of Student from package
        Student s1 = new Student(101, "Ankit Sharma", 87.5);
        Student s2 = new Student(102, "Neha Verma", 92.0);

        // Displaying Student Details
        s1.displayDetails();
        System.out.println();
        s2.displayDetails();
    }
}
