import java.util.concurrent.Semaphore;

public class SystemStats {

    private final Semaphore mutex = new Semaphore(1);

    private int proximoId = 1;
    private int produzidas = 0;
    private int processadas = 0;
    private int duplicadas = 0;
    private final int[] porConsumidor;
    private final boolean[] jaProcessada;

    public SystemStats(int numConsumidores, int totalTarefas) {
        this.porConsumidor = new int[numConsumidores];
        this.jaProcessada = new boolean[totalTarefas + 1];
    }

    public int novoId() throws InterruptedException {
        mutex.acquire();
        try {
            return proximoId++;
        } finally {
            mutex.release();
        }
    }

    public void registarProduzida() throws InterruptedException {
        mutex.acquire();
        try {
            produzidas++;
        } finally {
            mutex.release();
        }
    }

    public void registarProcessada(int consumidorId, Task t) throws InterruptedException {
        mutex.acquire();
        try {
            processadas++;
            porConsumidor[consumidorId]++;
            if (jaProcessada[t.getId()]) {
                duplicadas++;
            } else {
                jaProcessada[t.getId()] = true;
            }
        } finally {
            mutex.release();
        }
    }

    public int getProduzidas()      { return produzidas; }
    public int getProcessadas()     { return processadas; }
    public int getDuplicadas()      { return duplicadas; }
    public int[] getPorConsumidor() { return porConsumidor; }
}