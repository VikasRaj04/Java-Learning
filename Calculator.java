import java.util.*;

public class Calculator{
    public static void main(String args[]){
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter Number A: ");
        int a = sc.nextInt();

        System.out.println("Enter Operator (e.g: +, -, *, /): ");
        String op = sc.next();

        System.out.println("Enter Number B: ");
        int b = sc.nextInt();

        int result;

        switch(op){
            case "+": result = a + b;
            System.out.println(result);
            break;
            case "-": result = a - b;
            System.out.println(result);
            break;
            case "*": result = a * b;
            System.out.println(result);
            break;    
            case "/": result = a / b;
            System.out.println(result);
            break;
            default: System.out.println("Invalid Operator");
        }
    }
}

