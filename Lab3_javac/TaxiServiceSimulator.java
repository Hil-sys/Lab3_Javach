import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TaxiServiceSimulator {
    // все параметры можно тут менять
    private static final int NUMBER_OF_TAXIS = 3;
    private static final int CITY_SIZE = 10;
    private static final int QUEUE_CAPACITY = 10;

    public static void main(String[] args) {
        System.out.println("Taxi server starting");

        // общая очередь
        BlockingQueue<ClientRequest> requestsQueue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);

        List<Taxi> taxis = new ArrayList<>();
        Dispatcher dispatcher = new Dispatcher(requestsQueue, taxis);

        // шедевральное создание такси с помощью IntStream
        List<Taxi> createdTaxis = IntStream.rangeClosed(1, NUMBER_OF_TAXIS)
                                           .mapToObj(id -> new Taxi(id, dispatcher))
                                           .collect(Collectors.toList());
        taxis.addAll(createdTaxis);

        ClientGenerator clientGenerator = new ClientGenerator(requestsQueue, CITY_SIZE);


        // запускаем все в разных потоках
        System.out.println("\nStarts.");
        Thread dispatcherThread = new Thread(dispatcher);
        dispatcherThread.start();

        Thread clientGeneratorThread = new Thread(clientGenerator);
        clientGeneratorThread.start();

        List<Thread> taxiThreads = taxis.stream()
                                        .map(Thread::new)
                                        .peek(Thread::start) // Запускаем каждый поток
                                        .collect(Collectors.toList());


        // завершение по Ctrl + C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nThe end of server");
            clientGeneratorThread.interrupt();
            dispatcherThread.interrupt();
            taxiThreads.forEach(Thread::interrupt);
        }));
    }
}
