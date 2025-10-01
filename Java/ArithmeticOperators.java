import java.util.Scanner;

public class ArithmeticOperators {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        System.out.print("\nEnter first number: ");
        int a = scan.nextInt();

        System.out.print("Enter second number: ");
        int b = scan.nextInt();

        // Performing arithmetic operations
        int sum = a + b;    // Addition
        int difference = a - b;     // Subtraction
        int product = a * b;    // Multiplication
        int quotient = a / b;   // Division
        int remainder = a % b;  // Modules

        // Displaying Results
        System.out.println("\n----ARITHMETIC OPERATIONS----");
        System.out.println("Addition (a + b) = " + sum);
        System.out.println("Subtraction (a - b) = " + difference);
        System.out.println("Multiplication (a * b) = " + product);
        System.out.println("Division (a / b) = " + quotient);
        System.out.println("Modules (a % b) = " + remainder);

        scan.close();
    }
}
