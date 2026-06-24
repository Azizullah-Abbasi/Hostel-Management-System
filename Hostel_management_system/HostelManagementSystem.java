import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;

/**
 * HOSTEL MANAGEMENT SYSTEM - Complete Single File Java Application
 * Author: Azizullah Abbasi
 *
 * HOW TO COMPILE AND RUN:
 * 1. Download MySQL JDBC Driver (mysql-connector-j-x.x.x.jar) from https://dev.mysql.com/downloads/connector/j/
 * 2. Place the .jar in the same folder as this file
 * 3. Compile: javac -cp ".;mysql-connector-j-x.x.x.jar" HostelManagementSystem.java   (Windows)
 *             javac -cp ".:mysql-connector-j-x.x.x.jar" HostelManagementSystem.java   (Linux/Mac)
 * 4. Run:     java  -cp ".;mysql-connector-j-x.x.x.jar" HostelManagementSystem        (Windows)
 *             java  -cp ".:mysql-connector-j-x.x.x.jar" HostelManagementSystem        (Linux/Mac)
 *
 * OR simply open in an IDE (IntelliJ/Eclipse), add the MySQL connector JAR to the project,
 * and run the main() method.
 *
 * Update DB_URL, DB_USER, DB_PASS below to match your MySQL setup before running.
 */
public class HostelManagementSystem {

    // ─── DATABASE CONFIG ─────────────────────────────────────────────────────
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/hostel_management";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";          // ← change if needed
    // ─────────────────────────────────────────────────────────────────────────

    // Colour palette
    private static final Color C_BG      = new Color(15,  20,  35);
    private static final Color C_PANEL   = new Color(22,  30,  50);
    private static final Color C_CARD    = new Color(30,  42,  68);
    private static final Color C_ACCENT  = new Color(64, 169, 255);
    private static final Color C_ACCENT2 = new Color(100, 220, 180);
    private static final Color C_TEXT    = new Color(220, 230, 255);
    private static final Color C_MUTED   = new Color(120, 140, 180);
    private static final Color C_SUCCESS = new Color(80,  200, 120);
    private static final Color C_WARN    = new Color(255, 180,  50);
    private static final Color C_DANGER  = new Color(255,  90,  90);

    private JFrame mainFrame;
    private Connection conn;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JLabel statusLabel;

    // ─── ENTRY POINT ─────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new HostelManagementSystem().start();
        });
    }

    private void start() {
        showLoginDialog();
    }

    // ─── LOGIN DIALOG ─────────────────────────────────────────────────────────
    private void showLoginDialog() {
        JDialog dlg = new JDialog((Frame) null, "Hostel Management — Login", true);
        dlg.setSize(420, 340);
        dlg.setLocationRelativeTo(null);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);
        root.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("HOSTEL MANAGEMENT", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 18));
        title.setForeground(C_ACCENT);
        JLabel sub = new JLabel("Database Connection Setup", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(C_MUTED);

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setOpaque(false);
        top.add(title); top.add(sub);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 12));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(24, 0, 20, 0));

        JTextField urlF  = styledField(DB_URL);
        JTextField userF = styledField(DB_USER);
        JPasswordField passF = new JPasswordField(DB_PASS);
        styleField(passF);

        form.add(label("DB URL:")); form.add(urlF);
        form.add(label("Username:")); form.add(userF);
        form.add(label("Password:")); form.add(passF);

        JLabel errLabel = new JLabel(" ", SwingConstants.CENTER);
        errLabel.setForeground(C_DANGER);
        errLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JButton btn = new JButton("Connect & Launch");
        styleButton(btn, C_ACCENT);
        btn.addActionListener(e -> {
            btn.setEnabled(false);
            btn.setText("Connecting…");
            String url  = urlF.getText().trim();
            String user = userF.getText().trim();
            String pass = new String(passF.getPassword());
            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                Exception ex;
                protected Boolean doInBackground() {
                    try { conn = DriverManager.getConnection(url, user, pass); return true; }
                    catch (Exception e) { ex = e; return false; }
                }
                protected void done() {
                    try {
                        if (get()) { dlg.dispose(); buildMainWindow(); }
                        else { errLabel.setText(ex.getMessage()); btn.setEnabled(true); btn.setText("Connect & Launch"); }
                    } catch (Exception ignored) {}
                }
            };
            worker.execute();
        });

        root.add(top, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(btn, BorderLayout.NORTH);
        south.add(errLabel, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
        if (conn == null) System.exit(0);
    }

    // ─── MAIN WINDOW ──────────────────────────────────────────────────────────
    private void buildMainWindow() {
        mainFrame = new JFrame("Hostel Management System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1200, 720);
        mainFrame.setMinimumSize(new Dimension(900, 600));
        mainFrame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        mainFrame.setContentPane(root);
        mainFrame.setVisible(true);
        showPanel("dashboard");
    }

    // ─── SIDEBAR ──────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(C_PANEL);
        sb.setPreferredSize(new Dimension(200, 0));
        sb.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel logo = new JLabel("HMS", SwingConstants.CENTER);
        logo.setFont(new Font("Monospaced", Font.BOLD, 28));
        logo.setForeground(C_ACCENT);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setMaximumSize(new Dimension(200, 50));

        JLabel logoSub = new JLabel("Hostel Manager", SwingConstants.CENTER);
        logoSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        logoSub.setForeground(C_MUTED);
        logoSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoSub.setMaximumSize(new Dimension(200, 24));

        sb.add(logo);
        sb.add(logoSub);
        sb.add(Box.createVerticalStrut(28));
        sb.add(sidebarSep());

        String[][] items = {
            {"dashboard", "⬛  Dashboard"},
            {"students",  "👤  Students"},
            {"rooms",     "🏠  Rooms"},
            {"fees",      "💰  Fees"},
            {"complaints","⚠  Complaints"},
            {"staff",     "👥  Staff"},
        };
        for (String[] item : items) {
            sb.add(sidebarBtn(item[0], item[1]));
        }
        sb.add(Box.createVerticalGlue());
        sb.add(sidebarSep());

        JButton exitBtn = new JButton("✕  Exit");
        exitBtn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        exitBtn.setForeground(C_DANGER);
        exitBtn.setBackground(C_PANEL);
        exitBtn.setBorderPainted(false);
        exitBtn.setFocusPainted(false);
        exitBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.setMaximumSize(new Dimension(180, 36));
        exitBtn.addActionListener(e -> System.exit(0));
        sb.add(Box.createVerticalStrut(8));
        sb.add(exitBtn);

        return sb;
    }

    private JComponent sidebarSep() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(50, 65, 100));
        sep.setMaximumSize(new Dimension(160, 2));
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        wrap.setOpaque(false);
        wrap.add(sep);
        return wrap;
    }

    private JButton sidebarBtn(String panel, String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setForeground(C_TEXT);
        b.setBackground(C_PANEL);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(190, 40));
        b.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
        b.addActionListener(e -> showPanel(panel));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(C_CARD); b.setForeground(C_ACCENT); }
            public void mouseExited(MouseEvent e)  { b.setBackground(C_PANEL); b.setForeground(C_TEXT); }
        });
        return b;
    }

    // ─── CONTENT AREA ─────────────────────────────────────────────────────────
    private JPanel buildContent() {
        cardLayout  = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(C_BG);
        contentPanel.add(buildDashboard(),  "dashboard");
        contentPanel.add(buildStudents(),   "students");
        contentPanel.add(buildRooms(),      "rooms");
        contentPanel.add(buildFees(),       "fees");
        contentPanel.add(buildComplaints(), "complaints");
        contentPanel.add(buildStaff(),      "staff");
        return contentPanel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        bar.setBackground(C_PANEL);
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        statusLabel.setForeground(C_MUTED);
        bar.add(statusLabel);
        return bar;
    }

    private void showPanel(String name) {
        cardLayout.show(contentPanel, name);
        if ("dashboard".equals(name)) refreshDashboard();
    }

    private void setStatus(String msg) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(msg));
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DASHBOARD
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel dashboardPanel;
    private JLabel[] statValues = new JLabel[6];

    private JPanel buildDashboard() {
        dashboardPanel = new JPanel(new BorderLayout(0, 16));
        dashboardPanel.setBackground(C_BG);
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(C_TEXT);

        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 16, 16));
        statsGrid.setOpaque(false);

        String[][] cards = {
            {"Total Students",   "0", "#4AA9FF"},
            {"Available Rooms",  "0", "#64DCB4"},
            {"Full Rooms",       "0", "#FF5A5A"},
            {"Pending Fees",     "0", "#FFB432"},
            {"Open Complaints",  "0", "#FF8C42"},
            {"Active Staff",     "0", "#A78BFA"},
        };
        for (int i = 0; i < cards.length; i++) {
            JPanel card = statCard(cards[i][0], cards[i][1], Color.decode(cards[i][2]));
            statValues[i] = (JLabel) ((JPanel) card.getComponent(0)).getComponent(1);
            statsGrid.add(card);
        }

        JPanel tableArea = new JPanel(new GridLayout(1, 2, 16, 0));
        tableArea.setOpaque(false);
        tableArea.add(recentFeesWidget());
        tableArea.add(recentComplaintsWidget());

        dashboardPanel.add(heading,    BorderLayout.NORTH);
        dashboardPanel.add(statsGrid,  BorderLayout.CENTER);
        dashboardPanel.add(tableArea,  BorderLayout.SOUTH);
        return dashboardPanel;
    }

    private JPanel statCard(String title, String val, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(C_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent.darker(), 1),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        JPanel inner = new JPanel(new GridLayout(2, 1, 0, 4));
        inner.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.setForeground(C_MUTED);
        JLabel v = new JLabel(val);
        v.setFont(new Font("Monospaced", Font.BOLD, 30));
        v.setForeground(accent);
        inner.add(t); inner.add(v);
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private JPanel recentFeesWidget() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(C_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel h = new JLabel("Recent Fee Activity");
        h.setFont(new Font("SansSerif", Font.BOLD, 13));
        h.setForeground(C_ACCENT);
        p.add(h, BorderLayout.NORTH);
        String[] cols = {"Student", "Month", "Amount", "Status"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable t = styledTable(m);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.putClientProperty("tableModel", m);
        return p;
    }

    private JPanel recentComplaintsWidget() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(C_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel h = new JLabel("Open Complaints");
        h.setFont(new Font("SansSerif", Font.BOLD, 13));
        h.setForeground(C_WARN);
        p.add(h, BorderLayout.NORTH);
        String[] cols = {"Student", "Type", "Priority", "Status"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable t = styledTable(m);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.putClientProperty("tableModel2", m);
        return p;
    }

    private void refreshDashboard() {
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            String[] vals = new String[6];
            java.util.List<Object[]> fees = new ArrayList<>(), complaints = new ArrayList<>();
            protected Void doInBackground() {
                try {
                    vals[0] = singleValue("SELECT COUNT(*) FROM Student WHERE status='Active'");
                    vals[1] = singleValue("SELECT COUNT(*) FROM Room WHERE status='Available'");
                    vals[2] = singleValue("SELECT COUNT(*) FROM Room WHERE status='Full'");
                    vals[3] = singleValue("SELECT COUNT(*) FROM Fee WHERE status='Pending'");
                    vals[4] = singleValue("SELECT COUNT(*) FROM Complaint WHERE status IN ('Open','In Progress')");
                    vals[5] = singleValue("SELECT COUNT(*) FROM Staff WHERE status='Active'");

                    ResultSet rs = conn.createStatement().executeQuery(
                        "SELECT s.name,f.fee_month,f.amount,f.status FROM Fee f JOIN Student s ON f.student_id=s.student_id ORDER BY f.created_at DESC LIMIT 8");
                    while (rs.next()) fees.add(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4)});

                    rs = conn.createStatement().executeQuery(
                        "SELECT s.name,c.complaint_type,c.priority,c.status FROM Complaint c JOIN Student s ON c.student_id=s.student_id WHERE c.status IN('Open','In Progress') ORDER BY c.complaint_date DESC LIMIT 8");
                    while (rs.next()) complaints.add(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4)});
                } catch (Exception e) { setStatus("Dashboard error: "+e.getMessage()); }
                return null;
            }
            protected void done() {
                for (int i = 0; i < 6; i++) statValues[i].setText(vals[i] != null ? vals[i] : "?");
                // populate mini tables
                Component[] south = ((BorderLayout) dashboardPanel.getLayout()).getLayoutComponent(BorderLayout.SOUTH) instanceof JPanel
                    ? ((JPanel)((BorderLayout) dashboardPanel.getLayout()).getLayoutComponent(BorderLayout.SOUTH)).getComponents() : new Component[0];
                // Simpler: just re-query and update via known panels
                Component southPanel = ((BorderLayout) dashboardPanel.getLayout()).getLayoutComponent(BorderLayout.SOUTH);
                if (southPanel instanceof JPanel sp) {
                    for (Component c : sp.getComponents()) {
                        if (c instanceof JPanel card) {
                            Object m1 = card.getClientProperty("tableModel");
                            Object m2 = card.getClientProperty("tableModel2");
                            if (m1 instanceof DefaultTableModel dm) {
                                dm.setRowCount(0);
                                for (Object[] row : fees) dm.addRow(row);
                            }
                            if (m2 instanceof DefaultTableModel dm) {
                                dm.setRowCount(0);
                                for (Object[] row : complaints) dm.addRow(row);
                            }
                        }
                    }
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENTS
    // ─────────────────────────────────────────────────────────────────────────
    private DefaultTableModel studentModel;

    private JPanel buildStudents() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = sectionTitle("Students");
        header.add(title, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton addBtn = actionButton("+ Add Student", C_ACCENT);
        JButton editBtn = actionButton("✎ Edit", C_ACCENT2);
        JButton delBtn  = actionButton("✕ Delete", C_DANGER);
        JButton refBtn  = actionButton("⟳ Refresh", C_MUTED);
        btns.add(refBtn); btns.add(addBtn); btns.add(editBtn); btns.add(delBtn);
        header.add(btns, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID","Name","Department","Contact","Email","Room","Admission","Status"};
        studentModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = styledTable(studentModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        refBtn.addActionListener(e  -> loadStudents());
        addBtn.addActionListener(e  -> studentDialog(null, table));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { msg("Select a student first."); return; }
            studentDialog(table.getValueAt(row, 0).toString(), table);
        });
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { msg("Select a student first."); return; }
            String id = table.getValueAt(row, 0).toString();
            if (JOptionPane.showConfirmDialog(mainFrame, "Delete student ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                runSQL("DELETE FROM Student WHERE student_id="+id, "Student deleted.");
                loadStudents();
            }
        });

        loadStudents();
        return p;
    }

    private void loadStudents() {
        bgLoad("SELECT student_id,name,department,contact,email,IFNULL(room_no,'—') AS room,admission_date,status FROM Student ORDER BY student_id", studentModel);
    }

    private void studentDialog(String id, JTable table) {
        boolean editing = id != null;
        JDialog dlg = new JDialog(mainFrame, editing ? "Edit Student" : "Add Student", true);
        dlg.setSize(480, 420);
        dlg.setLocationRelativeTo(mainFrame);

        JPanel form = formPanel();
        JTextField nameF   = styledField("");
        JTextField deptF   = styledField("");
        JTextField contactF= styledField("");
        JTextField emailF  = styledField("");
        JComboBox<String> roomCB = styledCombo(getRoomOptions());
        JComboBox<String> statusCB = styledCombo(new String[]{"Active","Inactive","Graduated"});

        if (editing) {
            try {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM Student WHERE student_id="+id);
                if (rs.next()) {
                    nameF.setText(rs.getString("name"));
                    deptF.setText(rs.getString("department"));
                    contactF.setText(rs.getString("contact"));
                    emailF.setText(rs.getString("email"));
                    String room = rs.getString("room_no");
                    if (room != null) roomCB.setSelectedItem(room);
                    statusCB.setSelectedItem(rs.getString("status"));
                }
            } catch (Exception e) { msg(e.getMessage()); }
        }

        form.add(label("Name:")); form.add(nameF);
        form.add(label("Department:")); form.add(deptF);
        form.add(label("Contact:")); form.add(contactF);
        form.add(label("Email:")); form.add(emailF);
        form.add(label("Room:")); form.add(roomCB);
        form.add(label("Status:")); form.add(statusCB);

        JButton save = actionButton("Save", C_ACCENT);
        save.addActionListener(e -> {
            String name    = nameF.getText().trim();
            String dept    = deptF.getText().trim();
            String contact = contactF.getText().trim();
            String email   = emailF.getText().trim();
            String room    = roomCB.getSelectedItem().toString();
            String status  = statusCB.getSelectedItem().toString();
            String roomVal = room.equals("— None —") ? "NULL" : room;

            if (name.isEmpty() || dept.isEmpty() || contact.isEmpty() || email.isEmpty()) {
                msg("Please fill all required fields."); return;
            }
            try {
                if (editing) {
                    String sql = "UPDATE Student SET name=?, department=?, contact=?, email=?, room_no=" +
                        (room.equals("— None —") ? "NULL" : "?") + ", status=? WHERE student_id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, name); ps.setString(2, dept); ps.setString(3, contact); ps.setString(4, email);
                    int idx = 5;
                    if (!room.equals("— None —")) { ps.setString(idx++, room); }
                    ps.setString(idx++, status);
                    ps.setString(idx, id);
                    ps.executeUpdate();
                    setStatus("Student updated.");
                } else {
                    String sql = "INSERT INTO Student(name,department,contact,email,room_no,status) VALUES(?,?,?,?," +
                        (room.equals("— None —") ? "NULL" : "?") + ",?)";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, name); ps.setString(2, dept); ps.setString(3, contact); ps.setString(4, email);
                    int idx = 5;
                    if (!room.equals("— None —")) { ps.setString(idx++, room); }
                    ps.setString(idx, status);
                    ps.executeUpdate();
                    setStatus("Student added.");
                }
                dlg.dispose(); loadStudents();
            } catch (Exception ex) { msg(ex.getMessage()); }
        });

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setBackground(C_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(save, BorderLayout.SOUTH);
        dlg.setContentPane(wrap);
        dlg.setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  ROOMS
    // ─────────────────────────────────────────────────────────────────────────
    private DefaultTableModel roomModel;

    private JPanel buildRooms() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(sectionTitle("Rooms"), BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton addBtn = actionButton("+ Add Room", C_ACCENT);
        JButton refBtn = actionButton("⟳ Refresh", C_MUTED);
        btns.add(refBtn); btns.add(addBtn);
        header.add(btns, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        String[] cols = {"Room No","Floor","Capacity","Occupancy","Status","Type"};
        roomModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = styledTable(roomModel);
        // Color rows by status
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = t.getValueAt(row, 4) != null ? t.getValueAt(row, 4).toString() : "";
                c.setBackground(sel ? C_ACCENT.darker() : "Full".equals(status) ? new Color(60,20,20) : "Partial".equals(status) ? new Color(60,50,10) : C_CARD);
                c.setForeground(C_TEXT);
                ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        refBtn.addActionListener(e -> loadRooms());
        addBtn.addActionListener(e -> roomDialog());

        loadRooms();
        return p;
    }

    private void loadRooms() {
        bgLoad("SELECT room_no,floor_no,capacity,current_occupancy,status,room_type FROM Room ORDER BY room_no", roomModel);
    }

    private void roomDialog() {
        JDialog dlg = new JDialog(mainFrame, "Add Room", true);
        dlg.setSize(380, 280);
        dlg.setLocationRelativeTo(mainFrame);

        JPanel form = formPanel();
        JTextField roomNoF  = styledField("");
        JTextField floorF   = styledField("");
        JTextField typeF    = styledField("Standard");

        form.add(label("Room No:")); form.add(roomNoF);
        form.add(label("Floor No:")); form.add(floorF);
        form.add(label("Room Type:")); form.add(typeF);

        JButton save = actionButton("Add Room", C_ACCENT);
        save.addActionListener(e -> {
            try {
                int rno = Integer.parseInt(roomNoF.getText().trim());
                int fno = Integer.parseInt(floorF.getText().trim());
                String type = typeF.getText().trim();
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Room(room_no,capacity,current_occupancy,status,floor_no,room_type) VALUES(?,3,0,'Available',?,?)");
                ps.setInt(1, rno); ps.setInt(2, fno); ps.setString(3, type);
                ps.executeUpdate();
                setStatus("Room added."); dlg.dispose(); loadRooms();
            } catch (Exception ex) { msg(ex.getMessage()); }
        });

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setBackground(C_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(save, BorderLayout.SOUTH);
        dlg.setContentPane(wrap);
        dlg.setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  FEES
    // ─────────────────────────────────────────────────────────────────────────
    private DefaultTableModel feeModel;

    private JPanel buildFees() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(sectionTitle("Fees"), BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton addBtn  = actionButton("+ Add Fee",     C_ACCENT);
        JButton payBtn  = actionButton("✔ Mark Paid",   C_SUCCESS);
        JButton genBtn  = actionButton("⚙ Generate Monthly", C_ACCENT2);
        JButton refBtn  = actionButton("⟳ Refresh",     C_MUTED);
        btns.add(refBtn); btns.add(genBtn); btns.add(addBtn); btns.add(payBtn);
        header.add(btns, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        String[] cols = {"ID","Student","Amount","Month","Year","Due Date","Pay Date","Status","Method","Receipt"};
        feeModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = styledTable(feeModel);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = t.getValueAt(row, 7) != null ? t.getValueAt(row, 7).toString() : "";
                c.setBackground(sel ? C_ACCENT.darker() : "Paid".equals(status) ? new Color(15,45,25) : "Overdue".equals(status) ? new Color(60,20,20) : C_CARD);
                c.setForeground("Paid".equals(status) ? C_SUCCESS : "Overdue".equals(status) ? C_DANGER : C_TEXT);
                ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        refBtn.addActionListener(e -> loadFees());
        addBtn.addActionListener(e -> feeDialog());
        genBtn.addActionListener(e -> generateMonthlyFees());
        payBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { msg("Select a fee record first."); return; }
            String fid = feeModel.getValueAt(row, 0).toString();
            String[] methods = {"Cash","Card","Online","Bank Transfer"};
            String method = (String) JOptionPane.showInputDialog(mainFrame, "Payment Method:", "Mark Paid",
                JOptionPane.PLAIN_MESSAGE, null, methods, methods[0]);
            if (method == null) return;
            String receipt = "RCP-" + System.currentTimeMillis();
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Fee SET status='Paid', payment_date=CURDATE(), payment_method=?, receipt_no=? WHERE fee_id=?");
                ps.setString(1, method); ps.setString(2, receipt); ps.setInt(3, Integer.parseInt(fid));
                ps.executeUpdate();
                setStatus("Fee marked paid. Receipt: " + receipt);
                loadFees();
            } catch (Exception ex) { msg(ex.getMessage()); }
        });

        loadFees();
        return p;
    }

    private void loadFees() {
        bgLoad("SELECT f.fee_id,s.name,f.amount,f.fee_month,f.fee_year,f.due_date,IFNULL(f.payment_date,'—'),f.status,IFNULL(f.payment_method,'—'),IFNULL(f.receipt_no,'—') FROM Fee f JOIN Student s ON f.student_id=s.student_id ORDER BY f.fee_id DESC", feeModel);
    }

    private void feeDialog() {
        JDialog dlg = new JDialog(mainFrame, "Add Fee Record", true);
        dlg.setSize(420, 360);
        dlg.setLocationRelativeTo(mainFrame);

        JPanel form = formPanel();
        JComboBox<String> studentCB = styledCombo(getStudentOptions());
        JTextField amountF  = styledField("15000");
        JTextField monthF   = styledField("May");
        JTextField yearF    = styledField("2026");
        JTextField dueDateF = styledField("2026-05-15");

        form.add(label("Student:")); form.add(studentCB);
        form.add(label("Amount:")); form.add(amountF);
        form.add(label("Month:")); form.add(monthF);
        form.add(label("Year:")); form.add(yearF);
        form.add(label("Due Date (YYYY-MM-DD):")); form.add(dueDateF);

        JButton save = actionButton("Save", C_ACCENT);
        save.addActionListener(e -> {
            try {
                String[] parts = studentCB.getSelectedItem().toString().split(" - ");
                int sid = Integer.parseInt(parts[0]);
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Fee(student_id,amount,fee_month,fee_year,due_date,status) VALUES(?,?,?,?,?,'Pending')");
                ps.setInt(1, sid);
                ps.setBigDecimal(2, new java.math.BigDecimal(amountF.getText().trim()));
                ps.setString(3, monthF.getText().trim());
                ps.setInt(4, Integer.parseInt(yearF.getText().trim()));
                ps.setString(5, dueDateF.getText().trim());
                ps.executeUpdate();
                setStatus("Fee added."); dlg.dispose(); loadFees();
            } catch (Exception ex) { msg(ex.getMessage()); }
        });

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setBackground(C_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(save, BorderLayout.SOUTH);
        dlg.setContentPane(wrap);
        dlg.setVisible(true);
    }

    private void generateMonthlyFees() {
        JDialog dlg = new JDialog(mainFrame, "Generate Monthly Fees", true);
        dlg.setSize(380, 280);
        dlg.setLocationRelativeTo(mainFrame);

        JPanel form = formPanel();
        JTextField monthF   = styledField("May");
        JTextField yearF    = styledField("2026");
        JTextField amountF  = styledField("15000");
        JTextField dueDateF = styledField("2026-05-15");

        form.add(label("Month:")); form.add(monthF);
        form.add(label("Year:")); form.add(yearF);
        form.add(label("Amount:")); form.add(amountF);
        form.add(label("Due Date:")); form.add(dueDateF);

        JButton gen = actionButton("Generate", C_ACCENT2);
        gen.addActionListener(e -> {
            try {
                CallableStatement cs = conn.prepareCall("{CALL generate_monthly_fees(?,?,?,?)}");
                cs.setString(1, monthF.getText().trim());
                cs.setInt(2, Integer.parseInt(yearF.getText().trim()));
                cs.setBigDecimal(3, new java.math.BigDecimal(amountF.getText().trim()));
                cs.setString(4, dueDateF.getText().trim());
                ResultSet rs = cs.executeQuery();
                String res = rs.next() ? rs.getString(1) : "Done";
                setStatus(res); dlg.dispose(); loadFees();
                JOptionPane.showMessageDialog(mainFrame, res, "Result", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) { msg(ex.getMessage()); }
        });

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setBackground(C_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(gen, BorderLayout.SOUTH);
        dlg.setContentPane(wrap);
        dlg.setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  COMPLAINTS
    // ─────────────────────────────────────────────────────────────────────────
    private DefaultTableModel complaintModel;

    private JPanel buildComplaints() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(sectionTitle("Complaints"), BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton addBtn  = actionButton("+ Add Complaint", C_ACCENT);
        JButton updBtn  = actionButton("✎ Update Status", C_ACCENT2);
        JButton refBtn  = actionButton("⟳ Refresh", C_MUTED);
        btns.add(refBtn); btns.add(addBtn); btns.add(updBtn);
        header.add(btns, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        String[] cols = {"ID","Student","Staff","Type","Priority","Status","Date","Days Open"};
        complaintModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = styledTable(complaintModel);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String pri = t.getValueAt(row, 4) != null ? t.getValueAt(row, 4).toString() : "";
                c.setBackground(sel ? C_ACCENT.darker() : C_CARD);
                c.setForeground("Critical".equals(pri) ? C_DANGER : "High".equals(pri) ? C_WARN : C_TEXT);
                ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        refBtn.addActionListener(e -> loadComplaints());
        addBtn.addActionListener(e -> complaintDialog());
        updBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { msg("Select a complaint first."); return; }
            updateComplaintStatus(complaintModel.getValueAt(row, 0).toString());
        });

        loadComplaints();
        return p;
    }

    private void loadComplaints() {
        bgLoad("SELECT c.complaint_id,s.name,IFNULL(st.name,'Unassigned'),c.complaint_type,c.priority,c.status,DATE(c.complaint_date),DATEDIFF(NOW(),c.complaint_date) FROM Complaint c JOIN Student s ON c.student_id=s.student_id LEFT JOIN Staff st ON c.assigned_staff_id=st.staff_id ORDER BY c.complaint_id DESC", complaintModel);
    }

    private void complaintDialog() {
        JDialog dlg = new JDialog(mainFrame, "Add Complaint", true);
        dlg.setSize(480, 420);
        dlg.setLocationRelativeTo(mainFrame);

        JPanel form = formPanel();
        JComboBox<String> studentCB = styledCombo(getStudentOptions());
        JComboBox<String> staffCB   = styledCombo(getStaffOptions());
        JComboBox<String> typeCB    = styledCombo(new String[]{"Maintenance","Electrical","Plumbing","Cleanliness","Security","Other"});
        JComboBox<String> priCB     = styledCombo(new String[]{"Low","Medium","High","Critical"});
        JTextArea descTA = new JTextArea(3, 20);
        descTA.setBackground(C_CARD);
        descTA.setForeground(C_TEXT);
        descTA.setCaretColor(C_TEXT);
        descTA.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descTA.setBorder(BorderFactory.createLineBorder(C_ACCENT.darker()));

        form.add(label("Student:")); form.add(studentCB);
        form.add(label("Assign Staff:")); form.add(staffCB);
        form.add(label("Type:")); form.add(typeCB);
        form.add(label("Priority:")); form.add(priCB);
        form.add(label("Description:")); form.add(new JScrollPane(descTA));

        JButton save = actionButton("Submit Complaint", C_ACCENT);
        save.addActionListener(e -> {
            try {
                String[] sp = studentCB.getSelectedItem().toString().split(" - ");
                String[] stp = staffCB.getSelectedItem().toString().split(" - ");
                int sid = Integer.parseInt(sp[0]);
                Integer staffId = stp[0].equals("0") ? null : Integer.parseInt(stp[0]);
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Complaint(student_id,assigned_staff_id,complaint_type,description,priority,status) VALUES(?,?,?,?,?,'Open')");
                ps.setInt(1, sid);
                if (staffId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, staffId);
                ps.setString(3, typeCB.getSelectedItem().toString());
                ps.setString(4, descTA.getText().trim());
                ps.setString(5, priCB.getSelectedItem().toString());
                ps.executeUpdate();
                setStatus("Complaint submitted."); dlg.dispose(); loadComplaints();
            } catch (Exception ex) { msg(ex.getMessage()); }
        });

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setBackground(C_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(save, BorderLayout.SOUTH);
        dlg.setContentPane(wrap);
        dlg.setVisible(true);
    }

    private void updateComplaintStatus(String id) {
        String[] statuses = {"Open","In Progress","Resolved","Closed"};
        String newStatus = (String) JOptionPane.showInputDialog(mainFrame, "New Status:", "Update Complaint",
            JOptionPane.PLAIN_MESSAGE, null, statuses, statuses[0]);
        if (newStatus == null) return;
        try {
            String sql = "Resolved".equals(newStatus) || "Closed".equals(newStatus)
                ? "UPDATE Complaint SET status=?, resolution_date=NOW() WHERE complaint_id=?"
                : "UPDATE Complaint SET status=? WHERE complaint_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, newStatus); ps.setInt(2, Integer.parseInt(id));
            ps.executeUpdate();
            setStatus("Complaint updated."); loadComplaints();
        } catch (Exception e) { msg(e.getMessage()); }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STAFF
    // ─────────────────────────────────────────────────────────────────────────
    private DefaultTableModel staffModel;

    private JPanel buildStaff() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(sectionTitle("Staff"), BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton addBtn = actionButton("+ Add Staff", C_ACCENT);
        JButton delBtn = actionButton("✕ Remove", C_DANGER);
        JButton refBtn = actionButton("⟳ Refresh", C_MUTED);
        btns.add(refBtn); btns.add(addBtn); btns.add(delBtn);
        header.add(btns, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        String[] cols = {"ID","Name","Role","Contact","Email","Shift","Salary","Hire Date","Status"};
        staffModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = styledTable(staffModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        refBtn.addActionListener(e -> loadStaff());
        addBtn.addActionListener(e -> staffDialog());
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { msg("Select a staff member first."); return; }
            String id = staffModel.getValueAt(row, 0).toString();
            if (JOptionPane.showConfirmDialog(mainFrame, "Remove staff ID "+id+"?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                runSQL("DELETE FROM Staff WHERE staff_id="+id, "Staff removed.");
                loadStaff();
            }
        });

        loadStaff();
        return p;
    }

    private void loadStaff() {
        bgLoad("SELECT staff_id,name,role,contact,IFNULL(email,'—'),IFNULL(shift_timing,'—'),IFNULL(salary,'—'),IFNULL(hire_date,'—'),status FROM Staff ORDER BY staff_id", staffModel);
    }

    private void staffDialog() {
        JDialog dlg = new JDialog(mainFrame, "Add Staff", true);
        dlg.setSize(440, 400);
        dlg.setLocationRelativeTo(mainFrame);

        JPanel form = formPanel();
        JTextField nameF    = styledField("");
        JComboBox<String> roleCB = styledCombo(new String[]{"Warden","Maintenance","Security","Admin"});
        JTextField contactF = styledField("");
        JTextField emailF   = styledField("");
        JTextField shiftF   = styledField("Full Time");
        JTextField salaryF  = styledField("");

        form.add(label("Name:")); form.add(nameF);
        form.add(label("Role:")); form.add(roleCB);
        form.add(label("Contact:")); form.add(contactF);
        form.add(label("Email:")); form.add(emailF);
        form.add(label("Shift:")); form.add(shiftF);
        form.add(label("Salary:")); form.add(salaryF);

        JButton save = actionButton("Add Staff", C_ACCENT);
        save.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Staff(name,role,contact,email,shift_timing,salary) VALUES(?,?,?,?,?,?)");
                ps.setString(1, nameF.getText().trim());
                ps.setString(2, roleCB.getSelectedItem().toString());
                ps.setString(3, contactF.getText().trim());
                ps.setString(4, emailF.getText().trim());
                ps.setString(5, shiftF.getText().trim());
                ps.setBigDecimal(6, new java.math.BigDecimal(salaryF.getText().trim()));
                ps.executeUpdate();
                setStatus("Staff added."); dlg.dispose(); loadStaff();
            } catch (Exception ex) { msg(ex.getMessage()); }
        });

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setBackground(C_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(save, BorderLayout.SOUTH);
        dlg.setContentPane(wrap);
        dlg.setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DB HELPERS
    // ─────────────────────────────────────────────────────────────────────────
    private void bgLoad(String sql, DefaultTableModel model) {
        setStatus("Loading…");
        new SwingWorker<java.util.List<Object[]>, Void>() {
            protected java.util.List<Object[]> doInBackground() throws Exception {
                java.util.List<Object[]> rows = new ArrayList<>();
                ResultSet rs = conn.createStatement().executeQuery(sql);
                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                while (rs.next()) {
                    Object[] row = new Object[cols];
                    for (int i = 0; i < cols; i++) row[i] = rs.getObject(i + 1);
                    rows.add(row);
                }
                return rows;
            }
            protected void done() {
                try {
                    model.setRowCount(0);
                    for (Object[] row : get()) model.addRow(row);
                    setStatus("Loaded " + model.getRowCount() + " records.");
                } catch (Exception e) { setStatus("Error: " + e.getMessage()); }
            }
        }.execute();
    }

    private void runSQL(String sql, String successMsg) {
        try { conn.createStatement().executeUpdate(sql); setStatus(successMsg); }
        catch (Exception e) { msg(e.getMessage()); }
    }

    private String singleValue(String sql) {
        try { ResultSet rs = conn.createStatement().executeQuery(sql); if (rs.next()) return rs.getString(1); }
        catch (Exception e) { return "?"; }
        return "0";
    }

    private String[] getRoomOptions() {
        java.util.List<String> list = new ArrayList<>();
        list.add("— None —");
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT room_no FROM Room WHERE status!='Full' ORDER BY room_no");
            while (rs.next()) list.add(rs.getString(1));
        } catch (Exception ignored) {}
        return list.toArray(new String[0]);
    }

    private String[] getStudentOptions() {
        java.util.List<String> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT student_id, name FROM Student WHERE status='Active' ORDER BY name");
            while (rs.next()) list.add(rs.getString(1) + " - " + rs.getString(2));
        } catch (Exception ignored) {}
        return list.isEmpty() ? new String[]{"No students"} : list.toArray(new String[0]);
    }

    private String[] getStaffOptions() {
        java.util.List<String> list = new ArrayList<>();
        list.add("0 - Unassigned");
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT staff_id, name FROM Staff WHERE status='Active' ORDER BY name");
            while (rs.next()) list.add(rs.getString(1) + " - " + rs.getString(2));
        } catch (Exception ignored) {}
        return list.toArray(new String[0]);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UI FACTORY HELPERS
    // ─────────────────────────────────────────────────────────────────────────
    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(C_CARD);
        table.setForeground(C_TEXT);
        table.setGridColor(new Color(40, 55, 85));
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setBackground(C_PANEL);
        table.getTableHeader().setForeground(C_ACCENT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setSelectionBackground(C_ACCENT.darker());
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            { setOpaque(true); }
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(sel ? C_ACCENT.darker() : row % 2 == 0 ? C_CARD : new Color(35, 48, 76));
                setForeground(C_TEXT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        return table;
    }

    private JTextField styledField(String text) {
        JTextField f = new JTextField(text);
        styleField(f);
        return f;
    }

    private void styleField(JTextField f) {
        f.setBackground(C_CARD);
        f.setForeground(C_TEXT);
        f.setCaretColor(C_TEXT);
        f.setFont(new Font("SansSerif", Font.PLAIN, 12));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_ACCENT.darker()),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    private <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setBackground(C_CARD);
        cb.setForeground(C_TEXT);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cb.setBorder(BorderFactory.createLineBorder(C_ACCENT.darker()));
        return cb;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(C_MUTED);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 20));
        l.setForeground(C_TEXT);
        return l;
    }

    private JButton actionButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color.darker());
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(color); }
            public void mouseExited(MouseEvent e)  { b.setBackground(color.darker()); }
        });
        return b;
    }

    private void styleButton(JButton b, Color color) {
        b.setBackground(color.darker());
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JPanel formPanel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setOpaque(false);
        return form;
    }

    private void msg(String text) {
        JOptionPane.showMessageDialog(mainFrame, text, "Notice", JOptionPane.INFORMATION_MESSAGE);
    }
}