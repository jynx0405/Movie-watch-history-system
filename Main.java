import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Run UI on event dispatch thread
        SwingUtilities.invokeLater(() -> {
            StreamingService service = new StreamingService();
            MainUI ui = new MainUI(service);
            ui.setVisible(true);
        });
    }
}
