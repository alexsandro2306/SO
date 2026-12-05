public class Task {

    public static final int POISON_ID = -1;

    private final int id;
    private final int valor;

    public Task(int id, int valor) {
        this.id = id;
        this.valor = valor;
    }

    public static Task poison() {
        return new Task(POISON_ID, 0);
    }

    public boolean isPoison() {
        return id == POISON_ID;
    }

    public int getId() {
        return id;
    }

    public int getValor() {
        return valor;
    }

    public long processar() {
        return (long) valor * valor;
    }
}