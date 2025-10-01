import java.util.Scanner;

public class IfCondition {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        System.out.print("\nPlease Enter your Roll No.: ");
        int rollNo = scan.nextInt();

        System.out.print("Enter your Name: ");
        String name = scan.next();

        System.out.print("Enter your obtained marks(%) : ");
        float marks = scan.nextFloat();


        if(marks >= 33){
            System.out.println("Congrats! You are Promoted in the next class.");

            System.out.println();
            System.out.println("----STUDENT INFORMATION---");
            System.out.println("Roll No: " + rollNo);
            System.out.println("Student Name: " + name);
            System.out.println("Obtained Marks: " + marks + "%");
            System.out.println("Result Pass");
        }
        scan.close();
    }
}
