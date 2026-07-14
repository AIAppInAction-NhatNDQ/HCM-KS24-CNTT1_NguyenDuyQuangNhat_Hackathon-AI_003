package refactoring.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Event Bus / Publisher quản lý và thông báo cho tất cả các Listeners.
 *
 * <p><b>Design Pattern: Observer (Subject/Publisher)</b></p>
 * <p>BookingEventPublisher là "Subject" trong Observer Pattern. Nó:</p>
 * <ul>
 *   <li>Lưu trữ danh sách các Observer (Listeners)</li>
 *   <li>Notify tất cả Observers khi có event mới</li>
 *   <li>Cô lập lỗi: nếu một Listener lỗi, các Listener khác vẫn chạy (fault isolation)</li>
 * </ul>
 *
 * <p><b>Cơ chế Fault Isolation:</b> Mỗi listener được bọc trong try-catch riêng.
 * Nếu {@code PushNotificationListener} throw exception, {@code LoyaltyPointsListener}
 * vẫn chạy bình thường. Không có điểm thất bại đơn.</p>
 *
 * <p><b>Thread Safety:</b> Nếu cần multi-thread, thay {@code ArrayList} bằng
 * {@code CopyOnWriteArrayList} và thêm {@code synchronized}.</p>
 */
public class BookingEventPublisher {

    private static final Logger LOGGER = Logger.getLogger(BookingEventPublisher.class.getName());

    private final List<BookingEventListener> listeners;

    public BookingEventPublisher() {
        this.listeners = new ArrayList<>();
    }

    /**
     * Đăng ký một Listener mới vào danh sách nhận event.
     *
     * @param listener listener cần đăng ký (không được null)
     */
    public void register(BookingEventListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener must not be null");
        }
        listeners.add(listener);
        LOGGER.info("Registered listener: " + listener.getClass().getSimpleName());
    }

    /**
     * Huỷ đăng ký một Listener khỏi danh sách.
     *
     * @param listener listener cần huỷ đăng ký
     */
    public void unregister(BookingEventListener listener) {
        listeners.remove(listener);
    }

    /**
     * Publish event tới tất cả Listeners đã đăng ký.
     *
     * <p><b>Fault Isolation:</b> Exception từ một Listener KHÔNG ảnh hưởng Listener khác.
     * Mọi lỗi được log ở mức WARNING để dễ monitor.</p>
     *
     * @param event sự kiện cần publish (không được null)
     */
    public void publish(BookingCompletedEvent event) {
        if (event == null) {
            LOGGER.warning("Attempted to publish a null event. Skipping.");
            return;
        }

        LOGGER.info("Publishing event: " + event);

        for (BookingEventListener listener : listeners) {
            try {
                listener.onBookingCompleted(event);
            } catch (Exception e) {
                // ⚡ Fault Isolation: log lỗi nhưng KHÔNG dừng các Listener khác
                LOGGER.log(Level.WARNING,
                    "Listener [" + listener.getClass().getSimpleName() + "] failed to process event: " + event,
                    e
                );
            }
        }
    }

    /**
     * Trả về danh sách read-only các Listeners (dùng cho testing/monitoring).
     */
    public List<BookingEventListener> getListeners() {
        return Collections.unmodifiableList(listeners);
    }
}
