import java.awt.Point;
import java.util.Random;
import java.util.concurrent.BlockingQueue;

// создание клиентов и добавление в очередь
public class ClientGenerator implements Runnable {

    private final BlockingQueue<ClientRequest> requestsQueue;
    private final Random random = new Random();
    private final int citySize; // размер города можно поменять

    public ClientGenerator(BlockingQueue<ClientRequest> requestsQueue, int citySize) {
        this.requestsQueue = requestsQueue;
        this.citySize = citySize;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Point start = createRandomPoint();
                Point destination = createRandomPoint();
                ClientRequest request = ClientRequest.create(start, destination);

                System.out.printf("Generator: created new %s.%n", request);

                // кладем в очередь
                requestsQueue.put(request);

                // клиенты будут появляться случайно от 1 до 4 секунд
                Thread.sleep(random.nextInt(3000) + 1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Gen end.");
        }
    }

    // случайная точка в квадраде со стороной citySize*2
    private Point createRandomPoint() {
        int x = random.nextInt(citySize * 2) - citySize;
        int y = random.nextInt(citySize * 2) - citySize;
        return new Point(x, y);
    }
}
