public class Main {

    public static void main(String[] args) throws InterruptedException {
        if (args.length < 4) {
            System.out.println("Uso: java -cp bin Main <produtores> <consumidores> "
                    + "<tarefas> <capacidade> [atrasoMs] [verbose]");
            return;
        }

        int numProdutores, numConsumidores, totalTarefas, capacidade, atrasoMs;
        boolean verbose;
        try {
            numProdutores   = Integer.parseInt(args[0]);
            numConsumidores = Integer.parseInt(args[1]);
            totalTarefas    = Integer.parseInt(args[2]);
            capacidade      = Integer.parseInt(args[3]);
            atrasoMs = args.length > 4 ? Integer.parseInt(args[4]) : 0;
            verbose  = args.length > 5 ? Boolean.parseBoolean(args[5]) : true;
        } catch (NumberFormatException e) {
            System.out.println("Parametros invalidos: " + e.getMessage());
            return;
        }
        if (numProdutores < 1 || numConsumidores < 1 || totalTarefas < 1
                || capacidade < 1 || atrasoMs < 0) {
            System.out.println("Todos os parametros tem de ser >= 1 (atrasoMs >= 0).");
            return;
        }

        TaskQueue fila = new TaskQueue(capacidade);
        SystemStats stats = new SystemStats(numConsumidores, totalTarefas);

        Producer[] produtores = new Producer[numProdutores];
        int base = totalTarefas / numProdutores;
        int resto = totalTarefas % numProdutores;
        for (int i = 0; i < numProdutores; i++) {
            int quantas = base + (i < resto ? 1 : 0);
            produtores[i] = new Producer(i, quantas, fila, stats);
        }
        Consumer[] consumidores = new Consumer[numConsumidores];
        for (int i = 0; i < numConsumidores; i++) {
            consumidores[i] = new Consumer(i, fila, stats, atrasoMs, verbose);
        }

        long inicio = System.nanoTime();
        for (Consumer c : consumidores) c.start();
        for (Producer p : produtores) p.start();

        for (Producer p : produtores) p.join();
        for (int i = 0; i < numConsumidores; i++) fila.put(Task.poison());
        for (Consumer c : consumidores) c.join();
        long fim = System.nanoTime();
        double tempoMs = (fim - inicio) / 1_000_000.0;

        int[] porConsumidor = stats.getPorConsumidor();
        boolean ok = stats.getProduzidas() == totalTarefas
                && stats.getProcessadas() == totalTarefas
                && stats.getDuplicadas() == 0;

        System.out.println();
        System.out.println("===== Resumo =====");
        System.out.println("Produtores: " + numProdutores + "  Consumidores: " + numConsumidores
                + "  Tarefas: " + totalTarefas + "  Capacidade: " + capacidade
                + "  Atraso: " + atrasoMs + " ms");
        System.out.println("Tarefas produzidas : " + stats.getProduzidas());
        System.out.println("Tarefas processadas: " + stats.getProcessadas());
        System.out.println("Duplicadas         : " + stats.getDuplicadas());
        for (int i = 0; i < numConsumidores; i++) {
            System.out.println("  Consumidor " + i + ": " + porConsumidor[i] + " tarefas");
        }
        System.out.printf("Tempo total        : %.2f ms%n", tempoMs);
        System.out.println("Verificacao        : " + (ok ? "OK" : "FALHOU"));
    }
}