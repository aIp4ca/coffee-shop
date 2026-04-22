package coffeeshopCrud;

// Swing components
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.BorderFactory;


// Table model
import javax.swing.table.DefaultTableModel;

// AWT (layout + UI components)
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Color;

// Database
import java.sql.Connection;

/**
 * BasePanel (Abstract Class)
 * 
 * This serves as a reusable parent class for all panels in the system.
 * It provides common UI components (table, buttons, forms) and basic
 * CRUD structure that child classes will implement.
 */
public abstract class BasePanel extends JPanel {

    // Database connection
    Connection conn;

    // Table and model for displaying data
    JTable table;
    DefaultTableModel model;

    // Panel for input form (to be defined in child classes)
    JPanel formPanel;

    // CRUD buttons
    JButton btnAdd, btnUpdate, btnDelete, btnClear, btnRefresh;

    /**
     * Constructor: initializes panel layout and background
     */
    public BasePanel(Connection conn) {
        this.conn = conn;
        setLayout(new BorderLayout(0, 0)); // Layout manager
        setBackground(AppTheme.BG_MAIN);   // Apply theme background
    }
    
    /**
     * Builds a table with given column names
     */
    JScrollPane buildTable(String[] columns) {

        // Create table model (non-editable cells)
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { 
                return false; // Prevent editing directly in table
            }
        };

        // Create table using the model
        table = new JTable(model);

        // Allow only one row selection at a time
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Add listener for row selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) 
                onRowSelected(); // Call abstract method
        });

        // Apply custom styling
        AppTheme.styleTable(table);

        // Wrap table inside scroll pane
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(AppTheme.BG_CARD);

        return sp;
    }
    
    /**
     * Builds a button bar with CRUD actions
     */
    JPanel buildButtonBar() {

        JPanel bp = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bp.setBackground(AppTheme.BG_MAIN);

        // Create styled buttons using AppTheme
        btnAdd     = AppTheme.btnPrimary("Add");
        btnUpdate  = AppTheme.btnSecondary("Update");
        btnDelete  = AppTheme.btnDanger("Delete");
        btnClear   = AppTheme.btnSecondary("Clear");
        btnRefresh = AppTheme.btnSecondary("Refresh");

        // Add buttons to panel
        bp.add(btnAdd);
        bp.add(btnUpdate);
        bp.add(btnDelete);
        bp.add(btnClear);
        bp.add(btnRefresh);

        // Assign actions to buttons
        btnAdd    .addActionListener(e -> doAdd());
        btnUpdate .addActionListener(e -> doUpdate());
        btnDelete .addActionListener(e -> doDelete());
        btnClear  .addActionListener(e -> doClear());
        btnRefresh.addActionListener(e -> loadData());

        return bp;
    }
    
    /**
     * Displays an information message dialog
     */
    void showMsg(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice",
            JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Displays a confirmation dialog (Yes/No)
     */
    boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * Gets trimmed value from a text field
     */
    String val(JTextField f) { 
        return f.getText().trim(); 
    }

    /**
     * Sets value into a text field (handles null safely)
     */
    void set(JTextField f, Object v) { 
        f.setText(v == null ? "" : v.toString()); 
    }
    
    /**
     * Builds a styled header with title and subtitle
     */
    JPanel buildHeader(String icon, String title, String subtitle) {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.ACCENT);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Main title with icon
        JLabel lTitle = new JLabel(icon + "  " + title);
        lTitle.setFont(AppTheme.FONT_TITLE);
        lTitle.setForeground(Color.WHITE);

        // Subtitle text
        JLabel lSub = new JLabel(subtitle);
        lSub.setFont(AppTheme.FONT_SMALL);
        lSub.setForeground(new Color(0xF5DCC8));

        // Container for title + subtitle
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(lTitle);
        text.add(lSub);

        header.add(text, BorderLayout.CENTER);
        return header;
    }
    
    // ── Abstract Methods (must be implemented by child classes) ──

    abstract void loadData();     // Load data from database into table
    abstract void onRowSelected(); // Trigger when table row is clicked
    abstract void doAdd();       // Add new record
    abstract void doUpdate();    // Update selected record
    abstract void doDelete();    // Delete selected record
    abstract void doClear();     // Clear input fields
}