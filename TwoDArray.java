import java.util.Scanner;

public class TwoDArray {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        System.out.print("Enter rows and cols for matric: ");
        int rows = scan.nextInt();
        int cols = scan.nextInt();

        int numbers[][] = new int[rows][cols];
        
        for(int i = 0; i < rows; i++){
            for(int j = 0; j < cols; j++){
                System.out.print("Enter Number " + (i+1) + (j+1) + ": ");
                numbers[i][j] = scan.nextInt();
            }
        }

        System.out.print("Enter Number X: ");
        int x = scan.nextInt();

        for(int i = 0; i < rows; i++){
            for(int j = 0; j < cols; j++){
                // System.out.print(numbers[i][j] + " ");

                if(x == numbers[i][j]){
                    System.out.println("Number X Found at " + (i+1) + "," + (j+1));
                }
            }
            System.out.println();
        }
    }
}
