package coffeeshopCrud;

// Swing components
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.Box;

// Table header
import javax.swing.table.JTableHeader;

// AWT (layout & colors)
import java.awt.BorderLayout;
import java.awt.FlowLayout;

// Database
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * SuppliersPanel — full CRUD for the Suppliers table.
 */
public class SuppliersPanel extends BasePanel {

    JTextField fName, fContact;
    JComboBox<String> cbStatus;

    public SuppliersPanel(Connection conn) {
        super(conn);
        buildUI();
        loadData();
    }

    void buildUI() {
        fName    = AppTheme.textField(16);
        fContact = AppTheme.textField(16);
        cbStatus = AppTheme.comboBox("Active", "Inactive");

        add(buildHeader("", "Suppliers", "Manage supplier records and contact information"),
            BorderLayout.NORTH);

        JPanel formCard = AppTheme.card();
        formCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        formCard.add(AppTheme.label("Supplier Name:")); formCard.add(fName);
        formCard.add(AppTheme.label("Contact:"));        formCard.add(fContact);
        formCard.add(AppTheme.label("Status:"));         formCard.add(cbStatus);
        formCard.add(Box.createHorizontalStrut(10));
        formCard.add(buildButtonBar());

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(AppTheme.BG_MAIN);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        formWrapper.add(formCard, BorderLayout.CENTER);

        JScrollPane tablePane = buildTable(new String[]{"ID", "Supplier Name", "Contact", "Status"});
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

    void loadData() {
        model.setRowCount(0);
        try {
            ResultSet rs = conn.prepareStatement(
                "SELECT supplierID, supplierName, contactInfo, status FROM Suppliers ORDER BY supplierName"
            ).executeQuery();
            while (rs.next())
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)});
        } catch (SQLException e) {
            showMsg("Load error: " + e.getMessage());
        }
    }

    void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        set(fName,    model.getValueAt(row, 1));
        set(fContact, model.getValueAt(row, 2));
        cbStatus.setSelectedItem(model.getValueAt(row, 3));
    }

    int selectedID() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (int) model.getValueAt(row, 0);
    }

    void doAdd() {
        if (val(fName).isEmpty()) { showMsg("Supplier Name is required."); return; }
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Suppliers (supplierName, contactInfo, status) VALUES (?,?,?)");
            ps.setString(1, val(fName));
            ps.setString(2, val(fContact));
            ps.setString(3, (String) cbStatus.getSelectedItem());
            ps.executeUpdate();
            showMsg("✅ Supplier added!");
            doClear();
            loadData();
        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doUpdate() {
        
        int id = selectedID();
        if (id < 0) { showMsg("Select a supplier first."); return; }
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE Suppliers SET supplierName=?, contactInfo=?, status=? WHERE supplierID=?");
            ps.setString(1, val(fName));
            ps.setString(2, val(fContact));
            ps.setString(3, (String) cbStatus.getSelectedItem());
            ps.setInt(4, id);
            ps.executeUpdate();
            showMsg(" Supplier updated!");
            doClear();
            loadData();
        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doDelete() {
        int id = selectedID();
        if (id < 0) { showMsg("Select a supplier to delete."); return; }
        if (!confirm("Delete this supplier?")) return;
        try {
            conn.prepareStatement("DELETE FROM Suppliers WHERE supplierID=" + id).executeUpdate();
            showMsg("Supplier deleted.");
            doClear();
            loadData();
        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doClear() {
        fName.setText("");
        fContact.setText("");
        cbStatus.setSelectedIndex(0);
        table.clearSelection();
    }
}
