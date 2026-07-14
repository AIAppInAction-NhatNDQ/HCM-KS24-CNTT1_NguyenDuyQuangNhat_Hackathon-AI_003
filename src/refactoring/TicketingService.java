package refactoring;

import refactoring.discount.DiscountStrategy;
import refactoring.event.BookingCompletedEvent;
import refactoring.event.BookingEventPublisher;
import refactoring.listener.LoyaltyPointsListener;
import refactoring.listener.PushNotificationListener;
import refactoring.model.Seat;
import refactoring.model.ShowTime;
import refactoring.model.Ticket;
import refactoring.model.User;
import refactoring.pricing.SeatPricingStrategy;
import refactoring.registry.StrategyRegistry;

import java.util.List;
import java.util.logging.Logger;

/**
 * Service điều phối quá trình đặt vé.
 *
 * <h2>Sau khi Refactoring – Clean & SOLID</h2>
 *
 * <p><b>SRP (Single Responsibility Principle):</b><br>
 * {@code TicketingService} chỉ làm một việc: <em>điều phối (orchestrate)</em> quy trình đặt vé.
 * Nó KHÔNG biết cách tính giá, KHÔNG biết cách giảm giá, KHÔNG biết cách tích điểm hay gửi thông báo.
 * Mỗi mối quan tâm đó được delegate cho các class chuyên biệt.</p>
 *
 * <p><b>OCP (Open/Closed Principle):</b><br>
 * Thêm loại ghế mới, discount mới, hay listener mới → KHÔNG cần sửa class này.
 * Chỉ cần tạo class mới và đăng ký vào {@link StrategyRegistry} hoặc {@link BookingEventPublisher}.</p>
 *
 * <p><b>DIP (Dependency Inversion Principle):</b><br>
 * Phụ thuộc vào các abstraction ({@link StrategyRegistry}, {@link BookingEventPublisher}),
 * không phụ thuộc vào các implementation cụ thể.</p>
 *
 * <h2>Luồng xử lý của bookTicket():</h2>
 * <pre>
 *   1. Validate input
 *   2. Tính tổng tiền cho từng ghế (dùng SeatPricingStrategy)
 *   3. Áp dụng giảm giá (dùng DiscountStrategy)
 *   4. Tạo Ticket
 *   5. Publish BookingCompletedEvent → Listeners tự xử lý (tích điểm, thông báo, ...)
 * </pre>
 */
public class TicketingService {

    private static final Logger LOGGER = Logger.getLogger(TicketingService.class.getName());

    private final StrategyRegistry strategyRegistry;
    private final BookingEventPublisher eventPublisher;

    /**
     * Constructor với Dependency Injection (DI).
     *
     * <p>Nhận dependencies từ bên ngoài thay vì tự tạo → dễ mock trong unit test,
     * dễ thay đổi implementation mà không sửa class này (DIP).</p>
     *
     * @param strategyRegistry registry chứa các Strategy tính giá và giảm giá
     * @param eventPublisher   publisher để phát event sau khi đặt vé
     */
    public TicketingService(StrategyRegistry strategyRegistry, BookingEventPublisher eventPublisher) {
        if (strategyRegistry == null) throw new IllegalArgumentException("StrategyRegistry must not be null");
        if (eventPublisher == null) throw new IllegalArgumentException("BookingEventPublisher must not be null");
        this.strategyRegistry = strategyRegistry;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Factory method để tạo TicketingService với cấu hình mặc định.
     *
     * <p>Tiện lợi cho các trường hợp không dùng DI framework.
     * Nếu dùng Spring Boot: inject trực tiếp qua constructor thay vì gọi method này.</p>
     *
     * @return TicketingService đã được cấu hình với các Strategy và Listener mặc định
     */
    public static TicketingService createDefault() {
        StrategyRegistry registry = new StrategyRegistry();

        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.register(new LoyaltyPointsListener());      // Tích điểm thưởng
        publisher.register(new PushNotificationListener());    // Gửi push notification

        return new TicketingService(registry, publisher);
    }

    /**
     * Đặt vé cho người dùng.
     *
     * <p><b>So sánh với code gốc:</b> Hàm này chỉ còn làm đúng 1 việc: điều phối (orchestrate).
     * Không có if-else nào về loại ghế hay loại discount. Thêm 10 loại ghế mới
     * cũng không làm thay đổi một dòng code nào trong hàm này.</p>
     *
     * @param user         người dùng đặt vé (không được null)
     * @param show         suất chiếu (không được null)
     * @param seats        danh sách ghế cần đặt (không được null hoặc rỗng)
     * @param discountCode mã giảm giá (có thể null nếu không có)
     * @return Ticket đã được đặt thành công
     * @throws IllegalArgumentException nếu input không hợp lệ
     */
    public Ticket bookTicket(User user, ShowTime show, List<Seat> seats, String discountCode) {
        // ── Bước 1: Validate input ──────────────────────────────────────────────
        validateBookingRequest(user, show, seats);

        // ── Bước 2: Tính tổng tiền cho từng ghế ────────────────────────────────
        // Strategy Pattern: Registry tự tìm đúng Strategy, KHÔNG có if-else ở đây
        double totalPrice = calculateTotalSeatPrice(seats, show);
        LOGGER.fine(String.format("Total seat price (before discount): %.0f VND", totalPrice));

        // ── Bước 3: Áp dụng mã giảm giá ────────────────────────────────────────
        // Strategy Pattern: nếu discountCode null/invalid → NoDiscountStrategy tự xử lý
        DiscountStrategy discountStrategy = strategyRegistry.getDiscountStrategy(discountCode);
        totalPrice = discountStrategy.apply(totalPrice);
        LOGGER.fine(String.format("Total price after discount [%s]: %.0f VND", discountCode, totalPrice));

        // ── Bước 4: Tạo Ticket ──────────────────────────────────────────────────
        Ticket ticket = new Ticket(user, show, seats, totalPrice);
        LOGGER.info("Ticket created: " + ticket);

        // ── Bước 5: Publish event – các Listener tự xử lý phần còn lại ─────────
        // Observer Pattern: TicketingService KHÔNG biết ai lắng nghe.
        // Tích điểm, gửi thông báo, analytics, ... đều do Listeners quyết định.
        eventPublisher.publish(new BookingCompletedEvent(ticket, discountCode));

        return ticket;
    }

    /**
     * Tính tổng tiền cho tất cả các ghế.
     * Mỗi ghế có thể có loại khác nhau → Strategy khác nhau.
     *
     * @param seats danh sách ghế
     * @param show  suất chiếu (cung cấp basePrice)
     * @return tổng tiền chưa áp dụng discount
     */
    private double calculateTotalSeatPrice(List<Seat> seats, ShowTime show) {
        double total = 0;
        for (Seat seat : seats) {
            // Registry trả về đúng Strategy cho loại ghế này – KHÔNG có if-else
            SeatPricingStrategy pricingStrategy = strategyRegistry.getPricingStrategy(seat.getType());
            total += pricingStrategy.calculatePrice(seat, show);
        }
        return total;
    }

    /**
     * Validate các tham số đầu vào của bookTicket.
     * Tách ra method riêng để hàm chính dễ đọc (Clean Code: Stepdown Rule).
     *
     * @throws IllegalArgumentException nếu bất kỳ tham số nào không hợp lệ
     */
    private void validateBookingRequest(User user, ShowTime show, List<Seat> seats) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        if (show == null) {
            throw new IllegalArgumentException("ShowTime must not be null");
        }
        if (seats == null || seats.isEmpty()) {
            throw new IllegalArgumentException("Seats list must not be null or empty");
        }
    }
}
