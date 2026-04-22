package coffeeshopCrud;

// Swing components
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.SwingUtilities;
import javax.swing.BorderFactory;

// AWT
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Color;

// Database
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * CoffeeShopApp (Main Class)
 * 
 * This is the main entry point of the Coffee Shop Inventory System.
 * It initializes the UI, connects to the database, and loads all panels.
 */
public class CoffeeShopApp extends JFrame {
    
    // Database connection details
    static final String DB_URL  = "jdbc:mysql://localhost:3306/coffee_shop_db";
    static final String DB_USER = "root";
    static final String DB_PASS = "";

    Connection conn; // Holds database connection

    /**
     * Main method (program starts here)
     */
    public static void main(String[] args) {

        // Apply custom theme styles
        AppTheme.applyGlobalDefaults();

        // Set system look and feel (native OS appearance)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Launch UI safely in Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new CoffeeShopApp().setVisible(true));
    }

    /**
     * Constructor: initializes window, connects DB, and builds UI
     */
    public CoffeeShopApp() {

        setTitle("Coffee Shop Inventory System"); // Window title
        setSize(1050, 660);                      // Default size
        setMinimumSize(new Dimension(900, 580)); // Minimum size
        setDefaultCloseOperation(EXIT_ON_CLOSE); // Close app on exit
        setLocationRelativeTo(null);             // Center on screen
        getContentPane().setBackground(AppTheme.BG_MAIN);

        connectDB(); // Connect to MySQL database
        buildUI();   // Build graphical interface
    }

    /**
     * Establishes connection to MySQL database
     */
    void connectDB() {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to database
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            System.out.println("✅ Connected to database.");
        } catch (Exception e) {

            // Show error message if connection fails
            JOptionPane.showMessageDialog(null,
                "Cannot connect to database!\n\n" + e.getMessage() +
                "\n\nMake sure:\n" +
                "  • MySQL server is running\n" +
                "  • DB credentials are correct in CoffeeShopApp.java\n" +
                "  • coffee_shop_schema.sql has been executed",
                "Database Connection Error", JOptionPane.ERROR_MESSAGE);

            System.exit(1); // Stop program if DB fails
        }
    }

    /**
     * Builds the main user interface
     */
    void buildUI() {
        
        // Create tabbed pane (top navigation)
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(AppTheme.BG_MAIN);
        tabs.setForeground(AppTheme.TEXT_MID);
        tabs.setBorder(BorderFactory.createEmptyBorder());

        // Add tabs (each panel handles a specific module)
        tabs.addTab("Items",        new ItemsPanel(conn));
        tabs.addTab("Suppliers",    new SuppliersPanel(conn));
        tabs.addTab("Stock",        new StockDetails(conn));
        tabs.addTab("Transactions", new TransactionsPanel(conn));
        tabs.addTab("Users",        new UsersPanel(conn));
        
        // ── Status Bar (bottom of window) ──────────────────────
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(AppTheme.ACCENT);
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));

        // Left side: connection info
        JLabel lblStatus = new JLabel("Connected  •  coffee_shop_db  •  " + DB_URL);
        lblStatus.setFont(AppTheme.FONT_SMALL);
        lblStatus.setForeground(new Color(0xF0D8C0));

        // Right side: app version
        JLabel lblApp = new JLabel("Coffee Shop Inventory v1.0");
        lblApp.setFont(AppTheme.FONT_SMALL);
        lblApp.setForeground(new Color(0xF0D8C0));

        statusBar.add(lblStatus, BorderLayout.WEST);
        statusBar.add(lblApp, BorderLayout.EAST);

        // Add components to main frame
        add(tabs, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }
}