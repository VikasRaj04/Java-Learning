import java.util.*;

// Class Definition - 17
class Car{
    String brand;
    String model;
    int year;

    // Constructor
    Car(String b, String m, int y){
        brand = b;
        model = m;
        year = y;
    }

    // Methods to display car details
    void displayDetails(){
        System.out.println("Car Brand: " + brand);
        System.out.println("Car Model: " + model);
        System.out.println("Car Year: " + year);
        System.out.println("-------------------");
    }
}    

public class CarInformation {
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Car>cars = new ArrayList<>();
        System.out.print("\nEnter number of cars you want to add: ");
        int n = sc.nextInt();
        sc.nextLine();

        // input for n objects
        for(int i = 1; i <= n; i++){
            System.out.println("\nEnter details of Car " + i + ": ");
            System.out.print("Brand: ");
            String brand = sc.nextLine();

            System.out.print("Model: ");
            String model = sc.nextLine();

            System.out.print("Year: ");
            int year = sc.nextInt();
            sc.nextLine();

            // create object and add to list
            cars.add(new Car(brand, model, year));
        }

        // Display all car details
        System.out.println("\n---- Car Information ---");
        for(Car c : cars){
            c.displayDetails();
        }

        sc.close();
    }
}
