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

public class UsersPanel extends BasePanel {

    JTextField fUsername, fPassword;
    JComboBox<String> cbRole;

    public UsersPanel(Connection conn) {
        super(conn);
        buildUI();
        loadData();
    }

    void buildUI() {
        
        fUsername = AppTheme.textField(14);
        fPassword = AppTheme.textField(14);
        cbRole    = AppTheme.comboBox("Admin", "Staff", "Barista");

        add(buildHeader("", "Users", "Manage system users, roles, and access credentials"),
            BorderLayout.NORTH);

        JPanel formCard = AppTheme.card();
        formCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        formCard.add(AppTheme.label("Username:")); formCard.add(fUsername);
        formCard.add(AppTheme.label("Password:")); formCard.add(fPassword);
        formCard.add(AppTheme.label("Role:"));     formCard.add(cbRole);
        formCard.add(Box.createHorizontalStrut(10));
        formCard.add(buildButtonBar());

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(AppTheme.BG_MAIN);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        formWrapper.add(formCard, BorderLayout.CENTER);

        JScrollPane tablePane = buildTable(new String[]{"ID", "Username", "Role", "Created At"});
        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(AppTheme.BG_MAIN);
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        tableWrapper.add(tablePane);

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
                "SELECT userID, username, role, createdAt FROM Users ORDER BY username"
            ).executeQuery();
            while (rs.next())
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3), rs.getTimestamp(4)});
        } catch (SQLException e) {
            showMsg("Load error: " + e.getMessage());
        }
    }

    void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        set(fUsername, model.getValueAt(row, 1));
        cbRole.setSelectedItem(model.getValueAt(row, 2));
    }

    int selectedID() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (int) model.getValueAt(row, 0);
    }

    void doAdd() {
        if (val(fUsername).isEmpty() || val(fPassword).isEmpty()) {
            showMsg("Username and Password are required.");
            return;
        }
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Users (username, password, role) VALUES (?,?,?)");
            ps.setString(1, val(fUsername));
            ps.setString(2, val(fPassword));
            ps.setString(3, (String) cbRole.getSelectedItem());
            ps.executeUpdate();
            showMsg("✅ User added!");
            doClear();
            loadData();
        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doUpdate() {
        int id = selectedID();
        if (id < 0) { showMsg("Select a user first."); return; }
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE Users SET username=?, role=? WHERE userID=?");
            ps.setString(1, val(fUsername));
            ps.setString(2, (String) cbRole.getSelectedItem());
            ps.setInt(3, id);
            ps.executeUpdate();
            showMsg("✅ User updated!");
            doClear();
            loadData();
        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doDelete() {
        int id = selectedID();
        if (id < 0) { showMsg("Select a user to delete."); return; }
        if (!confirm("Delete this user?")) return;
        try {
            conn.prepareStatement("DELETE FROM Users WHERE userID=" + id).executeUpdate();
            showMsg("User deleted.");
            doClear();
            loadData();
        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage());
        }
    }

    void doClear() {
        fUsername.setText("");
        fPassword.setText("");
        cbRole.setSelectedIndex(0);
        table.clearSelection();
    }
}
