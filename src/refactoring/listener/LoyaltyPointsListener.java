package refactoring.listener;

import refactoring.event.BookingCompletedEvent;
import refactoring.event.BookingEventListener;
import refactoring.model.Ticket;
import refactoring.model.User;

import java.util.logging.Logger;

/**
 * Observer: Tích điểm loyalty sau khi đặt vé thành công.
 *
 * <p><b>Design Pattern: Observer (Concrete Observer)</b></p>
 * <p>Class này chịu hoàn toàn trách nhiệm về nghiệp vụ tích điểm.
 * Nếu muốn đổi tỉ lệ tích điểm (ví dụ: 1 điểm / 5,000 VNĐ thay vì 10,000 VNĐ),
 * chỉ cần sửa hằng số {@code POINTS_PER_VND} trong class này,
 * KHÔNG ảnh hưởng bất kỳ class nào khác.</p>
 *
 * <p><b>SRP:</b> Chỉ làm một việc duy nhất: tính và cộng điểm cho user.</p>
 */
public class LoyaltyPointsListener implements BookingEventListener {

    private static final Logger LOGGER = Logger.getLogger(LoyaltyPointsListener.class.getName());

    /**
     * Tỉ lệ tích điểm: 1 điểm cho mỗi 10,000 VNĐ chi tiêu.
     * Giữ nguyên logic gốc: loyaltyPoints = (int)(total / 10000)
     * Để thay đổi: chỉ sửa hằng số này.
     */
    private static final double POINTS_PER_VND = 10_000.0;

    @Override
    public void onBookingCompleted(BookingCompletedEvent event) {
        Ticket ticket = event.getTicket();
        User user = ticket.getUser();

        // Tính điểm: floor(totalPrice / 10000) – giữ nguyên logic gốc
        int pointsEarned = (int) (ticket.getTotalPrice() / POINTS_PER_VND);

        if (pointsEarned > 0) {
            user.addPoints(pointsEarned);
            LOGGER.info(String.format(
                "Loyalty points added: +%d points to user [%s]. Total points: %d",
                pointsEarned, user.getName(), user.getLoyaltyPoints()
            ));
        } else {
            LOGGER.fine("No loyalty points earned (total price too low): " + ticket.getTotalPrice());
        }
    }
}
