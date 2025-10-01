interface Sports {
    void play();
}

interface Study {
    void read();
}

class Student implements Sports, Study{
    String name;
    Student(String n){
        name = n;
    }

    public void play(){
        System.out.println(name + " plays football.");
    }

    public void read(){
        System.out.println(name + " studies Java Programming.");
    }
}

public class MultipleInheritence {
    public static void main(String[] args) {
        Student s1 = new Student("Rahul");
        System.out.println("\n--- Student Activities ---");
        s1.play();
        s1.read();
    }
}
