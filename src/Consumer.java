public class Consumer extends Thread {

    private final int id;
    private final TaskQueue fila;
    private final SystemStats stats;
    private final int atrasoMs;
    private final boolean verbose;

    public Consumer(int id, TaskQueue fila, SystemStats stats, int atrasoMs, boolean verbose) {
        super("Consumidor-" + id);
        this.id = id;
        this.fila = fila;
        this.stats = stats;
        this.atrasoMs = atrasoMs;
        this.verbose = verbose;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Task t = fila.take();
                if (t.isPoison()) {
                    break;
                }
                long resultado = t.processar();
                if (atrasoMs > 0) {
                    Thread.sleep(atrasoMs);
                }
                stats.registarProcessada(id, t);
                if (verbose) {
                    System.out.println("[" + getName() + "] tarefa " + t.getId()
                            + ": " + t.getValor() + "^2 = " + resultado);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}