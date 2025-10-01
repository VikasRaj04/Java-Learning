class Person{
    String name;
    int age;

    void setDetails(String n, int a){
        name = n;
        age = a;
    }

    void displayDetails(){
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
    }
}

// Child class (inherits person)
class Student extends Person{
    int rollNo;
    double marks;

    void setStudentDetails(String n, int a, int r, double m){
        setDetails(n, a);   // calling parent method
        rollNo = r;
        marks = m;
    }

    void displayStudentDetails(){
        displayDetails();   // calling parent method
        System.out.println("Roll No: " + rollNo);
        System.out.println("Marks: " + marks);
    }
}

public class SingleInheritence {
    public static void main(String[] args) {
        Student s1 = new Student();

        // setting details
        s1.setStudentDetails("Vikas", 20, 7236, 80);

        // displaying
        System.out.println("\n--- Student Information ---");
        s1.displayStudentDetails();
    }
}
