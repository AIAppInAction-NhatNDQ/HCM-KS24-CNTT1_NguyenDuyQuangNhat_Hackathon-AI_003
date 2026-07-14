package refactoring.registry;

import refactoring.discount.DiscountStrategy;
import refactoring.discount.FestivalDiscountStrategy;
import refactoring.discount.NoDiscountStrategy;
import refactoring.discount.StudentDiscountStrategy;
import refactoring.pricing.SeatPricingStrategy;
import refactoring.pricing.StandardPricingStrategy;
import refactoring.pricing.SweetboxPricingStrategy;
import refactoring.pricing.VipPricingStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Registry (Factory/Lookup) quản lý tất cả các Strategy.
 *
 * <p><b>Design Pattern: Registry / Strategy Factory</b></p>
 * <p>StrategyRegistry đóng vai trò "danh bạ" của các Strategy. Thay vì TicketingService
 * phải biết tất cả các Strategy cụ thể, nó chỉ hỏi Registry: "Ai xử lý được loại ghế này?".</p>
 *
 * <p><b>Cách thêm Strategy mới:</b></p>
 * <pre>
 *   // Thêm loại ghế COUPLE:
 *   registry.registerPricingStrategy(new CouplePricingStrategy());
 *
 *   // Thêm discount BIRTHDAY:
 *   registry.registerDiscountStrategy(new BirthdayDiscountStrategy());
 *
 *   // TicketingService KHÔNG cần sửa gì cả ✅
 * </pre>
 *
 * <p><b>Spring Boot Migration:</b> Nếu dùng Spring, thay Registry bằng cách inject
 * {@code List<SeatPricingStrategy>} vào constructor – Spring tự collect tất cả @Component.</p>
 */
public class StrategyRegistry {

    private static final Logger LOGGER = Logger.getLogger(StrategyRegistry.class.getName());

    private final List<SeatPricingStrategy> pricingStrategies;
    private final List<DiscountStrategy> discountStrategies;

    /**
     * Khởi tạo Registry với các Strategy mặc định (theo logic nghiệp vụ gốc).
     * Thứ tự đăng ký quan trọng: Strategy đầu tiên match sẽ được dùng.
     * NoDiscountStrategy PHẢI đứng cuối vì nó match mọi input null/blank.
     */
    public StrategyRegistry() {
        this.pricingStrategies = new ArrayList<>();
        this.discountStrategies = new ArrayList<>();

        // Đăng ký các Seat Pricing Strategies
        registerPricingStrategy(new VipPricingStrategy());
        registerPricingStrategy(new SweetboxPricingStrategy());
        registerPricingStrategy(new StandardPricingStrategy()); // Default: luôn đứng cuối

        // Đăng ký các Discount Strategies
        // ⚠️ NoDiscountStrategy PHẢI đứng cuối vì nó là fallback (supports null/blank)
        registerDiscountStrategy(new StudentDiscountStrategy());
        registerDiscountStrategy(new FestivalDiscountStrategy());
        registerDiscountStrategy(new NoDiscountStrategy()); // Fallback/Default
    }

    /**
     * Đăng ký một Seat Pricing Strategy mới vào Registry.
     *
     * @param strategy strategy cần đăng ký
     */
    public void registerPricingStrategy(SeatPricingStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Strategy must not be null");
        pricingStrategies.add(strategy);
        LOGGER.info("Registered pricing strategy: " + strategy.getClass().getSimpleName());
    }

    /**
     * Đăng ký một Discount Strategy mới vào Registry.
     *
     * @param strategy strategy cần đăng ký
     */
    public void registerDiscountStrategy(DiscountStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Strategy must not be null");
        discountStrategies.add(strategy);
        LOGGER.info("Registered discount strategy: " + strategy.getClass().getSimpleName());
    }

    /**
     * Tìm và trả về Strategy phù hợp cho loại ghế đã cho.
     *
     * @param seatType loại ghế (e.g., "VIP", "SWEETBOX", "STANDARD")
     * @return Strategy phù hợp
     * @throws IllegalArgumentException nếu không tìm thấy Strategy nào phù hợp
     */
    public SeatPricingStrategy getPricingStrategy(String seatType) {
        return pricingStrategies.stream()
            .filter(strategy -> strategy.supports(seatType))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "No pricing strategy found for seat type: [" + seatType + "]. " +
                "Please register a SeatPricingStrategy that supports this type."
            ));
    }

    /**
     * Tìm và trả về Strategy phù hợp cho mã giảm giá đã cho.
     * Trả về {@link NoDiscountStrategy} nếu mã không hợp lệ hoặc null.
     *
     * @param discountCode mã giảm giá từ người dùng (có thể null)
     * @return Strategy phù hợp (NEVER returns null)
     */
    public DiscountStrategy getDiscountStrategy(String discountCode) {
        return discountStrategies.stream()
            .filter(strategy -> strategy.supports(discountCode))
            .findFirst()
            .orElseGet(() -> {
                // Log warning cho mã discount không hợp lệ nhưng không throw exception
                LOGGER.warning("Unknown discount code: [" + discountCode + "]. Applying no discount.");
                return new NoDiscountStrategy();
            });
    }

    // Getters cho testing/inspection
    public List<SeatPricingStrategy> getPricingStrategies() {
        return Collections.unmodifiableList(pricingStrategies);
    }

    public List<DiscountStrategy> getDiscountStrategies() {
        return Collections.unmodifiableList(discountStrategies);
    }
}
