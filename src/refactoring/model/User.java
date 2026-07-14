package refactoring.model;

/**
 * Đại diện cho người dùng trong hệ thống đặt vé.
 *
 * <p>Design Note (SRP): Class này chỉ chịu trách nhiệm lưu trữ thông tin người dùng
 * và quản lý điểm thưởng. Logic tích điểm (khi nào tích, bao nhiêu) được tách ra
 * {@link refactoring.listener.LoyaltyPointsListener} theo SRP.</p>
 */
public class User {

    private final String id;
    private final String name;
    private final String email;
    private final String deviceToken; // Token để gửi push notification
    private int loyaltyPoints;

    public User(String id, String name, String email, String deviceToken) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.deviceToken = deviceToken;
        this.loyaltyPoints = 0;
    }

    /**
     * Thêm điểm thưởng cho người dùng.
     * Được gọi bởi {@link refactoring.listener.LoyaltyPointsListener},
     * KHÔNG được gọi trực tiếp từ TicketingService.
     *
     * @param points số điểm cần thêm (phải >= 0)
     */
    public void addPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Loyalty points cannot be negative: " + points);
        }
        this.loyaltyPoints += points;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDeviceToken() { return deviceToken; }
    public int getLoyaltyPoints() { return loyaltyPoints; }

    @Override
    public String toString() {
        return String.format("User{id='%s', name='%s', loyaltyPoints=%d}", id, name, loyaltyPoints);
    }
}
