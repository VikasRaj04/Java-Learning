import java.util.Scanner;

public class SwitchStatements {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        String name = "Rakesh Sharma";
        double bankBalance = 2500.95; // Initial Balance
        long atmPin = 1234;
        long acNum = 7674736617L;

        System.out.println("\nWelcome to the City Bank ATM");
        System.out.println("Choose an Option");
        System.out.println("1. Check Bank Balance");
        System.out.println("2. Deposit");
        System.out.println("3. Withdrawal");
        System.out.println("4. Change ATM PIN");
        System.out.println("5. Cancel");
        System.out.print("Enter your option here: ");
        int option = scan.nextInt();

        switch (option) {
            case 1:
                System.out.println("Account Holder Name: " + name);
                System.out.println("Account Number: " + acNum);
                System.out.println("Your Bank Balance is: ");
                System.out.println(bankBalance);
                break;

            case 2:
                System.out.println("Account Holder Name: " + name);
                System.out.println("Account Number: " + acNum);
                System.out.println("Do you want to proceed?");
                System.out.print("Enter yes or no: ");
                String confirm = scan.next();

                if (confirm.equalsIgnoreCase("Yes") || confirm.equalsIgnoreCase("Y")) {
                    System.out.print("Enter Deposit Ammount: ");
                    double deposit = scan.nextDouble();

                    System.out.println("Cash Deposited Successfully.");
                    System.out.println("Current Bank Balance is: " + (bankBalance + deposit));
                }
                break;

            case 3:
                System.out.println("Account Holder Name: " + name);
                System.out.println("Account Number: " + acNum);

                System.out.print("Enter Withdrawal Ammount: ");
                double withdraw = scan.nextDouble();

                if (bankBalance >= withdraw) {
                    System.out.println("Cash Withdrawal Successfully.");
                    System.out.println("Bank Balance after Withdrawal is: " + (bankBalance - withdraw));
                } else {
                    System.out.println("Bank Balance is Low");
                }
                break;

            case 4:
                System.out.print("Enter Old PIN: ");
                long oldPin = scan.nextLong();

                if (oldPin == atmPin) {
                    System.out.print("Enter New PIN: ");
                    atmPin = scan.nextLong();

                    System.out.println("ATM Pin Changed Successfully.");
                    System.out.println("New PIN is: " + atmPin);
                } else {
                    System.out.println("Old ATM Pin is incorrect. Please Try Again.");
                }
                break;

            case 5:
                System.out.println("Operation Cancelled Successfully.");
                break;

            default:
                System.out.println("Invalid Option. Please Choose Correct Option");
                break;
        }

        System.out.println("=== Thanks for using City ATM ===");
        scan.close();
    }
}
