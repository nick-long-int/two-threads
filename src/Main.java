import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final int MAX_VALUE = 13;
    private static final int COUNT_OF_THREADS = 2;
    private static volatile int evenCounter = 0;
    private static volatile int oddCounter = 1;
    private static final Object lock = new Object();

    public static void main(String[] args) {
        ExecutorService service = Executors.newFixedThreadPool(COUNT_OF_THREADS);

        //Нечетные
        service.execute(() -> {
            while (oddCounter <= MAX_VALUE) {
                synchronized (lock) {
                    try {
                        if(oddCounter > evenCounter) {
                            lock.wait();
                        }
                        //Чтобы 1 число в 1 секунду выводилось
                        Thread.sleep(1000);
                        System.out.println(Thread.currentThread().getName() + ": " + oddCounter);
                        oddCounter += 2;
                        lock.notify();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(e);
                    }
                }
            }
        });

        //Четные
        service.execute(() -> {
            while (evenCounter <= MAX_VALUE) {
                synchronized (lock) {
                    try {
                        if(evenCounter > oddCounter) {
                            lock.wait();
                        }
                        //Чтобы 1 число в 1 секунду выводилось
                        Thread.sleep(1000);
                        System.out.println(Thread.currentThread().getName() + ": " + evenCounter);
                        evenCounter += 2;
                        lock.notify();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(e);
                    }

                }
            }
        });

        service.shutdown();
        try {
            if (service.awaitTermination(5, TimeUnit.MINUTES)) {
                service.shutdownNow();
            }
        } catch (InterruptedException e) {
            service.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("End program...");
    }
}
