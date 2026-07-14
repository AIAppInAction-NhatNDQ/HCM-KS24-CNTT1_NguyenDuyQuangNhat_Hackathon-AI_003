package refactoring.pricing;

import refactoring.model.Seat;
import refactoring.model.ShowTime;

/**
 * Strategy cho ghế VIP.
 * Giá = basePrice + 20,000 VNĐ (phụ phí ghế VIP).
 *
 * <p>Design Note: Phụ phí 20,000 được đặt thành hằng số có tên rõ ràng
 * thay vì magic number để dễ bảo trì và thay đổi sau này.</p>
 */
public class VipPricingStrategy implements SeatPricingStrategy {

    private static final String SUPPORTED_TYPE = "VIP";

    /**
     * Phụ phí ghế VIP theo nghiệp vụ gốc: +20,000 VNĐ
     * Để thay đổi phụ phí: chỉ sửa hằng số này, không ảnh hưởng nơi khác.
     */
    private static final double VIP_SURCHARGE = 20_000;

    @Override
    public double calculatePrice(Seat seat, ShowTime showTime) {
        return showTime.getBasePrice() + VIP_SURCHARGE;
    }

    @Override
    public boolean supports(String seatType) {
        return SUPPORTED_TYPE.equalsIgnoreCase(seatType);
    }
}
