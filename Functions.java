
import java.util.Scanner;

public class Functions {

    public static void printMyName(String name) {
        System.out.print("Your Name is " + name);
    }

    public static int calculateSum(int a, int b) {
        int sum = a + b;
        return sum;
    }

    public static int factorial(int n) {
        if (n < 0) {
            System.out.println("Invalid Number");
        }

        int factorial = 1;
        for (int i = 1; i <= n; i++) {
            factorial *= i;
        }
        return factorial;
    }

    public static void main(String args[]) {
        Scanner sc = new Scanner(System.in);
        // System.out.print("Enter your Name: ");
        // String name = sc.next();

        // int a = sc.nextInt();
        // int b = sc.nextInt();
        int n = sc.nextInt();

        // printMyName(name);
        // int sum = calculateSum(a, b);
        // System.out.println("Sum is: " + sum);
        System.out.println(factorial(n));
    }
}
