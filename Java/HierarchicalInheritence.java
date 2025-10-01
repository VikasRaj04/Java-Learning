class Shape{
    void display(){
        System.out.println("This is a Shape.");
    }
}

// Child 1
class Circle extends Shape{
    double radius;

    Circle(double r){
        radius = r;
    }

    void area(){
        double a = Math.PI*radius*radius;
        System.out.println("Area of Circle = " + a);
    }
}

// child 2
class Rectangle extends Shape{
    int length, width;
    Rectangle(int l, int w){
        length = l;
        width = w;
    }

    void area(){
        int a = length * width;
        System.out.println("Area of Rectangle = " + a);
    }
}

// child 3
class Triangle extends Shape{
    int base, height;
    Triangle(int b, int h){
        base = b;
        height = h;
    }

    void area(){
        double a = 0.5 * base * height;
        System.out.println("Area of Triangle = " + a);
    }
}

public class HierarchicalInheritence {
    public static void main(String[] args) {
        Circle c = new Circle(5);
        Rectangle r = new Rectangle(4, 6);
        Triangle t = new Triangle(4, 3);

        System.out.println("\n--- Hierarchical Inheritence Example ---");
        c.display();
        c.area();

        r.display();
        r.area();

        t.display();
        t.area();
    }
}
