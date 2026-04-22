package coffeeshopCrud;

// Swing components
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.BorderFactory;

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

// Utilities
import java.util.ArrayList;
import java.util.List;

/**
 * TransactionsPanel — log and view inventory transactions (add-only).
 * Supports filtering by transaction type.
 */
public class TransactionsPanel extends BasePanel {

    JTextField fQtyChange, fSearch;
    JComboBox<String> cbStock, cbUser, cbType;
    int[] stockIDs, userIDs;

    public TransactionsPanel(Connection conn) {
        super(conn);
        buildUI();
        loadData();
    }

    void buildUI() {
        fQtyChange = AppTheme.textField(9);
        fSearch    = AppTheme.textField(14);
        cbStock    = AppTheme.comboBox();
        cbUser     = AppTheme.comboBox();
        cbType     = AppTheme.comboBox("Restock", "Sale", "Waste", "Adjustment");

        add(buildHeader("", "Transactions", "Log inventory restocks, sales, waste, and adjustments"),
            BorderLayout.NORTH);

        // ── form card ──────────────────────────────────────────
        JPanel formCard = AppTheme.card();
        formCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        formCard.add(AppTheme.label("Stock Item:")); formCard.add(cbStock);
        formCard.add(AppTheme.label("User:"));       formCard.add(cbUser);
        formCard.add(AppTheme.label("Type:"));       formCard.add(cbType);
        formCard.add(AppTheme.label("Qty Change:")); formCard.add(fQtyChange);

        JButton btnAddTx = AppTheme.btnPrimary("＋ Record Transaction");
        JButton btnRefreshTx = AppTheme.btnSecondary("⟳ Refresh");
        btnAddTx.addActionListener(e -> doAdd());
        btnRefreshTx.addActionListener(e -> loadData());
        formCard.add(btnAddTx);
        formCard.add(btnRefreshTx);

        JLabel hint = AppTheme.label("  ℹ Use negative value for Sale/Waste (e.g. -50)");
        hint.setForeground(AppTheme.TEXT_LIGHT);
        hint.setFont(AppTheme.FONT_SMALL);
        formCard.add(hint);

        // ── search card ────────────────────────────────────────
        JPanel searchCard = AppTheme.card();
        searchCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchCard.add(AppTheme.label("Filter by Type:"));
        searchCard.add(fSearch);
        JButton btnSearch = AppTheme.btnSecondary("🔍 Search");
        btnSearch.addActionListener(e -> searchByType());
        searchCard.add(btnSearch);
        JButton btnShowAll = AppTheme.btnSecondary("Show All");
        btnShowAll.addActionListener(e -> { fSearch.setText(""); loadData(); });
        searchCard.add(btnShowAll);

        JPanel topSection = new JPanel(new BorderLayout(0, 6));
        topSection.setBackground(AppTheme.BG_MAIN);
        topSection.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        topSection.add(formCard, BorderLayout.NORTH);
        topSection.add(searchCard, BorderLayout.SOUTH);

        JScrollPane tablePane = buildTable(
            new String[]{"Tx ID", "Item", "User", "Type", "Qty Change", "Date"});
        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(AppTheme.BG_MAIN);
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        tableWrapper.add(tablePane, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(AppTheme.BG_MAIN);
        center.add(topSection, BorderLayout.NORTH);
        center.add(tableWrapper, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(AppTheme.FONT_BOLD);        // bold font
        header.setForeground(AppTheme.TEXT_DARK);  // dark text color
        header.setBackground(AppTheme.ACCENT_LIGHT); // optional background color
        header.setOpaque(true);

    }

    void populateCombos() throws SQLException {
        ResultSet rs = conn.prepareStatement(
            "SELECT s.stockID, i.itemName FROM Stock_Details s " +
            "JOIN Items i ON s.itemID=i.itemID ORDER BY i.itemName").executeQuery();
        cbStock.removeAllItems();
        List<Integer> sids = new ArrayList<>();
        while (rs.next()) { sids.add(rs.getInt(1)); cbStock.addItem(rs.getString(2)); }
        stockIDs = sids.stream().mapToInt(i -> i).toArray();

        rs = conn.prepareStatement(
            "SELECT userID, username FROM Users ORDER BY username").executeQuery();
        cbUser.removeAllItems();
        List<Integer> uids = new ArrayList<>();
        while (rs.next()) { uids.add(rs.getInt(1)); cbUser.addItem(rs.getString(2)); }
        userIDs = uids.stream().mapToInt(i -> i).toArray();
    }

    void loadData() {
        model.setRowCount(0);
        try {
            populateCombos();
            ResultSet rs = conn.prepareStatement(
                "SELECT t.transactionID, i.itemName, u.username, t.transactionType, " +
                "t.quantityChange, t.transactionDate " +
                "FROM Transactions t " +
                "JOIN Stock_Details s ON t.stockID=s.stockID " +
                "JOIN Items i ON s.itemID=i.itemID " +
                "JOIN Users u ON t.userID=u.userID " +
                "ORDER BY t.transactionDate DESC").executeQuery();
            while (rs.next())
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getDouble(5), rs.getTimestamp(6)});
        } catch (SQLException e) {
            showMsg("Load error: " + e.getMessage());
        }
    }

    void searchByType() {
        String keyword = val(fSearch);
        model.setRowCount(0);
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT t.transactionID, i.itemName, u.username, t.transactionType, " +
                "t.quantityChange, t.transactionDate " +
                "FROM Transactions t " +
                "JOIN Stock_Details s ON t.stockID=s.stockID " +
                "JOIN Items i ON s.itemID=i.itemID " +
                "JOIN Users u ON t.userID=u.userID " +
                "WHERE t.transactionType LIKE ? ORDER BY t.transactionDate DESC");
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getDouble(5), rs.getTimestamp(6)});
        } catch (SQLException e) {
            showMsg("Search error: " + e.getMessage());
        }
    }

    void onRowSelected() { /* read-only rows */ }

    void doAdd() {
        if (val(fQtyChange).isEmpty() || cbStock.getSelectedIndex() < 0 || cbUser.getSelectedIndex() < 0) {
            showMsg("Please fill in all fields (Stock, User, Qty Change).");
            return;
        }
        try {
            double qty = Double.parseDouble(val(fQtyChange));
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Transactions (stockID, userID, quantityChange, transactionType) VALUES (?,?,?,?)");
            ps.setInt(1, stockIDs[cbStock.getSelectedIndex()]);
            ps.setInt(2, userIDs[cbUser.getSelectedIndex()]);
            ps.setDouble(3, qty);
            ps.setString(4, (String) cbType.getSelectedItem());
            ps.executeUpdate();

            // Auto-update stock quantity
            PreparedStatement ups = conn.prepareStatement(
                "UPDATE Stock_Details SET currentQuantity = currentQuantity + ? WHERE stockID = ?");
            ups.setDouble(1, qty);
            ups.setInt(2, stockIDs[cbStock.getSelectedIndex()]);
            ups.executeUpdate();

            showMsg("✅ Transaction recorded! Stock quantity updated.");
            doClear();
            loadData();
        } catch (Exception e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doUpdate() { /* transactions are immutable */ }
    void doDelete() { /* transactions are immutable */ }

    void doClear() {
        fQtyChange.setText("");
        table.clearSelection();
    }
}
