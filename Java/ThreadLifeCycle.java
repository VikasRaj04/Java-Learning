
// Program to demonstrate Life Cycle of Threads in Java
class MyThread extends Thread {
    private String threadName;

    MyThread(String name) {
        this.threadName = name;
    }

    // run() method
    public void run() {
        System.out.println(threadName + " is in RUNNING state.");

        try {
            for (int i = 1; i <= 3; i++) {
                System.out.println(threadName + " is working... step " + i);
                Thread.sleep(1000); // moves thread to TIMED_WAITING state
            }
        } catch (InterruptedException e) {
            System.out.println(threadName + " was interrupted.");
        }

        System.out.println(threadName + " has finished and is in TERMINATED state.");
    }
}

public class ThreadLifeCycle {
    public static void main(String[] args) {
        System.out.println("\nCreating two threads (NEW state).");

        MyThread t1 = new MyThread("Thread-1");
        MyThread t2 = new MyThread("Thread-2");

        System.out.println("Starting threads (RUNNABLE state).");
        t1.start();
        t2.start();

        try {
            System.out.println("Main thread is waiting for child threads to complete.");
            t1.join(); // main thread waits until t1 finishes
            t2.join(); // main thread waits until t2 finishes
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted.");
        }

        System.out.println("Both threads completed. Main thread exiting.");
    }
}