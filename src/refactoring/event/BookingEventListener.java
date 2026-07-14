package refactoring.event;

/**
 * Observer Interface cho các sự kiện đặt vé.
 *
 * <p><b>Design Pattern: Observer (Listener)</b></p>
 * <p>Bất kỳ class nào muốn phản ứng với sự kiện đặt vé thành công
 * chỉ cần implement interface này và đăng ký với {@link BookingEventPublisher}.</p>
 *
 * <p>Các class hiện tại implement interface này:</p>
 * <ul>
 *   <li>{@link refactoring.listener.LoyaltyPointsListener} – tích điểm thưởng</li>
 *   <li>{@link refactoring.listener.PushNotificationListener} – gửi thông báo</li>
 * </ul>
 *
 * <p><b>Mở rộng tương lai:</b> Thêm {@code EmailReceiptListener}, {@code AnalyticsListener},
 * {@code FraudDetectionListener} → chỉ tạo class mới + đăng ký, KHÔNG sửa TicketingService.</p>
 */
public interface BookingEventListener {

    /**
     * Được gọi khi một vé được đặt thành công.
     *
     * @param event thông tin đầy đủ về vé vừa được đặt
     */
    void onBookingCompleted(BookingCompletedEvent event);
}
