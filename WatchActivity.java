import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WatchActivity {
    private String userId;
    private String movieId;
    private int lastWatchedPosition; // in minutes
    private LocalDateTime timestamp;

    public WatchActivity(String userId, String movieId, int lastWatchedPosition) {
        this.userId = userId;
        this.movieId = movieId;
        this.lastWatchedPosition = lastWatchedPosition;
        this.timestamp = LocalDateTime.now();
    }

    public String getUserId() {
        return userId;
    }

    public String getMovieId() {
        return movieId;
    }

    public int getLastWatchedPosition() {
        return lastWatchedPosition;
    }
    
    public void setLastWatchedPosition(int lastWatchedPosition) {
        this.lastWatchedPosition = lastWatchedPosition;
        this.timestamp = LocalDateTime.now();
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getFormattedTimestamp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return timestamp.format(formatter);
    }
}
