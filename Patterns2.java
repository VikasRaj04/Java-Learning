public class Patterns2 {
    public static void main(String args[]){
        int n = 4;

        // // Butterfly 
        // // Upper Half
        // for(int i=1; i <= n; i++){
        //     // 1st part
        //     for(int j = 1; j <= i; j++){
        //         System.out.print('*');
        //     }

        //     // spaces
        //     int spaces = 2 * (n-i);
        //     for(int j = 1; j <= spaces; j++){
        //         System.out.print(" ");
        //     }

        //     // 2nd part
        //     for(int j=1; j<=i; j++){
        //         System.out.print("*");
        //     }

        //     System.out.println();
        // }

        // // lower half
        // // Upper Half
        // for(int i=n; i >= 1; i--){
        //     // 1st part
        //     for(int j = 1; j <= i; j++){
        //         System.out.print('*');
        //     }

        //     // spaces
        //     int spaces = 2 * (n-i);
        //     for(int j = 1; j <= spaces; j++){
        //         System.out.print(" ");
        //     }

        //     // 2nd part
        //     for(int j=1; j<=i; j++){
        //         System.out.print("*");
        //     }

        //     System.out.println();
        // }




        // Solid Rhombus
        // for(int i = 1; i <= n; i++){
        //     for(int j = 1; j <= n - i; j++){
        //         System.out.print(" ");
        //     }
        //     for(int j = 1; j <= n; j++){
        //         System.out.print("*"+ ' ');
        //     }
        //     System.out.println();
        // }

        // Number Pyramid

        // for(int i = 1; i <= n; i++){
        //     int spaces = n - i;
        //     for(int j = 1; j <= spaces; j++){
        //         System.out.print(" ");
        //     }
        //     for(int j = 1; j <= i; j++){
        //         System.out.print(i+" ");
        //     }
        //     System.out.println();
        // }
        

        // Palindromic pattern

        // for(int i = 1; i <= n; i++){
        //     for(int j = 1; j <= n - i; j++){
        //         System.out.print(" ");
        //     }
        //     for(int j = i; j >= 1; j--){
        //         System.out.print(j);
        //     }
        //     for(int j = 2; j <= i; j++){
        //         System.out.print(j);
        //     }
        //     System.out.println();
        // }

        // Diamond 
        for(int i = 1; i <= n; i++){
            for(int j = 1; j <= n -i ; j++){
                System.out.print(" ");
            }
            for(int j = 1; j <= 2 * i - 1; j++){
                System.out.print("*");
            }
            System.out.println();
        }
        for(int i = n; i >= 1; i--){
            for(int j = 1; j <= n -i ; j++){
                System.out.print(" ");
            }
            for(int j = 1; j <= 2 * i - 1; j++){
                System.out.print("*");
            }
            System.out.println();
        }
    }
}
