

// Program to demonstrate Inter-thread Communication in Java
class SharedData {
    private int data;
    private boolean hasData = false;

    // Producer will put data
    synchronized void produce(int value) {
        while (hasData) {
            try {
                wait(); // wait until consumer consumes
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        data = value;
        hasData = true;
        System.out.println("Produced: " + value);
        notify(); // notify consumer
    }

    // Consumer will get data
    synchronized int consume() {
        while (!hasData) {
            try {
                wait(); // wait until producer produces
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        hasData = false;
        System.out.println("Consumed: " + data);
        notify(); // notify producer
        return data;
    }
}

// Producer Thread
class Producer extends Thread {
    private SharedData shared;

    Producer(SharedData shared) {
        this.shared = shared;
    }

    public void run() {
        for (int i = 1; i <= 5; i++) {
            shared.produce(i);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

// Consumer Thread
class Consumer extends Thread {
    private SharedData shared;

    Consumer(SharedData shared) {
        this.shared = shared;
    }

    public void run() {
        for (int i = 1; i <= 5; i++) {
            shared.consume();
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

// Main Class
public class InterThreadCommunication {
    public static void main(String[] args) {
        SharedData shared = new SharedData();
        System.out.println();
        Producer p = new Producer(shared);
        Consumer c = new Consumer(shared);

        p.start();
        c.start();
    }
}