import java.util.Random;

public class Producer extends Thread {

    private final int numTarefas;
    private final TaskQueue fila;
    private final SystemStats stats;
    private final Random random;

    public Producer(int id, int numTarefas, TaskQueue fila, SystemStats stats) {
        super("Produtor-" + id);
        this.numTarefas = numTarefas;
        this.fila = fila;
        this.stats = stats;
        this.random = new Random(1000 + id);
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < numTarefas; i++) {
                Task t = new Task(stats.novoId(), 1 + random.nextInt(100));
                fila.put(t);
                stats.registarProduzida();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}