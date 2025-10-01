import java.util.Scanner;

public class ExceptionHandle {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try{
            System.out.print("\nEnter numerator: ");
            int num = sc.nextInt();

            System.out.print("Enter denominator: ");
            int den = sc.nextInt();

            // Division (may throw ArithmeticException)
            int result = num / den;
            System.out.println("Division Result = " + result);

            // Array operation (may thow ArrayIndexOutOfBoundsException)
            int[] arr = {10, 20, 30, 40, 50};
            System.out.print("Enter array index(0-4): ");
            int index = sc.nextInt();
            System.out.println("Element at index " + index + " = " + arr[index]);
        } 
        catch(ArithmeticException e){
            System.out.println("Error: Division by zero is not allowed!");
        }
        catch(ArrayIndexOutOfBoundsException e){
            System.out.println("Error: Invalid array index!");
        }
        catch(Exception e){
            System.out.println("General Error." + e);
        }
        finally{
            System.out.println("Program finished. Resources closed.");
            sc.close();
        }
    }
}
