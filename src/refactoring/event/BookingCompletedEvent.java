package refactoring.event;

import refactoring.model.Ticket;

/**
 * Event DTO (Data Transfer Object) khi một vé được đặt thành công.
 *
 * <p><b>Design Pattern: Observer / Event-Driven</b></p>
 * <p>BookingCompletedEvent đóng vai trò "payload" được truyền từ Publisher (TicketingService)
 * tới tất cả Listeners (LoyaltyPointsListener, PushNotificationListener, ...).</p>
 *
 * <p>Ưu điểm của Event DTO:</p>
 * <ul>
 *   <li>Listeners nhận đủ thông tin mà không cần truy cập các service khác</li>
 *   <li>Decoupling hoàn toàn: Publisher không biết ai đang lắng nghe</li>
 *   <li>Dễ serialize để gửi qua message queue (Kafka, RabbitMQ) trong tương lai</li>
 * </ul>
 */
public class BookingCompletedEvent {

    private final Ticket ticket;
    private final String discountCodeUsed; // null nếu không dùng discount

    /**
     * @param ticket          vé đã đặt thành công (immutable)
     * @param discountCodeUsed mã giảm giá đã dùng, null nếu không có
     */
    public BookingCompletedEvent(Ticket ticket, String discountCodeUsed) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket must not be null in BookingCompletedEvent");
        }
        this.ticket = ticket;
        this.discountCodeUsed = discountCodeUsed;
    }

    public Ticket getTicket() { return ticket; }
    public String getDiscountCodeUsed() { return discountCodeUsed; }

    @Override
    public String toString() {
        return String.format("BookingCompletedEvent{ticketId='%s', discount='%s'}",
                ticket.getTicketId(), discountCodeUsed);
    }
}
