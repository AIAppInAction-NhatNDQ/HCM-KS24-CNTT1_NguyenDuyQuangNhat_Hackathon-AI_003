package refactoring.pricing;

import refactoring.model.Seat;
import refactoring.model.ShowTime;

/**
 * Strategy cho ghế Sweetbox (ghế đôi dành cho cặp đôi).
 * Giá = basePrice + 50,000 VNĐ (phụ phí ghế Sweetbox).
 */
public class SweetboxPricingStrategy implements SeatPricingStrategy {

    private static final String SUPPORTED_TYPE = "SWEETBOX";

    /**
     * Phụ phí ghế Sweetbox theo nghiệp vụ gốc: +50,000 VNĐ
     */
    private static final double SWEETBOX_SURCHARGE = 50_000;

    @Override
    public double calculatePrice(Seat seat, ShowTime showTime) {
        return showTime.getBasePrice() + SWEETBOX_SURCHARGE;
    }

    @Override
    public boolean supports(String seatType) {
        return SUPPORTED_TYPE.equalsIgnoreCase(seatType);
    }
}
