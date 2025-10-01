import java.util.Scanner;

public class Array {
    public static void main(String[] args) {
        // int[] marks = new int[3];
        // int marks[] = new int[3];
        // marks[0] = 97;
        // marks[1] = 98;
        // marks[2] = 95;

        // int marks[] = {97, 98, 95};

        // for(int i = 0; i <3; i++){
        //     System.out.println(marks[i]);
        // }

        Scanner scan = new Scanner(System.in);
        System.out.print("Enter Size of Array: ");
        int size = scan.nextInt();

        int[] numbers = new int[size];

        for(int i = 0; i < size; i++){
            System.out.print("Enter Value in Array for index Number " + i + ": ");
            numbers[i] = scan.nextInt();
        }

        System.out.print("Enter value to be Search...: ");
        int x = scan.nextInt();

        for(int i = 0; i < numbers.length; i++){
            if(numbers[i] == x){
                System.out.println(x + " Found at index " + i);
            }
        }

        // for(int i = 0; i < size; i++){
        //     System.out.println(numbers[i]);
        // }
    }
}
