import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final int MAX_VALUE = 10;
    private static final int COUNT_OF_THREADS = 2;
    private static volatile int counter = 0;
    private static final Object lock = new Object();

    public static void main(String[] args) {
        ExecutorService service = Executors.newFixedThreadPool(COUNT_OF_THREADS);

        service.execute(() -> {
            while (true) {
                synchronized (lock) {
                    if (counter % 2 != 0) {
                        try {
                            if (counter >= MAX_VALUE) {
                                return;
                            }
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    try {
                        Thread.sleep(1000);
                        if (counter >= MAX_VALUE) {
                            return;
                        }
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
            while (true) {
                synchronized (lock) {
                    if (counter % 2 != 1) {
                        try {
                            if (counter >= MAX_VALUE) {
                                return;
                            }
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }

                    try {
                        Thread.sleep(1000);
                        if (counter >= MAX_VALUE) {
                            return;
                        }
                        counter++;
                        System.out.println(Thread.currentThread().getName() + ": " + counter);
                        lock.notify();
                    } catch (InterruptedException e) {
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
