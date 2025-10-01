class Animal{
    void sound(){
        System.out.println("Animal makes a sound");
    }
}

class Dog extends Animal{           
    // Overriding the parent class method
    @Override
    void sound(){
        System.out.println("\nDog barks");
    }
}

// Another child
class Cat extends Animal{
    @Override
    void sound(){
        System.out.println("Cat meows");
    }
}

public class FnOverriding {
    public static void main(String[] args) {
        Animal a;
        a = new Dog(); // Dog Object
        a.sound();  

        a = new Cat();  // Cat objects
        a.sound();  // Calls Cats version
    }
}
