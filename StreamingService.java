import java.util.*;

public class StreamingService {
    private HashMap<String, User> users;
    private HashMap<String, Movie> movies;
    // Map to keep track of a user's latest watch activity for each movie
    // UserID -> (MovieID -> WatchActivity)
    private HashMap<String, HashMap<String, WatchActivity>> watchHistory;
    
    // Ordered list of all watch history logs
    private ArrayList<WatchActivity> watchLogs;

    public StreamingService() {
        users = new HashMap<>();
        movies = new HashMap<>();
        watchHistory = new HashMap<>();
        watchLogs = new ArrayList<>();
        
        // Add some dummy data to make testing easier
        addInitialData();
    }
    
    private void addInitialData() {
        addUser(new User("U001", "Alice"));
        addUser(new User("U002", "Bob"));
        
        addMovie(new Movie("M001", "Inception", "Sci-Fi", 148));
        addMovie(new Movie("M002", "The Dark Knight", "Action", 152));
        addMovie(new Movie("M003", "Interstellar", "Sci-Fi", 169));
    }

    public void addUser(User user) {
        users.put(user.getUserId(), user);
        watchHistory.put(user.getUserId(), new HashMap<>());
    }

    public void addMovie(Movie movie) {
        movies.put(movie.getMovieId(), movie);
    }

    public Collection<User> getAllUsers() {
        return users.values();
    }

    public Collection<Movie> getAllMovies() {
        return movies.values();
    }
    
    public User getUser(String userId) {
        return users.get(userId);
    }
    
    public Movie getMovie(String movieId) {
        return movies.get(movieId);
    }

    public void recordWatchActivity(String userId, String movieId, int position) throws Exception {
        if (!users.containsKey(userId)) throw new Exception("User not found!");
        if (!movies.containsKey(movieId)) throw new Exception("Movie not found!");
        
        Movie movie = movies.get(movieId);
        if (position < 0 || position > movie.getDuration()) {
            throw new Exception("Invalid watch position! Must be between 0 and " + movie.getDuration());
        }

        HashMap<String, WatchActivity> userHistory = watchHistory.get(userId);
        WatchActivity activity;
        
        if (userHistory.containsKey(movieId)) {
            // Update existing activity
            activity = userHistory.get(movieId);
            activity.setLastWatchedPosition(position);
        } else {
            // New watch activity
            activity = new WatchActivity(userId, movieId, position);
            userHistory.put(movieId, activity);
        }
        
        // Log to global history (for recent activity tracking)
        watchLogs.add(new WatchActivity(userId, movieId, position));
    }

    public List<WatchActivity> getUserHistoryLogs(String userId) {
        List<WatchActivity> history = new ArrayList<>();
        for (WatchActivity log : watchLogs) {
            if (log.getUserId().equals(userId)) {
                history.add(log);
            }
        }
        return history;
    }
    
    public int getResumePosition(String userId, String movieId) {
        HashMap<String, WatchActivity> userHistory = watchHistory.getOrDefault(userId, new HashMap<>());
        WatchActivity activity = userHistory.get(movieId);
        if (activity != null) {
            return activity.getLastWatchedPosition();
        }
        return 0;
    }

    // Bonus feature: Simple recommendation (Most watched movies based on logs)
    public List<Movie> getRecommendations() {
        HashMap<String, Integer> movieViewCounts = new HashMap<>();
        
        // Count views per movie
        for (WatchActivity log : watchLogs) {
            movieViewCounts.put(log.getMovieId(), movieViewCounts.getOrDefault(log.getMovieId(), 0) + 1);
        }
        
        // Sort by counts
        List<Map.Entry<String, Integer>> list = new ArrayList<>(movieViewCounts.entrySet());
        list.sort((a, b) -> b.getValue().compareTo(a.getValue())); // Descending order
        
        List<Movie> recommendations = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : list) {
            recommendations.add(movies.get(entry.getKey()));
        }
        return recommendations;
    }
}
