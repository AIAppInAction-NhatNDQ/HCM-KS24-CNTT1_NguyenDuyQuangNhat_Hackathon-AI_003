package refactoring.model;

/**
 * Đại diện cho một ghế trong rạp chiếu phim.
 *
 * <p>Design Note (OCP): Trường {@code type} là String thay vì enum để hệ thống
 * có thể nhận loại ghế mới từ database mà không cần compile lại.
 * Các Strategy sẽ dùng {@code supports(seatType)} để tự nhận diện.</p>
 */
public class Seat {

    private final String seatNumber;
    private final String type; // "STANDARD", "VIP", "SWEETBOX", hoặc bất kỳ loại mới nào

    public Seat(String seatNumber, String type) {
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException("Seat number must not be null or blank");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Seat type must not be null or blank");
        }
        this.seatNumber = seatNumber;
        this.type = type.toUpperCase(); // normalize để tránh lỗi "vip" vs "VIP"
    }

    public String getSeatNumber() { return seatNumber; }
    public String getType() { return type; }

    @Override
    public String toString() {
        return String.format("Seat{number='%s', type='%s'}", seatNumber, type);
    }
}
