class Rectangle{
    int length, width;

    // Constructor
    Rectangle(int l, int w){
        length = l;
        width = w;
    }

    // method to calculate area
    int getArea(){
        return length * width;
    }

    int getPerimeter(){
        return 2 * (length + width);
    }
}

public class Constructor {
    public static void main(String[] args) {
        Rectangle r1 = new Rectangle(10, 5);
        Rectangle r2 = new Rectangle(7, 3);

        // Displaying result
        System.out.println("\n--- Rectangle 1 ---");
        System.out.println("Area = " + r1.getArea());
        System.out.println("Parimeter = " + r1.getPerimeter());

        System.out.println("\n--- Rectangle 2 ---");
        System.out.println("Area = " + r2.getArea());
        System.out.println("Perimeter = " + r2.getPerimeter());
    }
}
