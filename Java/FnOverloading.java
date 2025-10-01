class Calculator{
    // Method with two integer parameters
    int add(int a, int b){
        return a + b;
    }

    // Method with three integer parameters
    int add(int a, int b, int c){
        return a + b + c;
    }

    // Method with two double parameters
    double add(double a, double b){
        return a + b;
    }

    // Method with String parameters  (concatenation)
    String add(String a, String b){
        return a + " " + b;
    }
}

public class FnOverloading {
    public static void main(String[] args) {
        Calculator calc = new Calculator();

        // Calling overloaded methods
        System.out.println("\nAddition of 2 integers (10 + 20) = " + calc.add(10, 20));
        System.out.println("Addition of 3 integers (5 + 10 + 15) = " + calc.add(5, 10, 15));
        System.out.println("Addition of 2 doubles (3.5 + 2.5) = " + calc.add(3.5, 2.5));
        System.out.println("Concatenation of Strings = " + calc.add("Hello", "BCA"));
    }
}
