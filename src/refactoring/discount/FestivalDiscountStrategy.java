package refactoring.discount;

/**
 * Strategy giảm giá dịp lễ hội (mã: FESTIVAL).
 * Giảm cố định 40,000 VNĐ. Nếu tổng tiền < 40,000 thì giá = 0 (không âm).
 *
 * <p>Logic gốc được giữ nguyên: total = total - 40,000</p>
 * <p>Edge case thêm mới: đảm bảo giá không bao giờ âm (defensive programming).</p>
 */
public class FestivalDiscountStrategy implements DiscountStrategy {

    private static final String DISCOUNT_CODE = "FESTIVAL";

    /**
     * Giá trị giảm cố định dịp lễ hội: 40,000 VNĐ
     */
    private static final double FESTIVAL_DISCOUNT_AMOUNT = 40_000;

    @Override
    public double apply(double totalPrice) {
        // Math.max đảm bảo kết quả không bao giờ âm
        return Math.max(0, totalPrice - FESTIVAL_DISCOUNT_AMOUNT);
    }

    @Override
    public boolean supports(String discountCode) {
        return DISCOUNT_CODE.equalsIgnoreCase(discountCode);
    }
}
