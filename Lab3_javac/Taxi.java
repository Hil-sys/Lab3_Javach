import java.awt.Point;
import java.util.concurrent.atomic.AtomicReference;

// класс Taxi идет как отдельный поток
public class Taxi implements Runnable {

    private final int id;
    private final Dispatcher dispatcher;
    private final AtomicReference<TaxiState> state;
    private volatile ClientRequest currentRequest;

    public Taxi(int id, Dispatcher dispatcher) {
        this.id = id;
        this.dispatcher = dispatcher;
        this.state = new AtomicReference<>(TaxiState.FREE);
        System.out.printf("Taxi #%d created.%n", id);
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            synchronized (this) {
                while (currentRequest == null) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.out.printf("End");
                        return;
                    }
                }
            }

            processRequest();
        }
    }

    // метод вызывается диспетчером
    public void assignOrder(ClientRequest request) {
        synchronized (this) {
            if (state.get() == TaxiState.FREE) {
                this.currentRequest = request;
                System.out.printf("Taxi #%d got %s.%n", id, request);
                notify();
            }
        }
    }

    private void processRequest() {
        try {
            state.set(TaxiState.ON_CALL);
            System.out.printf("Taxi #%d goes to client %s.%n", id, currentRequest);
            Thread.sleep(calculateTravelTime(currentRequest.startPoint()));

            state.set(TaxiState.TRANSPORTING);
            System.out.printf("Taxi #%d starts ride %s.%n", id, currentRequest);
            Thread.sleep(calculateTravelTime(currentRequest.startPoint(), currentRequest.destinationPoint()));

            System.out.printf("Taxi #%d ended %s.%n", id, currentRequest);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf("Taxi #%d corrupted.%n", id);
        } finally { // такси в любом случае будет в статусе Free
            state.set(TaxiState.FREE);
            this.currentRequest = null;
            dispatcher.notifyOrderCompleted(this);
        }
    }

    public boolean isFree() {
        return state.get() == TaxiState.FREE;
    }

    public int getId() {
        return id;
    }
    
    private long calculateTravelTime(Point p1, Point p2) {
        // за каждую единицу расстояния 100мс
        int distance = Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y);
        return distance * 100L;
    }

    private long calculateTravelTime(Point p) {
        // старт такси к клиенту от (0, 0)
        return calculateTravelTime(new Point(0, 0), p);
    }
}
