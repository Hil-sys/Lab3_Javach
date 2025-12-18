import java.util.List;
import java.util.concurrent.BlockingQueue;

// распределение заказов в отдельном потоке
public class Dispatcher implements Runnable {

    private final BlockingQueue<ClientRequest> requestsQueue;
    private final List<Taxi> taxis;

    public Dispatcher(BlockingQueue<ClientRequest> requestsQueue, List<Taxi> taxis) {
        this.requestsQueue = requestsQueue;
        this.taxis = taxis;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                // ждем новый заказ
                ClientRequest request = requestsQueue.take();
                System.out.printf("Dispatcher: got %s. We are searching for taxi...%n", request);
                boolean assigned = false;
                while (!assigned && !Thread.currentThread().isInterrupted()) {
                    // синхронизируемся чтобы избежать "гоонки данных"
                    synchronized (taxis) {
                        for (Taxi taxi : taxis) { // все в порядке очереди.
                            if (taxi.isFree()) {
                                taxi.assignOrder(request);
                                assigned = true;
                                System.out.printf("Dispatcher: %s, Taxi #%d.%n", request, taxi.getId());
                                break;
                            }
                        }
                    }

                   // если нет свободных машин, делаем небольшую паузу
                    if (!assigned) {
                        Thread.sleep(100);
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Disp end.");
        }
    }

    // показывает что такси свободно
    public void notifyOrderCompleted(Taxi taxi) {
        System.out.printf("Dispatcher: Taxi #%d now free.%n", taxi.getId());
    }
}
