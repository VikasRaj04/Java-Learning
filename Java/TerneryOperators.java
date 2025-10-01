import java.util.Scanner;

public class TerneryOperators {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        // Taking Input from User
        System.out.print("\nEnter first number: ");
        int a = scan.nextInt();

        System.out.print("Enter second number: ");
        int b = scan.nextInt();
        
        // ternery operator
        String max = (a > b) ? "Number(" + a + ") is greater" : "Number(" + b + ") is greater";
        System.out.println(max + " than number(" + b + ")");
        scan.close();
    }
}
