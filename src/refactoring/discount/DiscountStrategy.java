package refactoring.discount;

/**
 * Strategy Interface cho việc áp dụng khuyến mãi/giảm giá.
 *
 * <p><b>Design Pattern: Strategy</b></p>
 * <p>Mỗi loại mã giảm giá là một Strategy độc lập. Ưu điểm:</p>
 * <ul>
 *   <li>✅ OCP: Thêm discount mới (BIRTHDAY, MEMBER_GOLD) → tạo class mới</li>
 *   <li>✅ SRP: Mỗi class chỉ biết cách áp dụng một loại giảm giá</li>
 *   <li>✅ Testability: Test từng Strategy riêng lẻ, không cần setup toàn bộ hệ thống</li>
 * </ul>
 *
 * <p><b>Cách thêm discount mới (ví dụ: BIRTHDAY giảm 15%):</b></p>
 * <pre>
 *   1. Tạo class BirthdayDiscountStrategy implements DiscountStrategy
 *   2. Đăng ký trong StrategyRegistry
 *   3. KHÔNG sửa TicketingService hay bất kỳ class nào khác
 * </pre>
 */
public interface DiscountStrategy {

    /**
     * Áp dụng giảm giá lên tổng tiền.
     *
     * @param totalPrice tổng tiền trước khi giảm giá (>= 0)
     * @return tổng tiền sau khi giảm giá (>= 0, không bao giờ âm)
     */
    double apply(double totalPrice);

    /**
     * Kiểm tra xem Strategy này có hỗ trợ mã discount đã cho không.
     *
     * @param discountCode mã giảm giá từ người dùng (có thể null)
     * @return true nếu Strategy này xử lý được mã đó
     */
    boolean supports(String discountCode);
}
