import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final int COUNT_OF_THREADS = 2;
    private static volatile int counter = 0;
    private static final Object lock = new Object();

    public static void main(String[] args) {
        ExecutorService service = Executors.newFixedThreadPool(COUNT_OF_THREADS);

        service.execute(() -> {
            synchronized (lock) {
                while (true) {
                    if (counter % 2 != 0) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    try {
                        Thread.sleep(1000);
                        counter++;
                        System.out.println(Thread.currentThread().getName() + ": " + counter);
                        lock.notify();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });


        service.execute(() -> {
            synchronized (lock) {
                while (true) {
                    if (counter % 2 != 1) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }

                    try {
                        Thread.sleep(1000);
                        counter++;
                        System.out.println(Thread.currentThread().getName() + ": " + counter);
                        lock.notify();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }

                }
            }
        });

        try {
            service.awaitTermination(5, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            service.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
