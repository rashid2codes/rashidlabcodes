import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ComplaintManagement extends JFrame {

    JComboBox<String> studentBox;
    JComboBox<String> statusBox;
    JTextArea description;
    JTable table;
    DefaultTableModel model;

    Color dark = new Color(20, 35, 65);
    Color blue = new Color(35, 110, 190);
    Color bg = new Color(241, 245, 250);

    public ComplaintManagement() {

        setTitle("Hostel Management - Complaint Management");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JLabel heading = new JLabel(
            "COMPLAINT MANAGEMENT", JLabel.CENTER);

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

        // FORM
        JPanel form = new JPanel(new GridLayout(4, 2, 15, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(new CompoundBorder(
            new LineBorder(new Color(210, 220, 235)),
            new EmptyBorder(20, 25, 20, 25)
        ));

        studentBox = new JComboBox<>();
        statusBox = new JComboBox<>(
            new String[]{"Pending", "In Progress", "Resolved"}
        );

        description = new JTextArea(4, 25);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        form.add(createLabel("Select Student:"));
        form.add(studentBox);

        form.add(createLabel("Complaint Description:"));
        form.add(new JScrollPane(description));

        form.add(createLabel("Complaint Status:"));
        form.add(statusBox);

        JButton addBtn = new JButton("ADD COMPLAINT");
        JButton updateBtn = new JButton("UPDATE STATUS");

        styleButton(addBtn, blue);
        styleButton(updateBtn, new Color(20, 145, 120));

        form.add(addBtn);
        form.add(updateBtn);

        main.add(form, BorderLayout.NORTH);

        // TABLE
        String[] columns = {
            "Complaint ID",
            "Student ID",
            "Student Name",
            "Description",
            "Complaint Date",
            "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new TitledBorder("Complaint Records"));

        main.add(scroll, BorderLayout.CENTER);

        // BOTTOM BUTTONS
        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 10));

        bottom.setBackground(bg);

        JButton deleteBtn = new JButton("DELETE COMPLAINT");
        JButton refreshBtn = new JButton("REFRESH");
        JButton closeBtn = new JButton("CLOSE");

        styleButton(deleteBtn, new Color(190, 65, 65));
        styleButton(refreshBtn, blue);
        styleButton(closeBtn, dark);

        bottom.add(deleteBtn);
        bottom.add(refreshBtn);
        bottom.add(closeBtn);

        main.add(bottom, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        // ACTIONS
        addBtn.addActionListener(e -> addComplaint());
        updateBtn.addActionListener(e -> updateComplaint());
        deleteBtn.addActionListener(e -> deleteComplaint());
        refreshBtn.addActionListener(e -> refreshAll());
        closeBtn.addActionListener(e -> dispose());

        refreshAll();

        setVisible(true);
    }

    JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        return label;
    }

    void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 18, 12, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // LOAD STUDENTS
    void loadStudents() {

        studentBox.removeAllItems();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT student_id, name FROM students ORDER BY student_id");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                studentBox.addItem(
                    rs.getInt("student_id") + " - " +
                    rs.getString("name"));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Student Loading Error: " + e.getMessage());
        }
    }

    // ADD COMPLAINT
    void addComplaint() {

        if (studentBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(
                this, "Please select a student.");
            return;
        }

        String complaintText = description.getText().trim();

        if (complaintText.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter complaint description.");
            return;
        }

        try {

            int studentId = Integer.parseInt(
                studentBox.getSelectedItem().toString().split(" - ")[0]);

            String status = statusBox.getSelectedItem().toString();

            String sql =
                "INSERT INTO complaints " +
                "(student_id, description, complaint_date, status) " +
                "VALUES (?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                ps.setString(2, complaintText);
                ps.setDate(3, Date.valueOf(LocalDate.now()));
                ps.setString(4, status);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(
                    this, "Complaint added successfully!");

                description.setText("");
                statusBox.setSelectedIndex(0);
                refreshAll();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Add Complaint Error: " + e.getMessage());
        }
    }

    // UPDATE COMPLAINT STATUS
    void updateComplaint() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a complaint from the table.");
            return;
        }

        int complaintId =
            Integer.parseInt(model.getValueAt(row, 0).toString());

        String[] statuses = {
            "Pending", "In Progress", "Resolved"
        };

        String newStatus = (String) JOptionPane.showInputDialog(
            this,
            "Select New Status:",
            "Update Complaint",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            model.getValueAt(row, 5).toString()
        );

        if (newStatus == null) return;

        String sql =
            "UPDATE complaints SET status = ? WHERE complaint_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, complaintId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Complaint status updated!");

            refreshAll();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Update Error: " + e.getMessage());
        }
    }

    // DELETE COMPLAINT
    void deleteComplaint() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a complaint.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this complaint?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        int complaintId =
            Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql =
            "DELETE FROM complaints WHERE complaint_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, complaintId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Complaint deleted successfully!");

            refreshAll();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Delete Error: " + e.getMessage());
        }
    }

    // LOAD COMPLAINT RECORDS
    void loadComplaints() {

        model.setRowCount(0);

        String sql =
            "SELECT c.complaint_id, c.student_id, s.name, " +
            "c.description, c.complaint_date, c.status " +
            "FROM complaints c " +
            "JOIN students s ON c.student_id = s.student_id " +
            "ORDER BY c.complaint_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("complaint_id"),
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDate("complaint_date"),
                    rs.getString("status")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Records Error: " + e.getMessage());
        }
    }

    // REFRESH
    void refreshAll() {
        loadStudents();
        loadComplaints();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new ComplaintManagement());
    }
}