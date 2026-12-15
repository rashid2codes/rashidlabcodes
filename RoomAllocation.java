import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class RoomAllocation extends JFrame {

    JComboBox<String> studentBox, roomBox;
    JTextField allocationDate, leavingDate;
    JTable table;
    DefaultTableModel model;

    Color dark = new Color(20, 35, 65);
    Color blue = new Color(35, 110, 190);
    Color bg = new Color(241, 245, 250);

    public RoomAllocation() {

        setTitle("Hostel Management - Room Allocation");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JLabel heading = new JLabel(
            "ROOM ALLOCATION MANAGEMENT", JLabel.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(dark);
        heading.setPreferredSize(new Dimension(1000, 70));

        add(heading, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(bg);
        main.setBorder(new EmptyBorder(20, 25, 20, 25));

        // ALLOCATION FORM
        JPanel form = new JPanel(new GridLayout(5, 2, 15, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 220, 235)),
            new EmptyBorder(20, 25, 20, 25)
        ));

        studentBox = new JComboBox<>();
        roomBox = new JComboBox<>();

        allocationDate = new JTextField(
            LocalDate.now().toString());

        leavingDate = new JTextField();

        styleField(studentBox);
        styleField(roomBox);
        styleField(allocationDate);
        styleField(leavingDate);

        addField(form, "Select Student:", studentBox);
        addField(form, "Select Room:", roomBox);
        addField(form, "Allocation Date (YYYY-MM-DD):",
            allocationDate);
        addField(form, "Leaving Date (YYYY-MM-DD):",
            leavingDate);

        JButton allocateBtn = new JButton("ALLOCATE ROOM");
        JButton vacateBtn = new JButton("VACATE ROOM");

        styleButton(allocateBtn, blue);
        styleButton(vacateBtn, new Color(190, 65, 65));

        form.add(allocateBtn);
        form.add(vacateBtn);

        main.add(form, BorderLayout.NORTH);

        // ALLOCATION TABLE
        String[] columns = {
            "Allocation ID",
            "Student ID",
            "Student Name",
            "Room ID",
            "Room Number",
            "Allocation Date",
            "Leaving Date"
        };

        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new TitledBorder("Room Allocation Records"));

        main.add(scroll, BorderLayout.CENTER);

        // BOTTOM BUTTONS
        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 10));

        bottom.setBackground(bg);

        JButton refreshBtn = new JButton("REFRESH");
        JButton closeBtn = new JButton("CLOSE");

        styleButton(refreshBtn, new Color(20, 145, 120));
        styleButton(closeBtn, dark);

        bottom.add(refreshBtn);
        bottom.add(closeBtn);

        main.add(bottom, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        // BUTTON ACTIONS
        allocateBtn.addActionListener(e -> allocateRoom());
        vacateBtn.addActionListener(e -> vacateRoom());
        refreshBtn.addActionListener(e -> refreshAll());
        closeBtn.addActionListener(e -> dispose());

        refreshAll();

        setVisible(true);
    }

    // ADD FORM FIELD
    void addField(JPanel panel, String label, JComponent field) {

        JLabel text = new JLabel(label);
        text.setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(text);
        panel.add(field);
    }

    // STYLE INPUTS
    void styleField(JComponent field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));
    }

    // STYLE BUTTONS
    void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 18, 12, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // LOAD STUDENTS AND ROOMS
    void loadOptions() {

        studentBox.removeAllItems();
        roomBox.removeAllItems();

        try (Connection con = DBConnection.getConnection()) {

            String sql =
                "SELECT student_id, name FROM students ORDER BY student_id";

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    studentBox.addItem(
                        rs.getInt("student_id") + " - " +
                        rs.getString("name"));
                }
            }

            sql = "SELECT room_id, room_number, capacity, occupied " +
                  "FROM rooms ORDER BY room_id";

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int available =
                        rs.getInt("capacity") - rs.getInt("occupied");

                    if (available > 0) {
                        roomBox.addItem(
                            rs.getInt("room_id") +
                            " - Room " + rs.getString("room_number") +
                            " (Available: " + available + ")");
                    }
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Loading Error: " + e.getMessage());
        }
    }

    // ALLOCATE ROOM
    void allocateRoom() {

        if (studentBox.getSelectedItem() == null ||
            roomBox.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                this, "Please select a student and an available room.");

            return;
        }

        try {

            int studentId = Integer.parseInt(
                studentBox.getSelectedItem().toString().split(" - ")[0]);

            int roomId = Integer.parseInt(
                roomBox.getSelectedItem().toString().split(" - ")[0]);

            LocalDate startDate =
                LocalDate.parse(allocationDate.getText().trim());

            String leavingText = leavingDate.getText().trim();

            LocalDate endDate = null;

            if (!leavingText.isEmpty()) {
                endDate = LocalDate.parse(leavingText);

                if (!endDate.isAfter(startDate)) {
                    JOptionPane.showMessageDialog(
                        this, "Leaving date must be after allocation date.");
                    return;
                }
            }

            try (Connection con = DBConnection.getConnection()) {

                con.setAutoCommit(false);

                try {

                    // CHECK EXISTING ACTIVE ALLOCATION
                    String check =
                        "SELECT COUNT(*) FROM allocations " +
                        "WHERE student_id = ? AND leaving_date IS NULL";

                    try (PreparedStatement ps =
                        con.prepareStatement(check)) {

                        ps.setInt(1, studentId);

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();

                            if (rs.getInt(1) > 0) {
                                throw new SQLException(
                                    "This student already has an active allocation.");
                            }
                        }
                    }

                    // CHECK ROOM CAPACITY AND LOCK ROOM
                    String roomCheck =
                        "SELECT capacity, occupied FROM rooms " +
                        "WHERE room_id = ? FOR UPDATE";

                    try (PreparedStatement ps =
                        con.prepareStatement(roomCheck)) {

                        ps.setInt(1, roomId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException("Room not found.");
                            }

                            if (rs.getInt("occupied") >=
                                rs.getInt("capacity")) {

                                throw new SQLException(
                                    "This room is already full.");
                            }
                        }
                    }

                    // INSERT ALLOCATION
                    String insert =
                        "INSERT INTO allocations " +
                        "(student_id, room_id, allocation_date, leaving_date) " +
                        "VALUES (?, ?, ?, ?)";

                    try (PreparedStatement ps =
                        con.prepareStatement(insert)) {

                        ps.setInt(1, studentId);
                        ps.setInt(2, roomId);
                        ps.setDate(3, Date.valueOf(startDate));

                        if (endDate == null) {
                            ps.setNull(4, Types.DATE);
                        } else {
                            ps.setDate(4, Date.valueOf(endDate));
                        }

                        ps.executeUpdate();
                    }

                    // UPDATE ROOM OCCUPANCY
                    String update =
                        "UPDATE rooms SET occupied = occupied + 1 " +
                        "WHERE room_id = ?";

                    try (PreparedStatement ps =
                        con.prepareStatement(update)) {

                        ps.setInt(1, roomId);
                        ps.executeUpdate();
                    }

                    con.commit();

                    JOptionPane.showMessageDialog(
                        this, "Room allocated successfully!");

                    leavingDate.setText("");
                    refreshAll();

                } catch (Exception ex) {

                    con.rollback();
                    throw ex;
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Allocation Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // VACATE SELECTED ROOM
    void vacateRoom() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select an allocation record.");
            return;
        }

        int allocationId =
            Integer.parseInt(model.getValueAt(row, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to vacate this room?",
            "Confirm Vacate",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int roomId;

                String find =
                    "SELECT room_id FROM allocations " +
                    "WHERE allocation_id = ? AND leaving_date IS NULL";

                try (PreparedStatement ps =
                    con.prepareStatement(find)) {

                    ps.setInt(1, allocationId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "This allocation is already closed.");
                        }

                        roomId = rs.getInt("room_id");
                    }
                }

                String update =
                    "UPDATE allocations SET leaving_date = ? " +
                    "WHERE allocation_id = ?";

                try (PreparedStatement ps =
                    con.prepareStatement(update)) {

                    ps.setDate(1, Date.valueOf(LocalDate.now()));
                    ps.setInt(2, allocationId);
                    ps.executeUpdate();
                }

                String roomUpdate =
                    "UPDATE rooms SET occupied = GREATEST(occupied - 1, 0) " +
                    "WHERE room_id = ?";

                try (PreparedStatement ps =
                    con.prepareStatement(roomUpdate)) {

                    ps.setInt(1, roomId);
                    ps.executeUpdate();
                }

                con.commit();

                JOptionPane.showMessageDialog(
                    this, "Room vacated successfully!");

                refreshAll();

            } catch (Exception ex) {

                con.rollback();
                throw ex;
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Vacate Error: " + e.getMessage());
        }
    }

    // LOAD ALLOCATION RECORDS
    void loadAllocations() {

        model.setRowCount(0);

        String sql =
            "SELECT a.allocation_id, a.student_id, s.name, " +
            "a.room_id, r.room_number, a.allocation_date, a.leaving_date " +
            "FROM allocations a " +
            "JOIN students s ON a.student_id = s.student_id " +
            "JOIN rooms r ON a.room_id = r.room_id " +
            "ORDER BY a.allocation_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[] {
                    rs.getInt("allocation_id"),
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getInt("room_id"),
                    rs.getString("room_number"),
                    rs.getDate("allocation_date"),
                    rs.getDate("leaving_date") == null
                        ? "Not Vacated"
                        : rs.getDate("leaving_date")
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Records Error: " + e.getMessage());
        }
    }

    // REFRESH EVERYTHING
    void refreshAll() {

        loadOptions();
        loadAllocations();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new RoomAllocation());
    }
}