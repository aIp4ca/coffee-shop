package coffeeshopCrud;

// Swing components
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.Box;

// Table rendering
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// AWT (layout, colors)
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Component;
import java.awt.Color;

// Database
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Utilities
import java.util.ArrayList;
import java.util.List;

/**
 * StockDetails — CRUD for Stock_Details table, with low-stock highlighting.
 */
public class StockDetails extends BasePanel {

    JTextField fQty, fThreshold;
    JComboBox<String> cbItem;
    int[] itemIDs;

    public StockDetails(Connection conn) {
        super(conn);
        buildUI();
        loadData();
    }

    void buildUI() {
        fQty       = AppTheme.textField(9);
        fThreshold = AppTheme.textField(9);
        cbItem     = AppTheme.comboBox();

        add(buildHeader("", "Stock Details", "Track current inventory levels and minimum thresholds"),
            BorderLayout.NORTH);

        JPanel formCard = AppTheme.card();
        formCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        formCard.add(AppTheme.label("Item:"));           formCard.add(cbItem);
        formCard.add(AppTheme.label("Current Qty:"));    formCard.add(fQty);
        formCard.add(AppTheme.label("Min Threshold:"));  formCard.add(fThreshold);
        formCard.add(Box.createHorizontalStrut(10));
        formCard.add(buildButtonBar());

        // Legend chip
        JLabel lowLabel = new JLabel("  ⚠ = Low Stock ");
        lowLabel.setFont(AppTheme.FONT_SMALL);
        lowLabel.setOpaque(true);
        lowLabel.setBackground(new Color(0xFFF3CD));
        lowLabel.setForeground(AppTheme.WARNING);
        lowLabel.setBorder(BorderFactory.createLineBorder(AppTheme.WARNING, 1));
        formCard.add(lowLabel);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(AppTheme.BG_MAIN);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        formWrapper.add(formCard, BorderLayout.CENTER);

        JScrollPane tablePane = buildTable(
            new String[]{"StockID", "Item", "Current Qty", "Min Threshold", "Status"});

        // Custom renderer for the Status column (index 4)
        styleStatusColumn();

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(AppTheme.BG_MAIN);
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        tableWrapper.add(tablePane, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(AppTheme.BG_MAIN);
        center.add(formWrapper, BorderLayout.NORTH);
        center.add(tableWrapper, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(AppTheme.FONT_BOLD);        // bold font
        header.setForeground(AppTheme.TEXT_DARK);  // dark text color
        header.setBackground(AppTheme.ACCENT_LIGHT); // optional background color
        header.setOpaque(true);

    }

    void styleStatusColumn() {
        // Called after buildTable; table is now available
        // We'll apply it after loading — override in loadData indirectly
        // Renderer applied after first load via repaint.
    }

    void applyStatusRenderer() {
        
        table.getColumnModel().getColumn(4).setCellRenderer(
            new DefaultTableCellRenderer() {
                public Component getTableCellRendererComponent(
                        JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                    super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                    String status = v == null ? "" : v.toString();
                    if (status.contains("LOW")) {
                        setForeground(AppTheme.WARNING);
                        setFont(AppTheme.FONT_BOLD);
                    } else {
                        setForeground(AppTheme.SUCCESS);
                        setFont(AppTheme.FONT_TABLE);
                    }
                    if (sel) setBackground(AppTheme.ACCENT_LIGHT);
                    else setBackground(row % 2 == 0 ? AppTheme.BG_CARD : AppTheme.ROW_ALT);
                    setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                    return this;
                }
            }
        );
    }

    void loadData() {
        model.setRowCount(0);
        try {
            ResultSet rs = conn.prepareStatement(
                "SELECT itemID, itemName FROM Items ORDER BY itemName").executeQuery();
            cbItem.removeAllItems();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt(1));
                cbItem.addItem(rs.getString(2));
            }
            itemIDs = ids.stream().mapToInt(i -> i).toArray();

            rs = conn.prepareStatement(
                "SELECT s.stockID, i.itemName, s.currentQuantity, s.minThreshold, " +
                "IF(s.currentQuantity<=s.minThreshold,'⚠ LOW','✓ OK') " +
                "FROM Stock_Details s JOIN Items i ON s.itemID=i.itemID " +
                "ORDER BY i.itemName").executeQuery();
            while (rs.next())
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2),
                    rs.getDouble(3), rs.getDouble(4), rs.getString(5)});

            applyStatusRenderer();
        } catch (SQLException e) {
            showMsg("Load error: " + e.getMessage());
        }
    }

    void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        set(fQty,       model.getValueAt(row, 2));
        set(fThreshold, model.getValueAt(row, 3));
    }

    int selectedID() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (int) model.getValueAt(row, 0);
    }

    void doAdd() {
        if (val(fQty).isEmpty() || cbItem.getSelectedIndex() < 0) {
            showMsg("Select an item and enter Quantity.");
            return;
        }
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Stock_Details (itemID, currentQuantity, minThreshold) VALUES (?,?,?)");
            ps.setInt(1, itemIDs[cbItem.getSelectedIndex()]);
            ps.setDouble(2, Double.parseDouble(val(fQty)));
            ps.setDouble(3, val(fThreshold).isEmpty() ? 5 : Double.parseDouble(val(fThreshold)));
            ps.executeUpdate();
            showMsg("✅ Stock record added!");
            doClear();
            loadData();
        } catch (Exception e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doUpdate() {
        int id = selectedID();
        if (id < 0) { showMsg("Select a stock row first."); return; }
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE Stock_Details SET currentQuantity=?, minThreshold=? WHERE stockID=?");
            ps.setDouble(1, Double.parseDouble(val(fQty)));
            ps.setDouble(2, Double.parseDouble(val(fThreshold)));
            ps.setInt(3, id);
            ps.executeUpdate();
            showMsg("✅ Stock updated!");
            doClear();
            loadData();
        } catch (Exception e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doDelete() {
        int id = selectedID();
        if (id < 0) { showMsg("Select a row to delete."); return; }
        if (!confirm("Delete this stock record?")) return;
        try {
            conn.prepareStatement("DELETE FROM Stock_Details WHERE stockID=" + id).executeUpdate();
            showMsg("Record deleted.");
            doClear();
            loadData();
        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doClear() {
        fQty.setText("");
        fThreshold.setText("");
        table.clearSelection();
    }
}
