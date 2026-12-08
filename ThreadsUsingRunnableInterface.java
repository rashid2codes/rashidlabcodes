//SET 5.P7
class Even implements Runnable {
    public void run() {
        System.out.println(Thread.currentThread().getName());

        for (int i = 2; i <= 20; i += 2)
            System.out.println(i);
    }
}
class Odd implements Runnable {
    public void run() {
        System.out.println(Thread.currentThread().getName());

        for (int i = 1; i <= 20; i += 2)
            System.out.println(i);
    }
}

public class ThreadsUsingRunnableInterface {
    public static void main(String[] args) {
        Thread t1 = new Thread(new Even());
        Thread t2 = new Thread(new Odd());
        t1.start();
        t2.start();
    }
}
