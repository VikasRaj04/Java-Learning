import java.util.*;

public class  Loops{
    public static void main(String args[]){
        // FOR LOOP

        // for(int i = 0; i < 11; i++){
        //     System.out.print(i + " ");
        // }

        // WHILE LOOP

        // int i = 0;
        // while(i < 11){
        //     System.out.print(i + " ");
        //     i++;
        // }

        // DO-WHILE LOOP

        // int i = 0;
        // do{
        //     System.out.print(i + " ");
        //     i++;
        // }while(i < 11); 

        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        // SUM OF N NUMBER

        // int sum = 0;
        // for(int i = 0; i <= n; i++){
        //     sum = sum + i;
        // }

        // System.out.println(sum);


        // Table of N number

        for(int i = 1; i <=10; i++){
            System.out.println(n + " X " + i + " = " + n * i);
        }
    }
}