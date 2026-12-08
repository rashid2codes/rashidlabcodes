//SET 5.P6
class First extends Thread {
    public void run() {
        System.out.println(getName());

        for (int i = 1; i <= 10; i++)
            System.out.println(i);
    }
}

class Second extends Thread {
    public void run() {
        System.out.println(getName());

        for (int i = 10; i >= 1; i--)
            System.out.println(i);
    }
}

public class ThreadsPair {
    public static void main(String[] args) {

        First t1 = new First();
        Second t2 = new Second();

        t1.start();
        t2.start();
    }
}