import java.util.concurrent.Semaphore;

public class RaceDemo {

    static final int THREADS = 8;
    static final int INCREMENTOS = 5_000_000;

    static int contador = 0;
    static final Semaphore mutex = new Semaphore(1);

    public static void main(String[] args) throws InterruptedException {
        int esperado = THREADS * INCREMENTOS;
        System.out.println("Valor esperado: " + esperado);

        contador = 0;
        correr(false);
        System.out.println("Sem sincronizacao: " + contador
                + " (perdidos " + (esperado - contador) + ")");

        contador = 0;
        correr(true);
        System.out.println("Com sincronizacao: " + contador
                + " (perdidos " + (esperado - contador) + ")");
    }

    static void correr(boolean sincronizado) throws InterruptedException {
        Thread[] ts = new Thread[THREADS];
        for (int i = 0; i < THREADS; i++) {
            ts[i] = new Thread(() -> {
                try {
                    for (int k = 0; k < INCREMENTOS; k++) {
                        if (sincronizado) {
                            mutex.acquire();
                            contador++;
                            mutex.release();
                        } else {
                            contador++;
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        for (Thread t : ts) t.start();
        for (Thread t : ts) t.join();
    }
}