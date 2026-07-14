package refactoring.pricing;

import refactoring.model.Seat;
import refactoring.model.ShowTime;

/**
 * Strategy cho ghế thường (STANDARD).
 * Giá = basePrice (không thêm phụ phí).
 */
public class StandardPricingStrategy implements SeatPricingStrategy {

    private static final String SUPPORTED_TYPE = "STANDARD";

    @Override
    public double calculatePrice(Seat seat, ShowTime showTime) {
        // Giá ghế thường = base price, không phụ phí
        return showTime.getBasePrice();
    }

    @Override
    public boolean supports(String seatType) {
        return SUPPORTED_TYPE.equalsIgnoreCase(seatType);
    }
}
