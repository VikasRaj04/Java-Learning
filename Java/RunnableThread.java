// Program to create a thread using Runnable interface
class MyTask implements Runnable {
    private String taskName;

    // Constructor
    MyTask(String name) {
        this.taskName = name;
    }

    // Overriding run() method
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println(taskName + " - Count: " + i);
            try {
                Thread.sleep(500); // pause for half second
            } catch (InterruptedException e) {
                System.out.println(taskName + " interrupted.");
            }
        }
        System.out.println(taskName + " completed.");
    }
}

public class RunnableThread {
    public static void main(String[] args) {
        // Creating Runnable objects
        MyTask task1 = new MyTask("Thread A");
        MyTask task2 = new MyTask("Thread B");

        // Wrapping inside Thread objects
        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);

        // Starting threads
        t1.start();
        t2.start();

        System.out.println("\nMain thread finished starting other threads.");
    }
}