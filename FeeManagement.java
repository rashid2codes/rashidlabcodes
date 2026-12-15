import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class FeeManagement extends JFrame {

    JTextField studentId, amount;
    JComboBox<String> method, status;
    JTable table;
    DefaultTableModel model;

    Color dark = new Color(20, 35, 65);
    Color blue = new Color(35, 110, 190);
    Color bg = new Color(241, 245, 250);

    public FeeManagement() {

        setTitle("Hostel Management - Fee Management");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JLabel heading = new JLabel(
            "FEE MANAGEMENT", JLabel.CENTER);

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

        // FEE FORM
        JPanel form = new JPanel(new GridLayout(5, 2, 15, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 220, 235)),
            new EmptyBorder(20, 25, 20, 25)
        ));

        studentId = new JTextField();
        amount = new JTextField();

        method = new JComboBox<>(
            new String[]{"Cash", "UPI", "Bank Transfer"});

        status = new JComboBox<>(
            new String[]{"Paid", "Pending"});

        styleField(studentId);
        styleField(amount);
        styleField(method);
        styleField(status);

        addField(form, "Student ID:", studentId);
        addField(form, "Fee Amount:", amount);
        addField(form, "Payment Method:", method);
        addField(form, "Payment Status:", status);

        JButton addBtn = new JButton("ADD FEE");
        JButton clearBtn = new JButton("CLEAR");

        styleButton(addBtn, blue);
        styleButton(clearBtn, new Color(100, 110, 125));

        form.add(addBtn);
        form.add(clearBtn);

        main.add(form, BorderLayout.NORTH);

        // FEE TABLE
        String[] columns = {
            "Fee ID",
            "Student ID",
            "Amount",
            "Payment Date",
            "Payment Method",
            "Status"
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
        scroll.setBorder(new TitledBorder("Fee Records"));

        main.add(scroll, BorderLayout.CENTER);

        // BOTTOM BUTTONS
        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 10));

        bottom.setBackground(bg);

        JButton deleteBtn = new JButton("DELETE FEE");
        JButton refreshBtn = new JButton("REFRESH");
        JButton closeBtn = new JButton("CLOSE");

        styleButton(deleteBtn, new Color(190, 65, 65));
        styleButton(refreshBtn, new Color(20, 145, 120));
        styleButton(closeBtn, dark);

        bottom.add(deleteBtn);
        bottom.add(refreshBtn);
        bottom.add(closeBtn);

        main.add(bottom, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addBtn.addActionListener(e -> addFee());
        deleteBtn.addActionListener(e -> deleteFee());
        clearBtn.addActionListener(e -> clearFields());
        refreshBtn.addActionListener(e -> loadFees());
        closeBtn.addActionListener(e -> dispose());

        loadFees();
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

    // LOAD FEE RECORDS
    void loadFees() {

        model.setRowCount(0);

        String sql = "SELECT * FROM fees ORDER BY fee_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[] {
                    rs.getInt("fee_id"),
                    rs.getInt("student_id"),
                    rs.getDouble("amount"),
                    rs.getDate("payment_date"),
                    rs.getString("payment_method"),
                    rs.getString("status")
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Loading Error: " + e.getMessage());
        }
    }

    // ADD FEE
    void addFee() {

        if (studentId.getText().trim().isEmpty() ||
            amount.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Please enter Student ID and Fee Amount.");

            return;
        }

        try {

            int id = Integer.parseInt(studentId.getText().trim());
            double fee = Double.parseDouble(amount.getText().trim());

            if (id <= 0 || fee <= 0) {

                JOptionPane.showMessageDialog(
                    this, "Enter a valid Student ID and Amount!");

                return;
            }

            String sql =
                "INSERT INTO fees(student_id,amount,payment_date," +
                "payment_method,status) VALUES(?,?,CURDATE(),?,?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);
                ps.setDouble(2, fee);
                ps.setString(3, method.getSelectedItem().toString());
                ps.setString(4, status.getSelectedItem().toString());

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                this, "Fee Record Added Successfully!");

            loadFees();
            clearFields();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this, "Student ID and Amount must be valid numbers!");

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Add Error: " + e.getMessage());
        }
    }

    // DELETE FEE
    void deleteFee() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this, "Please select a fee record first!");

            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this fee record?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM fees WHERE fee_id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Fee Record Deleted Successfully!");

            loadFees();
            clearFields();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Delete Error: " + e.getMessage());
        }
    }

    // CLEAR FIELDS
    void clearFields() {

        studentId.setText("");
        amount.setText("");
        method.setSelectedIndex(0);
        status.setSelectedIndex(0);

        table.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new FeeManagement());
    }
}