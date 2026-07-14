package refactoring.discount;

/**
 * Strategy giảm giá cho sinh viên (mã: STUDENT).
 * Giảm 10% tổng hóa đơn.
 *
 * <p>Logic gốc được giữ nguyên: total = total * 0.9</p>
 */
public class StudentDiscountStrategy implements DiscountStrategy {

    private static final String DISCOUNT_CODE = "STUDENT";

    /**
     * Tỉ lệ giảm giá sinh viên: 10% (giữ lại 90% giá trị)
     */
    private static final double STUDENT_DISCOUNT_RATE = 0.9;

    @Override
    public double apply(double totalPrice) {
        return totalPrice * STUDENT_DISCOUNT_RATE;
    }

    @Override
    public boolean supports(String discountCode) {
        return DISCOUNT_CODE.equalsIgnoreCase(discountCode);
    }
}
