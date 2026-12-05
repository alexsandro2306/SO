import java.util.concurrent.Semaphore;

public class TaskQueue {

    private final Task[] buffer;
    private final int capacidade;
    private int entrada = 0;
    private int saida = 0;

    private final Semaphore mutex = new Semaphore(1);
    private final Semaphore vazios;
    private final Semaphore cheios = new Semaphore(0);

    public TaskQueue(int capacidade) {
        this.capacidade = capacidade;
        this.buffer = new Task[capacidade];
        this.vazios = new Semaphore(capacidade);
    }

    public void put(Task t) throws InterruptedException {
        vazios.acquire();
        mutex.acquire();
        buffer[entrada] = t;
        entrada = (entrada + 1) % capacidade;
        mutex.release();
        cheios.release();
    }

    public Task take() throws InterruptedException {
        cheios.acquire();
        mutex.acquire();
        Task t = buffer[saida];
        buffer[saida] = null;
        saida = (saida + 1) % capacidade;
        mutex.release();
        vazios.release();
        return t;
    }
}