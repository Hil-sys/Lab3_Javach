import java.awt.Point;
import java.util.concurrent.atomic.AtomicLong;

// запрос от клиента
public record ClientRequest(
    long id,
    Point startPoint,
    Point destinationPoint,
    long creationTimestamp
) {
    private static final AtomicLong idCounter = new AtomicLong(1);

    // создаем с id
    public static ClientRequest create(Point startPoint, Point destinationPoint) {
        return new ClientRequest(
            idCounter.getAndIncrement(),
            startPoint,
            destinationPoint,
            System.currentTimeMillis()
        );
    }

    @Override
    public String toString() {
        return String.format(
            "Ride #%d: [%d, %d] -> [%d, %d]",
            id,
            startPoint.x,
            startPoint.y,
            destinationPoint.x,
            destinationPoint.y
        );
    }
}
