package refactoring.pricing;

import refactoring.model.Seat;
import refactoring.model.ShowTime;

/**
 * Strategy Interface cho việc tính giá ghế.
 *
 * <p><b>Design Pattern: Strategy</b></p>
 * <p>Mỗi loại ghế sẽ có một implementation riêng. Nhờ interface này:</p>
 * <ul>
 *   <li>✅ OCP: Thêm ghế mới → tạo class mới, KHÔNG sửa code hiện tại</li>
 *   <li>✅ SRP: Mỗi class chỉ biết cách tính giá cho một loại ghế</li>
 *   <li>✅ DIP: TicketingService phụ thuộc vào abstraction, không phải concrete class</li>
 * </ul>
 *
 * <p><b>Cách thêm loại ghế mới (ví dụ: COUPLE):</b></p>
 * <pre>
 *   1. Tạo class CouplePricingStrategy implements SeatPricingStrategy
 *   2. Đăng ký trong StrategyRegistry (hoặc @Component nếu dùng Spring)
 *   3. KHÔNG cần sửa TicketingService hay bất kỳ class nào khác
 * </pre>
 */
public interface SeatPricingStrategy {

    /**
     * Tính giá tiền cho một ghế trong một suất chiếu.
     *
     * @param seat     ghế cần tính giá (chứa thông tin loại ghế)
     * @param showTime suất chiếu (chứa basePrice)
     * @return giá tiền (VNĐ), luôn >= 0
     */
    double calculatePrice(Seat seat, ShowTime showTime);

    /**
     * Kiểm tra xem Strategy này có hỗ trợ loại ghế đã cho không.
     * Đây là cơ chế then chốt để StrategyRegistry tự động chọn đúng Strategy
     * mà KHÔNG cần if-else trong code gọi.
     *
     * @param seatType loại ghế (e.g., "VIP", "SWEETBOX", "STANDARD")
     * @return true nếu Strategy này xử lý được loại ghế đó
     */
    boolean supports(String seatType);
}
