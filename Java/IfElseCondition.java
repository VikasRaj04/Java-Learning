import java.util.Scanner;

public class IfElseCondition {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        System.out.print("\nEnter Your Age: ");
        int age = scan.nextInt();

        if(age >= 18){
            System.out.println("You are Eligible for Vote.");
        } else{
            System.out.println("Sorry, You are not Eligible for Vote");
        }

        scan.close();
    }
}
