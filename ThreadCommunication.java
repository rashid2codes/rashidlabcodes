//SET 5.P9


class Buffer {
    int value;
    boolean available = false;

    synchronized void produce(int n) throws InterruptedException {
        while (available)
            wait();

        value = n;
        System.out.println("Produced: " + n);

        available = true;
        notify();
    }

    synchronized void consume() throws InterruptedException {
        while (!available)
            wait();

        System.out.println("Consumed: " + value);

        available = false;
        notify();
    }
}

public class ThreadCommunication {
    public static void main(String[] args) {

        Buffer b = new Buffer();

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++)
                    b.produce(i);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++)
                    b.consume();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();
    }
}
