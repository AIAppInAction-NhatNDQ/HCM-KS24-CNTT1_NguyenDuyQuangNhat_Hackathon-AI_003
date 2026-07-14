package refactoring.model;

/**
 * Đại diện cho một suất chiếu phim.
 */
public class ShowTime {

    private final String showId;
    private final String movieTitle;
    private final double basePrice; // Giá cơ bản tính theo VNĐ

    public ShowTime(String showId, String movieTitle, double basePrice) {
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative: " + basePrice);
        }
        this.showId = showId;
        this.movieTitle = movieTitle;
        this.basePrice = basePrice;
    }

    public String getShowId() { return showId; }
    public String getMovieTitle() { return movieTitle; }
    public double getBasePrice() { return basePrice; }

    @Override
    public String toString() {
        return String.format("ShowTime{id='%s', movie='%s', basePrice=%.0f VND}",
                showId, movieTitle, basePrice);
    }
}
