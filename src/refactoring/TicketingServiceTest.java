package refactoring;

import refactoring.discount.FestivalDiscountStrategy;
import refactoring.discount.NoDiscountStrategy;
import refactoring.discount.StudentDiscountStrategy;
import refactoring.event.BookingCompletedEvent;
import refactoring.event.BookingEventListener;
import refactoring.event.BookingEventPublisher;
import refactoring.model.Seat;
import refactoring.model.ShowTime;
import refactoring.model.Ticket;
import refactoring.model.User;
import refactoring.pricing.StandardPricingStrategy;
import refactoring.pricing.VipPricingStrategy;
import refactoring.pricing.SweetboxPricingStrategy;
import refactoring.registry.StrategyRegistry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Bộ Test Cases cho hệ thống đặt vé sau khi refactoring.
 *
 * <p>Tổ chức theo 3 nhóm:</p>
 * <ul>
 *   <li>✅ Happy Path – đặt vé thành công với các trường hợp bình thường</li>
 *   <li>⚠️  Edge Cases – các trường hợp biên cần xử lý đặc biệt</li>
 *   <li>❌ Exception Path – các trường hợp lỗi cần throw exception</li>
 * </ul>
 *
 * <p><b>Lưu ý:</b> Đây là test thủ công (không dùng JUnit) để chạy độc lập.
 * Để tích hợp JUnit 5, thay {@code assert} bằng {@code Assertions.assertEquals()} và
 * thêm annotation {@code @Test}.</p>
 */
public class TicketingServiceTest {

    // ────────────────────────────────────────────────────────────────────────────
    // Test Fixtures (Dữ liệu dùng chung cho các test)
    // ────────────────────────────────────────────────────────────────────────────

    private static final ShowTime SHOW = new ShowTime("S001", "Avengers: Endgame", 100_000);
    private static final User USER = new User("U001", "Nguyen Van A", "a@email.com", "device-token-xyz");

    private static final Seat STANDARD_SEAT = new Seat("A1", "STANDARD");
    private static final Seat VIP_SEAT = new Seat("B1", "VIP");
    private static final Seat SWEETBOX_SEAT = new Seat("C1", "SWEETBOX");

    // ────────────────────────────────────────────────────────────────────────────
    // Test Helpers
    // ────────────────────────────────────────────────────────────────────────────

    /** Tạo TicketingService mặc định (không có real listeners để test thuần túy) */
    private static TicketingService createTestService() {
        return new TicketingService(new StrategyRegistry(), new BookingEventPublisher());
    }

    /** Tạo TicketingService với một spy listener để verify event được published */
    private static Object[] createServiceWithSpyListener() {
        BookingEventPublisher publisher = new BookingEventPublisher();
        List<BookingCompletedEvent> capturedEvents = new ArrayList<>();

        // Spy listener: capture mọi event được publish
        BookingEventListener spyListener = capturedEvents::add;
        publisher.register(spyListener);

        TicketingService service = new TicketingService(new StrategyRegistry(), publisher);
        return new Object[]{service, capturedEvents};
    }

    private static void printTestResult(String testName, boolean passed) {
        String status = passed ? "✅ PASS" : "❌ FAIL";
        System.out.printf("[%s] %s%n", status, testName);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // HAPPY PATH TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * TC-HP-01: Đặt 1 ghế STANDARD, không có discount.
     * Expected: total = 100,000 VNĐ; loyalty points = 10
     */
    private static void test_HP01_BookStandardSeatNoDiscount() {
        TicketingService service = createTestService();
        User user = new User("U001", "Test User", "t@t.com", "token");

        Ticket ticket = service.bookTicket(user, SHOW, List.of(STANDARD_SEAT), null);

        boolean passed = ticket != null
            && ticket.getTotalPrice() == 100_000;
        printTestResult("TC-HP-01: Standard seat, no discount → total = 100,000", passed);
    }

    /**
     * TC-HP-02: Đặt 1 ghế VIP, không có discount.
     * Expected: total = 100,000 + 20,000 = 120,000 VNĐ
     */
    private static void test_HP02_BookVipSeatNoDiscount() {
        TicketingService service = createTestService();

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(VIP_SEAT), null);

        boolean passed = ticket != null
            && ticket.getTotalPrice() == 120_000;
        printTestResult("TC-HP-02: VIP seat, no discount → total = 120,000", passed);
    }

    /**
     * TC-HP-03: Đặt 1 ghế SWEETBOX, không có discount.
     * Expected: total = 100,000 + 50,000 = 150,000 VNĐ
     */
    private static void test_HP03_BookSweetboxSeatNoDiscount() {
        TicketingService service = createTestService();

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(SWEETBOX_SEAT), null);

        boolean passed = ticket != null
            && ticket.getTotalPrice() == 150_000;
        printTestResult("TC-HP-03: Sweetbox seat, no discount → total = 150,000", passed);
    }

    /**
     * TC-HP-04: Đặt hỗn hợp ghế (STANDARD + VIP + SWEETBOX), discount STUDENT.
     * Expected:
     *   - Subtotal = 100,000 + 120,000 + 150,000 = 370,000
     *   - After STUDENT (10% off): 370,000 * 0.9 = 333,000
     */
    private static void test_HP04_MixedSeatsWithStudentDiscount() {
        TicketingService service = createTestService();
        List<Seat> seats = Arrays.asList(STANDARD_SEAT, VIP_SEAT, SWEETBOX_SEAT);

        Ticket ticket = service.bookTicket(USER, SHOW, seats, "STUDENT");

        double expected = (100_000 + 120_000 + 150_000) * 0.9; // 333,000
        boolean passed = ticket != null
            && ticket.getTotalPrice() == expected
            && ticket.getSeats().size() == 3;
        printTestResult("TC-HP-04: Mixed seats + STUDENT discount → total = 333,000", passed);
    }

    /**
     * TC-HP-05: Đặt 2 ghế VIP, discount FESTIVAL.
     * Expected:
     *   - Subtotal = 2 * 120,000 = 240,000
     *   - After FESTIVAL (-40,000): 240,000 - 40,000 = 200,000
     */
    private static void test_HP05_VipSeatsWithFestivalDiscount() {
        TicketingService service = createTestService();
        List<Seat> seats = Arrays.asList(VIP_SEAT, new Seat("B2", "VIP"));

        Ticket ticket = service.bookTicket(USER, SHOW, seats, "FESTIVAL");

        double expected = (2 * 120_000) - 40_000; // 200,000
        boolean passed = ticket != null
            && ticket.getTotalPrice() == expected;
        printTestResult("TC-HP-05: 2 VIP seats + FESTIVAL discount → total = 200,000", passed);
    }

    /**
     * TC-HP-06: Verify Ticket có đầy đủ thông tin.
     * Expected: ticketId không null, bookedAt không null, user/show/seats khớp
     */
    private static void test_HP06_TicketContainsFullInfo() {
        TicketingService service = createTestService();

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(STANDARD_SEAT), null);

        boolean passed = ticket != null
            && ticket.getTicketId() != null
            && !ticket.getTicketId().isBlank()
            && ticket.getBookedAt() != null
            && ticket.getUser() == USER
            && ticket.getShowTime() == SHOW;
        printTestResult("TC-HP-06: Ticket contains full info (id, bookedAt, user, show)", passed);
    }

    /**
     * TC-HP-07: Verify Event được published sau khi đặt vé.
     * Expected: EventPublisher gọi Listener đúng 1 lần với đúng ticket
     */
    private static void test_HP07_EventPublishedAfterBooking() {
        Object[] serviceAndEvents = createServiceWithSpyListener();
        TicketingService service = (TicketingService) serviceAndEvents[0];
        @SuppressWarnings("unchecked")
        List<BookingCompletedEvent> capturedEvents = (List<BookingCompletedEvent>) serviceAndEvents[1];

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(STANDARD_SEAT), "STUDENT");

        boolean passed = capturedEvents.size() == 1
            && capturedEvents.get(0).getTicket() == ticket
            && "STUDENT".equals(capturedEvents.get(0).getDiscountCodeUsed());
        printTestResult("TC-HP-07: Event published with correct ticket and discountCode", passed);
    }

    /**
     * TC-HP-08: Verify Loyalty Points được tích sau khi đặt vé.
     * Expected: total = 100,000 → loyaltyPoints = 10
     */
    private static void test_HP08_LoyaltyPointsAccumulated() {
        // Dùng service với LoyaltyPointsListener thực
        TicketingService service = TicketingService.createDefault();
        User freshUser = new User("U002", "Fresh User", "f@t.com", "token2");

        service.bookTicket(freshUser, SHOW, List.of(STANDARD_SEAT), null); // +10 points

        boolean passed = freshUser.getLoyaltyPoints() == 10;
        printTestResult("TC-HP-08: Loyalty points = floor(100,000 / 10,000) = 10", passed);
    }

    /**
     * TC-HP-09: Discount code không phân biệt hoa/thường.
     * Expected: "student" → StudentDiscountStrategy áp dụng 10% off
     */
    private static void test_HP09_DiscountCodeCaseInsensitive() {
        TicketingService service = createTestService();

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(STANDARD_SEAT), "student"); // lowercase

        double expected = 100_000 * 0.9; // 90,000
        boolean passed = ticket != null && ticket.getTotalPrice() == expected;
        printTestResult("TC-HP-09: Discount code case-insensitive ('student' = 'STUDENT')", passed);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // EDGE CASE TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * TC-EC-01: Discount code không hợp lệ → không giảm giá, không throw exception.
     * Expected: total không thay đổi, không có exception
     */
    private static void test_EC01_InvalidDiscountCodeAppliesNoDiscount() {
        TicketingService service = createTestService();

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(STANDARD_SEAT), "UNKNOWN_CODE");

        boolean passed = ticket != null
            && ticket.getTotalPrice() == 100_000; // Không giảm giá
        printTestResult("TC-EC-01: Invalid discount code → no discount applied, no exception", passed);
    }

    /**
     * TC-EC-02: discountCode là chuỗi rỗng → tương đương null, không giảm giá.
     * Expected: total = 100,000, không throw exception
     */
    private static void test_EC02_EmptyDiscountCodeAppliesNoDiscount() {
        TicketingService service = createTestService();

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(STANDARD_SEAT), "");

        boolean passed = ticket != null
            && ticket.getTotalPrice() == 100_000;
        printTestResult("TC-EC-02: Empty discount code → no discount applied", passed);
    }

    /**
     * TC-EC-03: FESTIVAL discount khi tổng tiền nhỏ hơn 40,000 → kết quả = 0, không âm.
     * Scenario: 1 ghế STANDARD với basePrice = 30,000
     * Expected: total = max(0, 30,000 - 40,000) = 0
     */
    private static void test_EC03_FestivalDiscountExceedsTotalPrice() {
        ShowTime cheapShow = new ShowTime("S002", "Short Film", 30_000);
        TicketingService service = createTestService();

        Ticket ticket = service.bookTicket(USER, cheapShow, List.of(STANDARD_SEAT), "FESTIVAL");

        boolean passed = ticket != null
            && ticket.getTotalPrice() == 0; // Không âm
        printTestResult("TC-EC-03: Festival discount exceeds total → result = 0 (not negative)", passed);
    }

    /**
     * TC-EC-04: Loyalty points = 0 khi tổng tiền < 10,000.
     * Scenario: 1 ghế STANDARD với basePrice = 5,000
     * Expected: loyaltyPoints = floor(5,000 / 10,000) = 0
     */
    private static void test_EC04_ZeroLoyaltyPointsWhenPriceTooLow() {
        ShowTime veryChapShow = new ShowTime("S003", "Free Preview", 5_000);
        TicketingService service = TicketingService.createDefault();
        User freshUser = new User("U003", "Low Budget", "low@t.com", "token3");

        service.bookTicket(freshUser, veryChapShow, List.of(STANDARD_SEAT), null);

        boolean passed = freshUser.getLoyaltyPoints() == 0;
        printTestResult("TC-EC-04: Loyalty points = 0 when total < 10,000", passed);
    }

    /**
     * TC-EC-05: Nhiều lần đặt vé → tích lũy điểm cộng dồn.
     * Expected: đặt 2 lần, mỗi lần +10 điểm → tổng = 20 điểm
     */
    private static void test_EC05_LoyaltyPointsAccumulateAcrossBookings() {
        TicketingService service = TicketingService.createDefault();
        User freshUser = new User("U004", "Frequent Buyer", "fb@t.com", "token4");

        service.bookTicket(freshUser, SHOW, List.of(STANDARD_SEAT), null); // +10
        service.bookTicket(freshUser, SHOW, List.of(STANDARD_SEAT), null); // +10

        boolean passed = freshUser.getLoyaltyPoints() == 20;
        printTestResult("TC-EC-05: Loyalty points accumulate across multiple bookings (10+10=20)", passed);
    }

    /**
     * TC-EC-06: Seat type không phân biệt hoa thường.
     * Expected: new Seat("A1", "vip") → VipPricingStrategy áp dụng đúng
     */
    private static void test_EC06_SeatTypeCaseInsensitive() {
        TicketingService service = createTestService();
        Seat lowercaseSeat = new Seat("A1", "vip"); // lowercase

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(lowercaseSeat), null);

        boolean passed = ticket != null
            && ticket.getTotalPrice() == 120_000; // VIP price = base + 20,000
        printTestResult("TC-EC-06: Seat type case-insensitive ('vip' = 'VIP') → total = 120,000", passed);
    }

    /**
     * TC-EC-07: Listener lỗi không ảnh hưởng các Listener khác (Fault Isolation).
     * Expected: Ticket vẫn được tạo, Listener thứ 2 vẫn chạy dù Listener 1 throw exception
     */
    private static void test_EC07_FaultyListenerDoesNotBreakOthers() {
        BookingEventPublisher publisher = new BookingEventPublisher();
        List<BookingCompletedEvent> secondListenerEvents = new ArrayList<>();

        // Listener 1: luôn throw exception
        publisher.register(event -> {
            throw new RuntimeException("Simulated notification service failure!");
        });

        // Listener 2: capture event bình thường
        publisher.register(secondListenerEvents::add);

        TicketingService service = new TicketingService(new StrategyRegistry(), publisher);

        Ticket ticket = null;
        boolean noExceptionThrown = false;
        try {
            ticket = service.bookTicket(USER, SHOW, List.of(STANDARD_SEAT), null);
            noExceptionThrown = true;
        } catch (Exception e) {
            System.out.println("  ⚠️  Unexpected exception: " + e.getMessage());
        }

        boolean passed = noExceptionThrown
            && ticket != null
            && secondListenerEvents.size() == 1; // Listener 2 vẫn nhận được event
        printTestResult("TC-EC-07: Faulty listener doesn't break other listeners (fault isolation)", passed);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // EXCEPTION PATH TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * TC-EX-01: seats = null → IllegalArgumentException.
     */
    private static void test_EX01_NullSeatsThrowsException() {
        TicketingService service = createTestService();
        boolean passed = false;
        try {
            service.bookTicket(USER, SHOW, null, null);
        } catch (IllegalArgumentException e) {
            passed = e.getMessage().contains("Seats list must not be null or empty");
        }
        printTestResult("TC-EX-01: null seats → IllegalArgumentException", passed);
    }

    /**
     * TC-EX-02: seats = empty list → IllegalArgumentException.
     */
    private static void test_EX02_EmptySeatsThrowsException() {
        TicketingService service = createTestService();
        boolean passed = false;
        try {
            service.bookTicket(USER, SHOW, Collections.emptyList(), null);
        } catch (IllegalArgumentException e) {
            passed = e.getMessage().contains("Seats list must not be null or empty");
        }
        printTestResult("TC-EX-02: empty seats → IllegalArgumentException", passed);
    }

    /**
     * TC-EX-03: user = null → IllegalArgumentException.
     */
    private static void test_EX03_NullUserThrowsException() {
        TicketingService service = createTestService();
        boolean passed = false;
        try {
            service.bookTicket(null, SHOW, List.of(STANDARD_SEAT), null);
        } catch (IllegalArgumentException e) {
            passed = e.getMessage().contains("User must not be null");
        }
        printTestResult("TC-EX-03: null user → IllegalArgumentException", passed);
    }

    /**
     * TC-EX-04: show = null → IllegalArgumentException.
     */
    private static void test_EX04_NullShowThrowsException() {
        TicketingService service = createTestService();
        boolean passed = false;
        try {
            service.bookTicket(USER, null, List.of(STANDARD_SEAT), null);
        } catch (IllegalArgumentException e) {
            passed = e.getMessage().contains("ShowTime must not be null");
        }
        printTestResult("TC-EX-04: null showTime → IllegalArgumentException", passed);
    }

    /**
     * TC-EX-05: Loại ghế không được đăng ký trong Registry → IllegalArgumentException.
     * Expected: "UNKNOWN_TYPE" không có Strategy → throw exception rõ ràng
     */
    private static void test_EX05_UnknownSeatTypeThrowsException() {
        TicketingService service = createTestService();
        Seat unknownSeat = new Seat("Z1", "UNKNOWN_TYPE");
        boolean passed = false;
        try {
            service.bookTicket(USER, SHOW, List.of(unknownSeat), null);
        } catch (IllegalArgumentException e) {
            passed = e.getMessage().contains("UNKNOWN_TYPE");
        }
        printTestResult("TC-EX-05: Unknown seat type → IllegalArgumentException with type info", passed);
    }

    /**
     * TC-EX-06: ShowTime với basePrice âm → IllegalArgumentException từ constructor.
     */
    private static void test_EX06_NegativeBasePriceThrowsException() {
        boolean passed = false;
        try {
            new ShowTime("S_BAD", "Bad Movie", -100);
        } catch (IllegalArgumentException e) {
            passed = e.getMessage().contains("Base price cannot be negative");
        }
        printTestResult("TC-EX-06: Negative base price → IllegalArgumentException", passed);
    }

    /**
     * TC-EX-07: Seat với seatNumber null → IllegalArgumentException từ constructor.
     */
    private static void test_EX07_NullSeatNumberThrowsException() {
        boolean passed = false;
        try {
            new Seat(null, "STANDARD");
        } catch (IllegalArgumentException e) {
            passed = true;
        }
        printTestResult("TC-EX-07: null seat number → IllegalArgumentException", passed);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // EXTENSIBILITY TESTS (Verify OCP đang hoạt động)
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * TC-EXT-01: Thêm loại ghế COUPLE mới mà KHÔNG sửa TicketingService.
     * Expected: COUPLE seat tính giá đúng sau khi đăng ký Strategy mới
     */
    private static void test_EXT01_NewSeatTypeWithoutModifyingService() {
        // Tạo Strategy mới cho ghế COUPLE (phụ phí 80,000)
        refactoring.pricing.SeatPricingStrategy couplePricing = new refactoring.pricing.SeatPricingStrategy() {
            private static final double COUPLE_SURCHARGE = 80_000;
            @Override
            public double calculatePrice(Seat seat, ShowTime showTime) {
                return showTime.getBasePrice() + COUPLE_SURCHARGE;
            }
            @Override
            public boolean supports(String seatType) {
                return "COUPLE".equalsIgnoreCase(seatType);
            }
        };

        // Đăng ký Strategy mới – TicketingService KHÔNG biết gì về COUPLE
        StrategyRegistry registry = new StrategyRegistry();
        registry.registerPricingStrategy(couplePricing); // Thêm 1 dòng, xong!

        TicketingService service = new TicketingService(registry, new BookingEventPublisher());
        Seat coupleSeat = new Seat("D1", "COUPLE");

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(coupleSeat), null);

        boolean passed = ticket != null
            && ticket.getTotalPrice() == 180_000; // 100,000 + 80,000
        printTestResult("TC-EXT-01: New COUPLE seat type added without modifying TicketingService → 180,000", passed);
    }

    /**
     * TC-EXT-02: Thêm discount BIRTHDAY mới mà KHÔNG sửa TicketingService.
     * Expected: BIRTHDAY giảm 15%, hoạt động sau khi đăng ký Strategy mới
     */
    private static void test_EXT02_NewDiscountWithoutModifyingService() {
        // Tạo Strategy mới – KHÔNG cần sửa TicketingService
        refactoring.discount.DiscountStrategy birthdayDiscount = new refactoring.discount.DiscountStrategy() {
            @Override
            public double apply(double totalPrice) { return totalPrice * 0.85; } // 15% off
            @Override
            public boolean supports(String discountCode) { return "BIRTHDAY".equalsIgnoreCase(discountCode); }
        };

        StrategyRegistry registry = new StrategyRegistry();
        registry.registerDiscountStrategy(birthdayDiscount);

        TicketingService service = new TicketingService(registry, new BookingEventPublisher());

        Ticket ticket = service.bookTicket(USER, SHOW, List.of(STANDARD_SEAT), "BIRTHDAY");

        double expected = 100_000 * 0.85; // 85,000
        boolean passed = ticket != null && ticket.getTotalPrice() == expected;
        printTestResult("TC-EXT-02: New BIRTHDAY discount added without modifying TicketingService → 85,000", passed);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // UNIT TESTS – Test từng Strategy riêng lẻ
    // ═══════════════════════════════════════════════════════════════════════════

    /** TC-UNIT-01: StudentDiscountStrategy – giảm 10% */
    private static void test_UNIT01_StudentDiscountStrategy() {
        StudentDiscountStrategy strategy = new StudentDiscountStrategy();
        boolean passed = strategy.supports("STUDENT")
            && strategy.supports("student")
            && !strategy.supports("FESTIVAL")
            && strategy.apply(100_000) == 90_000;
        printTestResult("TC-UNIT-01: StudentDiscountStrategy (10% off, case-insensitive)", passed);
    }

    /** TC-UNIT-02: FestivalDiscountStrategy – giảm 40,000 */
    private static void test_UNIT02_FestivalDiscountStrategy() {
        FestivalDiscountStrategy strategy = new FestivalDiscountStrategy();
        boolean passed = strategy.supports("FESTIVAL")
            && !strategy.supports("STUDENT")
            && strategy.apply(100_000) == 60_000
            && strategy.apply(30_000) == 0; // Không âm
        printTestResult("TC-UNIT-02: FestivalDiscountStrategy (40,000 off, non-negative guard)", passed);
    }

    /** TC-UNIT-03: NoDiscountStrategy – không giảm */
    private static void test_UNIT03_NoDiscountStrategy() {
        NoDiscountStrategy strategy = new NoDiscountStrategy();
        boolean passed = strategy.supports(null)
            && strategy.supports("")
            && strategy.supports("   ")
            && !strategy.supports("STUDENT")
            && strategy.apply(100_000) == 100_000;
        printTestResult("TC-UNIT-03: NoDiscountStrategy (supports null/blank, no change)", passed);
    }

    /** TC-UNIT-04: VipPricingStrategy – giá đúng */
    private static void test_UNIT04_VipPricingStrategy() {
        VipPricingStrategy strategy = new VipPricingStrategy();
        boolean passed = strategy.supports("VIP")
            && strategy.supports("vip")
            && !strategy.supports("SWEETBOX")
            && strategy.calculatePrice(VIP_SEAT, SHOW) == 120_000;
        printTestResult("TC-UNIT-04: VipPricingStrategy (base+20,000, case-insensitive)", passed);
    }

    /** TC-UNIT-05: SweetboxPricingStrategy – giá đúng */
    private static void test_UNIT05_SweetboxPricingStrategy() {
        SweetboxPricingStrategy strategy = new SweetboxPricingStrategy();
        boolean passed = strategy.supports("SWEETBOX")
            && strategy.calculatePrice(SWEETBOX_SEAT, SHOW) == 150_000;
        printTestResult("TC-UNIT-05: SweetboxPricingStrategy (base+50,000)", passed);
    }

    /** TC-UNIT-06: StandardPricingStrategy – giá cơ bản */
    private static void test_UNIT06_StandardPricingStrategy() {
        StandardPricingStrategy strategy = new StandardPricingStrategy();
        boolean passed = strategy.supports("STANDARD")
            && strategy.calculatePrice(STANDARD_SEAT, SHOW) == 100_000;
        printTestResult("TC-UNIT-06: StandardPricingStrategy (base price only)", passed);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // MAIN – Chạy tất cả test cases
    // ═══════════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║          TICKETING SERVICE – REFACTORING TEST SUITE          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");

        System.out.println("\n── Happy Path Tests ──────────────────────────────────────────");
        test_HP01_BookStandardSeatNoDiscount();
        test_HP02_BookVipSeatNoDiscount();
        test_HP03_BookSweetboxSeatNoDiscount();
        test_HP04_MixedSeatsWithStudentDiscount();
        test_HP05_VipSeatsWithFestivalDiscount();
        test_HP06_TicketContainsFullInfo();
        test_HP07_EventPublishedAfterBooking();
        test_HP08_LoyaltyPointsAccumulated();
        test_HP09_DiscountCodeCaseInsensitive();

        System.out.println("\n── Edge Case Tests ───────────────────────────────────────────");
        test_EC01_InvalidDiscountCodeAppliesNoDiscount();
        test_EC02_EmptyDiscountCodeAppliesNoDiscount();
        test_EC03_FestivalDiscountExceedsTotalPrice();
        test_EC04_ZeroLoyaltyPointsWhenPriceTooLow();
        test_EC05_LoyaltyPointsAccumulateAcrossBookings();
        test_EC06_SeatTypeCaseInsensitive();
        test_EC07_FaultyListenerDoesNotBreakOthers();

        System.out.println("\n── Exception Path Tests ──────────────────────────────────────");
        test_EX01_NullSeatsThrowsException();
        test_EX02_EmptySeatsThrowsException();
        test_EX03_NullUserThrowsException();
        test_EX04_NullShowThrowsException();
        test_EX05_UnknownSeatTypeThrowsException();
        test_EX06_NegativeBasePriceThrowsException();
        test_EX07_NullSeatNumberThrowsException();

        System.out.println("\n── Extensibility Tests (OCP Verification) ────────────────────");
        test_EXT01_NewSeatTypeWithoutModifyingService();
        test_EXT02_NewDiscountWithoutModifyingService();

        System.out.println("\n── Unit Tests (Individual Strategies) ────────────────────────");
        test_UNIT01_StudentDiscountStrategy();
        test_UNIT02_FestivalDiscountStrategy();
        test_UNIT03_NoDiscountStrategy();
        test_UNIT04_VipPricingStrategy();
        test_UNIT05_SweetboxPricingStrategy();
        test_UNIT06_StandardPricingStrategy();

        System.out.println("\n══════════════════════════════════════════════════════════════");
        System.out.println("  Test suite completed! Look for ❌ FAIL above for failures.");
        System.out.println("══════════════════════════════════════════════════════════════");
    }
}
