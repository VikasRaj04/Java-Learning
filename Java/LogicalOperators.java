import java.util.Scanner;
public class LogicalOperators {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        // Taking Input from User
        System.out.print("\nEnter first number: ");
        int a = scan.nextInt();
        System.out.print("Enter second number: ");
        int b = scan.nextInt();

        // Logical AND (true if both conditions true)
        if(a > 0 && b > 0){
            System.out.println("Both numbers are positive.");
        }else{
            System.out.println("At least one number is not positive.");
        }

        // Logical OR (true if any condition is true)
        if(a % 2 == 0 || b % 2 == 0){
            System.out.println("At least one number is Even.");
        } else{
            System.out.println("Both numbers are odd.");
        }

        // Logical NOT
        boolean check = (a == b);
        System.out.println("a == b is " + check);
        System.out.println("!(a == b) is " + !check);

        scan.close();
    }
}
