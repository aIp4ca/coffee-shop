package coffeeshopCrud;

// Swing components
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.Box;

// Table
import javax.swing.table.JTableHeader;

// AWT (layouts)
import java.awt.BorderLayout;
import java.awt.FlowLayout;

// Database
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

// Collections
import java.util.ArrayList;
import java.util.List;

/**
 * ItemsPanel
 * 
 * This panel manages all CRUD operations for items (products).
 * It allows the user to add, update, delete, and view coffee shop items.
 */

public class ItemsPanel extends BasePanel {

    // Input fields
    JTextField fName, fUnit;
    JComboBox<String> cbSupplier;

    // Stores supplier IDs corresponding to combo box items
    int[] supplierIDs;

    /**
     * Constructor: initializes UI and loads data
     */
    public ItemsPanel(Connection conn) {
        super(conn);
        buildUI();
        loadData();
    }

    /**
     * Builds the user interface
     */
    void buildUI() {

        // Create input fields
        fName      = AppTheme.textField(15);
        fUnit      = AppTheme.textField(10);
        cbSupplier = AppTheme.comboBox();
        
        // Header section
        add(buildHeader("","Items", 
            "Manage coffee shop products — beans, milk, cups, syrups, etc."),
            BorderLayout.NORTH);
        
        // Form card (input area)
        JPanel formCard = AppTheme.card();
        formCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));

        formCard.add(AppTheme.label("Item Name:"));  formCard.add(fName);
        formCard.add(AppTheme.label("Unit:"));        formCard.add(fUnit);
        formCard.add(AppTheme.label("Supplier:"));    formCard.add(cbSupplier);

        // Add spacing and buttons
        formCard.add(Box.createHorizontalStrut(10));
        formCard.add(buildButtonBar());

        // Wrapper for spacing
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(AppTheme.BG_MAIN);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        formWrapper.add(formCard, BorderLayout.CENTER);

        add(formWrapper, BorderLayout.CENTER);
        
        // Table section
        JScrollPane tablePane = buildTable(
            new String[]{"ID", "Item Name", "Unit", "Supplier"});

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(AppTheme.BG_MAIN);
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        tableWrapper.add(tablePane, BorderLayout.CENTER);

        // Combine form + table
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(AppTheme.BG_MAIN);
        center.add(formWrapper, BorderLayout.NORTH);
        center.add(tableWrapper, BorderLayout.CENTER);
        
        remove(formWrapper);
        add(center, BorderLayout.CENTER);
        
        // Customize table header
        JTableHeader header = table.getTableHeader();
        header.setFont(AppTheme.FONT_BOLD);
        header.setForeground(AppTheme.TEXT_DARK);
        header.setBackground(AppTheme.ACCENT_LIGHT);
        header.setOpaque(true);
    }

    /**
     * Loads suppliers and item data from database
     */
    void loadData() {
        
        model.setRowCount(0);
        try {
            // Load active suppliers into combo box
            PreparedStatement ps = conn.prepareStatement(
                "SELECT supplierID, supplierName FROM Suppliers WHERE status='Active'");
            ResultSet rs = ps.executeQuery();

            cbSupplier.removeAllItems();
            List<Integer> ids = new ArrayList<>();

            while (rs.next()) {
                ids.add(rs.getInt(1));
                cbSupplier.addItem(rs.getString(2));
            }

            // Convert list to array for mapping
            supplierIDs = ids.stream().mapToInt(i -> i).toArray();
            
            // Load items with supplier names
            ps = conn.prepareStatement(
                "SELECT i.itemID, i.itemName, i.unit, IFNULL(s.supplierName,'—') " +
                "FROM Items i LEFT JOIN Suppliers s ON i.supplierID=s.supplierID " +
                "ORDER BY i.itemName");

            rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4)
                });
            }

        } catch (SQLException e) {
            showMsg("Load error: " + e.getMessage());
        }
    }

    /**
     * Triggered when a table row is selected
     */
    void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        set(fName, model.getValueAt(row, 1));
        set(fUnit, model.getValueAt(row, 2));
    }

    /**
     * Gets selected item ID from table
     */
    int selectedID() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (int) model.getValueAt(row, 0);
    }

    /**
     * Adds a new item and creates default stock record
     */
    void doAdd() {
        if (val(fName).isEmpty() || val(fUnit).isEmpty()) {
            showMsg("Please fill in Item Name and Unit.");
            return;
        }

        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Items (itemName, unit, supplierID) VALUES (?,?,?)",
                Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, val(fName));
            ps.setString(2, val(fUnit));

            int sid = (cbSupplier.getSelectedIndex() >= 0)
                ? supplierIDs[cbSupplier.getSelectedIndex()] : -1;

            if (sid > 0) ps.setInt(3, sid);
            else ps.setNull(3, Types.INTEGER);

            ps.executeUpdate();

            // Get generated item ID
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int newItemID = keys.getInt(1);

                // Insert default stock record
                PreparedStatement psStock = conn.prepareStatement(
                    "INSERT INTO Stock_Details (itemID, currentQuantity, minThreshold) VALUES (?,?,?)");

                psStock.setInt(1, newItemID);
                psStock.setDouble(2, 0); // default quantity
                psStock.setDouble(3, 5); // default threshold
                psStock.executeUpdate();
            }

            showMsg("✅ Item added successfully and stock record created!");
            doClear();
            loadData();

        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    /**
     * Updates selected item
     */
    void doUpdate() {
        int id = selectedID();
        if (id < 0) {
            showMsg("Select an item from the table first.");
            return;
        }

        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE Items SET itemName=?, unit=?, supplierID=? WHERE itemID=?");

            ps.setString(1, val(fName));
            ps.setString(2, val(fUnit));

            int sid = (cbSupplier.getSelectedIndex() >= 0)
                ? supplierIDs[cbSupplier.getSelectedIndex()] : -1;

            if (sid > 0) ps.setInt(3, sid);
            else ps.setNull(3, Types.INTEGER);

            ps.setInt(4, id);
            ps.executeUpdate();

            showMsg("✅ Item updated!");
            doClear();
            loadData();

        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    /**
     * Deletes selected item and its stock record
     */
    void doDelete() {
        int id = selectedID();

        if (id < 0) {
            showMsg("Select an item to delete.");
            return;
        }

        if (!confirm("Delete this item? This cannot be undone.")) return;

        try {
            conn.prepareStatement(
                "DELETE FROM Stock_Details WHERE itemID=" + id).executeUpdate();

            conn.prepareStatement(
                "DELETE FROM Items WHERE itemID=" + id).executeUpdate();

            showMsg("Item deleted.");
            doClear();
            loadData();

        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    /**
     * Clears input fields and table selection
     */
    void doClear() {
        fName.setText("");
        fUnit.setText("");
        table.clearSelection();
    }
}