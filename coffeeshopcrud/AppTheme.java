package coffeeshopCrud;

// Swing core components
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;

// Table + rendering
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;

// AWT (UI styling)
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Borders
import javax.swing.border.LineBorder;

/**
 * AppTheme class
 * 
 * This class centralizes all UI styling for the Coffee Shop CRUD system.
 * It defines colors, fonts, and reusable styled components to ensure
 * a consistent look and feel across the application.
 */
public class AppTheme {
    
    // ── Color Palette (Main UI Colors) ──────────────────────────
    public static final Color BG_MAIN      = new Color(0xF5F0EB); // Main background
    public static final Color BG_PANEL     = new Color(0xFFFDF9); // Panel background
    public static final Color BG_CARD      = new Color(0xFFFFFF); // Card/containers
    public static final Color ACCENT       = new Color(0x6B3A2A); // Primary accent (coffee brown)
    public static final Color ACCENT_SOFT  = new Color(0xC17A52); // Softer accent
    public static final Color ACCENT_LIGHT = new Color(0xF0DFD0); // Light highlight
    public static final Color TEXT_DARK    = new Color(0x2C1A0E); // Main text color
    public static final Color TEXT_MID     = new Color(0x7A5C4A); // Secondary text
    public static final Color TEXT_LIGHT   = new Color(0xBFA98F); // Disabled/light text
    public static final Color DANGER       = new Color(0xC0392B); // Error/Delete color
    public static final Color SUCCESS      = new Color(0x27AE60); // Success color
    public static final Color WARNING      = new Color(0xE67E22); // Warning color
    public static final Color ROW_ALT      = new Color(0xFDF7F2); // Alternate row color

    // ── Fonts (Typography settings) ─────────────────────────────
    public static final Font FONT_TITLE  = new Font("Georgia", Font.BOLD, 20); // Titles
    public static final Font FONT_LABEL  = new Font("Trebuchet MS", Font.PLAIN, 13); // Labels
    public static final Font FONT_BOLD   = new Font("Trebuchet MS", Font.BOLD, 13); // Bold text
    public static final Font FONT_TABLE  = new Font("Trebuchet MS", Font.PLAIN, 12); // Table text
    public static final Font FONT_BTN    = new Font("Trebuchet MS", Font.BOLD, 12); // Buttons
    public static final Font FONT_SMALL  = new Font("Trebuchet MS", Font.PLAIN, 11); // Small text
    public static final Font FONT_MONO   = new Font("Courier New", Font.PLAIN, 12); // Monospace
    
    /**
     * Creates a custom styled button with hover and press effects.
     */
    public static JButton button(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {

            // Custom painting for rounded button and hover effects
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                // Enable smooth edges
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Change color depending on button state
                if (getModel().isPressed()) {
                    g2.setColor(bg.darker()); // Darker when clicked
                } else if (getModel().isRollover()) {
                    g2.setColor(bg.brighter()); // Brighter on hover
                } else {
                    g2.setColor(bg); // Normal state
                }

                // Draw rounded rectangle button background
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();

                // Draw text and default components
                super.paintComponent(g);
            }
        };

        // Apply styling
        btn.setFont(FONT_BTN);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Hand cursor
        btn.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16)); // Padding

        return btn;
    }

    // Predefined button styles for reuse
    public static JButton btnPrimary(String text)  { return button(text, ACCENT,       Color.WHITE); }
    public static JButton btnSecondary(String text) { return button(text, ACCENT_LIGHT, ACCENT); }
    public static JButton btnDanger(String text)    { return button(text, DANGER,        Color.WHITE); }
    public static JButton btnSuccess(String text)   { return button(text, SUCCESS,       Color.WHITE); }
    
    /**
     * Creates a styled text field.
     */
    public static JTextField textField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(FONT_LABEL);
        tf.setBackground(BG_CARD);
        tf.setForeground(TEXT_DARK);
        tf.setCaretColor(ACCENT); // Cursor color

        // Rounded border with padding
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_LIGHT, 1, true),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }
    
    /**
     * Creates a styled combo box (dropdown).
     */
    public static JComboBox<String> comboBox(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(FONT_LABEL);
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_DARK);
        return cb;
    }
    
    /**
     * Creates a standard label.
     */
    public static JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MID);
        return lbl;
    }
    
    /**
     * Creates a title label.
     */
    public static JLabel titleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(ACCENT);

        // Add spacing around title
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 0));
        return lbl;
    }
    
    /**
     * Applies consistent styling to tables.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setRowHeight(28);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_DARK);

        // Selection styling
        table.setSelectionBackground(ACCENT_LIGHT);
        table.setSelectionForeground(TEXT_DARK);

        // Grid and spacing
        table.setGridColor(new Color(0xEDE5DB));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        // Table header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(ACCENT);
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);
        
        // Custom renderer for alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int row, int col) {

                super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                setFont(FONT_TABLE);

                if (sel) {
                    setBackground(ACCENT_LIGHT);
                    setForeground(TEXT_DARK);
                } else {
                    // Alternate row colors
                    setBackground(row % 2 == 0 ? BG_CARD : ROW_ALT);
                    setForeground(TEXT_DARK);
                }

                // Cell padding
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }
    
    /**
     * Creates a card-style panel container.
     */
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);

        // Rounded border with padding
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_LIGHT, 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        return p;
    }
    
    /**
     * Creates a styled separator line.
     */
    public static JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(ACCENT_LIGHT);
        return sep;
    }
    
    /**
     * Applies global UI defaults using UIManager.
     * This ensures consistency across all Swing components.
     */
    public static void applyGlobalDefaults() {
        UIManager.put("TabbedPane.selected",         BG_PANEL);
        UIManager.put("TabbedPane.background",       BG_MAIN);
        UIManager.put("TabbedPane.foreground",       TEXT_MID);
        UIManager.put("TabbedPane.selectedForeground", ACCENT);
        UIManager.put("TabbedPane.font",             FONT_BOLD);

        UIManager.put("Panel.background",            BG_MAIN);
        UIManager.put("OptionPane.background",       BG_PANEL);
        UIManager.put("OptionPane.messageForeground",TEXT_DARK);

        UIManager.put("Button.font",                 FONT_BTN);
        UIManager.put("Label.font",                  FONT_LABEL);
        UIManager.put("TextField.font",              FONT_LABEL);
        UIManager.put("ComboBox.font",               FONT_LABEL);

        UIManager.put("ScrollPane.background",       BG_CARD);
        UIManager.put("Viewport.background",         BG_CARD);
    }
}