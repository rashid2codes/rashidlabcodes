import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class RoomManagement extends JFrame {

    JTextField roomNumber, capacity, occupied;
    JComboBox<String> roomType;
    JTable table;
    DefaultTableModel model;

    Color dark = new Color(20, 35, 65);
    Color blue = new Color(35, 110, 190);
    Color bg = new Color(241, 245, 250);

    public RoomManagement() {

        setTitle("Hostel Management - Room Management");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JLabel heading = new JLabel(
            "ROOM MANAGEMENT", JLabel.CENTER);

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

        // ROOM FORM
        JPanel form = new JPanel(new GridLayout(5, 2, 15, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 220, 235)),
            new EmptyBorder(20, 25, 20, 25)
        ));

        roomNumber = new JTextField();
        roomType = new JComboBox<>(
            new String[]{"Single", "Double", "Triple"});
        capacity = new JTextField();
        occupied = new JTextField("0");

        styleField(roomNumber);
        styleField(roomType);
        styleField(capacity);
        styleField(occupied);

        addField(form, "Room Number:", roomNumber);
        addField(form, "Room Type:", roomType);
        addField(form, "Capacity:", capacity);
        addField(form, "Occupied Beds:", occupied);

        JButton addBtn = new JButton("ADD ROOM");
        JButton updateBtn = new JButton("UPDATE ROOM");

        styleButton(addBtn, blue);
        styleButton(updateBtn, new Color(20, 145, 120));

        form.add(addBtn);
        form.add(updateBtn);

        main.add(form, BorderLayout.NORTH);

        // ROOM TABLE
        String[] columns = {
            "Room ID",
            "Room Number",
            "Room Type",
            "Capacity",
            "Occupied",
            "Available"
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
        scroll.setBorder(new TitledBorder("Room Records"));

        main.add(scroll, BorderLayout.CENTER);

        // BOTTOM BUTTONS
        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 10));

        bottom.setBackground(bg);

        JButton deleteBtn = new JButton("DELETE ROOM");
        JButton clearBtn = new JButton("CLEAR");
        JButton refreshBtn = new JButton("REFRESH");
        JButton closeBtn = new JButton("CLOSE");

        styleButton(deleteBtn, new Color(190, 65, 65));
        styleButton(clearBtn, new Color(100, 110, 125));
        styleButton(refreshBtn, new Color(20, 145, 120));
        styleButton(closeBtn, dark);

        bottom.add(deleteBtn);
        bottom.add(clearBtn);
        bottom.add(refreshBtn);
        bottom.add(closeBtn);

        main.add(bottom, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addBtn.addActionListener(e -> addRoom());
        updateBtn.addActionListener(e -> updateRoom());
        deleteBtn.addActionListener(e -> deleteRoom());
        clearBtn.addActionListener(e -> clearFields());
        refreshBtn.addActionListener(e -> loadRooms());
        closeBtn.addActionListener(e -> dispose());

        // TABLE SELECTION
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting() &&
                table.getSelectedRow() != -1) {

                int row = table.getSelectedRow();

                roomNumber.setText(
                    model.getValueAt(row, 1).toString());

                roomType.setSelectedItem(
                    model.getValueAt(row, 2).toString());

                capacity.setText(
                    model.getValueAt(row, 3).toString());

                occupied.setText(
                    model.getValueAt(row, 4).toString());
            }
        });

        loadRooms();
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

    // LOAD ROOMS
    void loadRooms() {

        model.setRowCount(0);

        String sql = "SELECT * FROM rooms ORDER BY room_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int cap = rs.getInt("capacity");
                int occ = rs.getInt("occupied");

                model.addRow(new Object[] {
                    rs.getInt("room_id"),
                    rs.getString("room_number"),
                    rs.getString("room_type"),
                    cap,
                    occ,
                    cap - occ
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Loading Error: " + e.getMessage());
        }
    }

    // VALIDATE ROOM DETAILS
    boolean validateRoom() {

        try {

            int cap = Integer.parseInt(capacity.getText().trim());
            int occ = Integer.parseInt(occupied.getText().trim());

            if (roomNumber.getText().trim().isEmpty() ||
                cap <= 0 || occ < 0 || occ > cap) {

                JOptionPane.showMessageDialog(
                    this, "Enter valid room details!");

                return false;
            }

            return true;

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this, "Capacity and Occupied Beds must be numbers!");

            return false;
        }
    }

    // ADD ROOM
    void addRoom() {

        if (!validateRoom()) return;

        String sql =
            "INSERT INTO rooms(room_number,room_type,capacity,occupied) " +
            "VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, roomNumber.getText().trim());
            ps.setString(2, roomType.getSelectedItem().toString());
            ps.setInt(3, Integer.parseInt(capacity.getText().trim()));
            ps.setInt(4, Integer.parseInt(occupied.getText().trim()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Room Added Successfully!");

            loadRooms();
            clearFields();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Add Error: " + e.getMessage());
        }
    }

    // UPDATE ROOM
    void updateRoom() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this, "Please select a room record.");

            return;
        }

        if (!validateRoom()) return;

        String sql =
            "UPDATE rooms SET room_number=?,room_type=?," +
            "capacity=?,occupied=? WHERE room_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, roomNumber.getText().trim());
            ps.setString(2, roomType.getSelectedItem().toString());
            ps.setInt(3, Integer.parseInt(capacity.getText().trim()));
            ps.setInt(4, Integer.parseInt(occupied.getText().trim()));

            ps.setInt(5, Integer.parseInt(
                model.getValueAt(row, 0).toString()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Room Updated Successfully!");

            loadRooms();
            clearFields();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Update Error: " + e.getMessage());
        }
    }

    // DELETE ROOM
    void deleteRoom() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this, "Please select a room record.");

            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this room?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM rooms WHERE room_id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Room Deleted Successfully!");

            loadRooms();
            clearFields();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Delete Error: " + e.getMessage());
        }
    }

    // CLEAR FIELDS
    void clearFields() {

        roomNumber.setText("");
        capacity.setText("");
        occupied.setText("0");
        roomType.setSelectedIndex(0);

        table.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new RoomManagement());
    }
}