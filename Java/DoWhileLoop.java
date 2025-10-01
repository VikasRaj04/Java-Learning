import java.util.Scanner;

public class DoWhileLoop {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        do{
            System.out.println("\n---MENU---");
            System.out.println("1. Square");
            System.out.println("2. Rectangle");
            System.out.println("3. Triangle");
            System.out.println("4. Circle");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            if(choice == 1){
                System.out.print("Enter a side of square: ");
                float side = sc.nextFloat();

                System.out.println("Perimeter of Square: " + (4 * side));
                System.out.println("Area of Square: " + (side * side));
            } else if(choice == 2){
                System.out.print("Enter length of rectangle: ");
                float length = sc.nextFloat();
                System.out.print("Enter width of rectangle: ");
                float width = sc.nextFloat();

                System.out.println("Perimeter of Rectangle: " + (2 * (length + width)));
                System.out.println("Area of Rectangle: " + (length * width));
            } else if(choice == 3){
                System.out.print("Enter base of a triangle: ");
                float base = sc.nextFloat();
                System.out.print("Enter height of a triangle: ");
                float height = sc.nextFloat();

                System.out.println("Area of Triangle: " + (0.5 * base * height));

            } else if(choice == 4){
                System.out.print("Enter radius of a circle: ");
                float radius = sc.nextFloat();

                System.out.println("Area of Circle: " + (3.14 * radius * radius));
                System.out.println("Circumference of Circle: " + (2 * 3.14 * radius));
            } else if(choice == 5){
                System.out.println("Exiting Program...");
            } else{
                System.out.println("Invalid choice! Try again.");
            }
        }while(choice != 5);
        sc.close();
    }
}
