package refactoring.discount;

/**
 * Null Object Pattern: Strategy mặc định khi không có mã giảm giá.
 *
 * <p><b>Design Pattern: Null Object</b></p>
 * <p>Thay vì kiểm tra {@code if (discountCode == null)} trong TicketingService,
 * ta dùng NoDiscountStrategy để xử lý trường hợp null một cách an toàn và sạch sẽ.
 * TicketingService KHÔNG cần biết về null-check.</p>
 */
public class NoDiscountStrategy implements DiscountStrategy {

    @Override
    public double apply(double totalPrice) {
        // Không giảm giá, trả về nguyên giá
        return totalPrice;
    }

    @Override
    public boolean supports(String discountCode) {
        // Support khi discountCode là null hoặc rỗng (không có mã)
        return discountCode == null || discountCode.isBlank();
    }
}
