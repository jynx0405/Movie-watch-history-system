import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainUI extends JFrame {
    private StreamingService service;

    // UI Components for "Add User" tab
    private JTextField userIdField;
    private JTextField nameField;

    // UI Components for "Add Movie" tab
    private JTextField movieIdField;
    private JTextField titleField;
    private JTextField genreField;
    private JTextField durationField;

    // Shared Components
    private JComboBox<User> watchUserCombo;
    private JComboBox<Movie> watchMovieCombo;
    private JComboBox<User> historyUserCombo;

    public MainUI(StreamingService service) {
        this.service = service;
        setTitle("Movie Streaming Watch History System");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        tabbedPane.addTab("Add User", createAddUserPanel());
        tabbedPane.addTab("Add Movie", createAddMoviePanel());
        tabbedPane.addTab("Watch Movie", createWatchMoviePanel());
        tabbedPane.addTab("View History", createViewHistoryPanel());

        add(tabbedPane);
        refreshDropdowns();
    }

    private JPanel createAddUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 20));
        formPanel.setBorder(new EmptyBorder(50, 50, 50, 50));

        formPanel.add(new JLabel("User ID:"));
        userIdField = new JTextField();
        formPanel.add(userIdField);

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        JButton addButton = new JButton("Add User");
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        addButton.setBackground(new Color(70, 130, 180));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);

        addButton.addActionListener(e -> {
            String id = userIdField.getText().trim();
            String name = nameField.getText().trim();

            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            service.addUser(new User(id, name));
            JOptionPane.showMessageDialog(this, "User added successfully!");
            userIdField.setText("");
            nameField.setText("");
            refreshDropdowns();
        });

        panel.add(formPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(addButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAddMoviePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 20));
        formPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        formPanel.add(new JLabel("Movie ID:"));
        movieIdField = new JTextField();
        formPanel.add(movieIdField);

        formPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        formPanel.add(titleField);

        formPanel.add(new JLabel("Genre:"));
        genreField = new JTextField();
        formPanel.add(genreField);

        formPanel.add(new JLabel("Duration (mins):"));
        durationField = new JTextField();
        formPanel.add(durationField);

        JButton addButton = new JButton("Add Movie");
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        addButton.setBackground(new Color(70, 130, 180));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);

        addButton.addActionListener(e -> {
            try {
                String id = movieIdField.getText().trim();
                String title = titleField.getText().trim();
                String genre = genreField.getText().trim();
                int duration = Integer.parseInt(durationField.getText().trim());

                if (id.isEmpty() || title.isEmpty() || genre.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                service.addMovie(new Movie(id, title, genre, duration));
                JOptionPane.showMessageDialog(this, "Movie added successfully!");
                movieIdField.setText("");
                titleField.setText("");
                genreField.setText("");
                durationField.setText("");
                refreshDropdowns();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Duration must be a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(formPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(addButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createWatchMoviePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 20));
        formPanel.setBorder(new EmptyBorder(50, 50, 50, 50));

        formPanel.add(new JLabel("Select User:"));
        watchUserCombo = new JComboBox<>();
        formPanel.add(watchUserCombo);

        formPanel.add(new JLabel("Select Movie:"));
        watchMovieCombo = new JComboBox<>();
        formPanel.add(watchMovieCombo);
        
        JLabel infoLabel = new JLabel("Select to watch and update progress...");
        infoLabel.setForeground(Color.GRAY);
        formPanel.add(new JLabel(""));
        formPanel.add(infoLabel);

        JButton watchButton = new JButton("Watch / Update Progress");
        watchButton.setFont(new Font("Arial", Font.BOLD, 14));
        watchButton.setBackground(new Color(34, 139, 34)); // Forest Green
        watchButton.setForeground(Color.WHITE);
        watchButton.setFocusPainted(false);

        watchButton.addActionListener(e -> {
            User user = (User) watchUserCombo.getSelectedItem();
            Movie movie = (Movie) watchMovieCombo.getSelectedItem();

            if (user == null || movie == null) {
                JOptionPane.showMessageDialog(this, "Please select both a User and a Movie.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int resumePos = service.getResumePosition(user.getUserId(), movie.getMovieId());
            String posStr = JOptionPane.showInputDialog(this, 
                    "Movie: " + movie.getTitle() + " (" + movie.getDuration() + " mins)\n" +
                    "Last watched position: " + resumePos + " mins\n\n" +
                    "Enter new watch position (in mins):", resumePos);

            if (posStr == null) return; // User canceled

            try {
                int position = Integer.parseInt(posStr.trim());
                service.recordWatchActivity(user.getUserId(), movie.getMovieId(), position);
                JOptionPane.showMessageDialog(this, "Watch progress updated!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(formPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(watchButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JPanel createViewHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Select User:"));
        historyUserCombo = new JComboBox<>();
        topPanel.add(historyUserCombo);

        JButton viewButton = new JButton("View History");
        viewButton.setBackground(new Color(70, 130, 180));
        viewButton.setForeground(Color.WHITE);
        viewButton.setFocusPainted(false);
        topPanel.add(viewButton);

        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = {"Movie", "Pos (mins)", "Timestamp"};
        DefaultTableModel tableModel = new DefaultTableModel(cols, 0);
        JTable historyTable = new JTable(tableModel);
        historyTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        viewButton.addActionListener(e -> {
            User user = (User) historyUserCombo.getSelectedItem();
            if (user != null) {
                tableModel.setRowCount(0); // Clear table
                java.util.List<WatchActivity> history = service.getUserHistoryLogs(user.getUserId());
                if (history.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No watch history found for this user.");
                } else {
                    for (WatchActivity act : history) {
                        Movie m = service.getMovie(act.getMovieId());
                        String movieTitle = (m != null) ? m.getTitle() : "Unknown";
                        tableModel.addRow(new Object[]{
                                movieTitle, 
                                act.getLastWatchedPosition(), 
                                act.getFormattedTimestamp()
                        });
                    }
                }
            }
        });
        
        // Recommendations feature
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Recommendations (Most Watched)"));
        JTextArea recArea = new JTextArea(3, 20);
        recArea.setEditable(false);
        recArea.setBackground(new Color(240, 240, 240));
        bottomPanel.add(new JScrollPane(recArea), BorderLayout.CENTER);
        
        JButton refreshRecButton = new JButton("Refresh");
        bottomPanel.add(refreshRecButton, BorderLayout.EAST);
        
        refreshRecButton.addActionListener(e -> {
            java.util.List<Movie> recs = service.getRecommendations();
            if (recs.isEmpty()) {
                recArea.setText("Not enough data for recommendations.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            int count = 1;
            for (Movie m : recs) {
                if (count > 3) break; // Top 3
                sb.append(count).append(". ").append(m.getTitle()).append(" (").append(m.getGenre()).append(")\n");
                count++;
            }
            recArea.setText(sb.toString().trim());
        });

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshDropdowns() {
        if (watchUserCombo == null) return;

        watchUserCombo.removeAllItems();
        historyUserCombo.removeAllItems();
        watchMovieCombo.removeAllItems();

        for (User u : service.getAllUsers()) {
            watchUserCombo.addItem(u);
            historyUserCombo.addItem(u);
        }

        for (Movie m : service.getAllMovies()) {
            watchMovieCombo.addItem(m);
        }
    }
}
