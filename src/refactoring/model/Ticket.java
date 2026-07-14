package refactoring.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Value Object đại diện cho một vé đặt thành công.
 *
 * <p>Design Note: Ticket là immutable (final fields, unmodifiable list) để đảm bảo
 * tính toàn vẹn dữ liệu sau khi đặt vé. Đây là best practice cho domain objects.</p>
 */
public class Ticket {

    private final String ticketId;
    private final User user;
    private final ShowTime showTime;
    private final List<Seat> seats;
    private final double totalPrice;
    private final LocalDateTime bookedAt;

    public Ticket(User user, ShowTime showTime, List<Seat> seats, double totalPrice) {
        this.ticketId = UUID.randomUUID().toString(); // Tự sinh ID duy nhất
        this.user = user;
        this.showTime = showTime;
        this.seats = Collections.unmodifiableList(seats); // Immutable để tránh side-effects
        this.totalPrice = totalPrice;
        this.bookedAt = LocalDateTime.now();
    }

    public String getTicketId() { return ticketId; }
    public User getUser() { return user; }
    public ShowTime getShowTime() { return showTime; }
    public List<Seat> getSeats() { return seats; }
    public double getTotalPrice() { return totalPrice; }
    public LocalDateTime getBookedAt() { return bookedAt; }

    @Override
    public String toString() {
        return String.format(
            "Ticket{id='%s', user='%s', movie='%s', seats=%d, total=%.0f VND, bookedAt=%s}",
            ticketId, user.getName(), showTime.getMovieTitle(),
            seats.size(), totalPrice, bookedAt
        );
    }
}
