import java.util.Scanner;

public class NestedIf {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        System.out.print("\nEnter your age: ");
        int age = scan.nextInt();

        System.out.print("Enter your nationality: ");
        String nationality = scan.next();

        // Nested if Condition
        if(age >= 18){
            if(nationality.equalsIgnoreCase("Indian")){
                System.out.println("You are eligible to Vote.");
            } else{
                System.out.println("Only Indian citizens to vote.");
            }
        } else{
            System.out.println("You are not eligible to vote");
        }

        scan.close();
    }
}
