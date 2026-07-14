package refactoring.listener;

import refactoring.event.BookingCompletedEvent;
import refactoring.event.BookingEventListener;
import refactoring.model.Ticket;
import refactoring.model.User;

import java.util.logging.Logger;

/**
 * Observer: Gửi push notification sau khi đặt vé thành công.
 *
 * <p><b>Design Pattern: Observer (Concrete Observer)</b></p>
 * <p>Class này chịu hoàn toàn trách nhiệm về cơ chế thông báo.
 * Để đổi từ push notification sang email hay SMS, chỉ cần:</p>
 * <ol>
 *   <li>Tạo {@code EmailNotificationListener} hay {@code SmsNotificationListener}</li>
 *   <li>Swap trong {@code BookingEventPublisher}</li>
 *   <li>KHÔNG sửa TicketingService</li>
 * </ol>
 *
 * <p><b>Production Note:</b> Trong production, thay {@code System.out.println}
 * bằng Firebase Admin SDK, APNs, hoặc tích hợp với Notification Service riêng.
 * Interface giữ nguyên, chỉ đổi implementation bên trong.</p>
 */
public class PushNotificationListener implements BookingEventListener {

    private static final Logger LOGGER = Logger.getLogger(PushNotificationListener.class.getName());

    @Override
    public void onBookingCompleted(BookingCompletedEvent event) {
        Ticket ticket = event.getTicket();
        User user = ticket.getUser();

        String message = buildNotificationMessage(ticket);

        // Trong production: thay thế bằng Firebase Admin SDK hoặc service thực tế
        // FirebaseMessaging.getInstance().send(Message.builder()
        //     .setToken(user.getDeviceToken())
        //     .setNotification(Notification.builder().setBody(message).build())
        //     .build());

        // Giữ nguyên behavior gốc: print thông báo đặt vé thành công
        System.out.println("Push notification to user device: " + message);

        LOGGER.info(String.format(
            "Push notification sent to user [%s] (device: %s): %s",
            user.getName(), user.getDeviceToken(), message
        ));
    }

    /**
     * Tạo nội dung thông báo dựa trên thông tin vé.
     * Tách ra method riêng để dễ test và tùy chỉnh.
     */
    private String buildNotificationMessage(Ticket ticket) {
        return String.format(
            "Ticket booked! Movie: %s | Seats: %d | Total: %.0f VND | ID: %s",
            ticket.getShowTime().getMovieTitle(),
            ticket.getSeats().size(),
            ticket.getTotalPrice(),
            ticket.getTicketId()
        );
    }
}
