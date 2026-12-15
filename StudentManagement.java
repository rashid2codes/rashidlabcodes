import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class StudentManagement extends JFrame {

    JTextField name, phone, address, course;
    JComboBox<String> gender;
    JTable table;
    DefaultTableModel model;

    Color dark = new Color(20, 35, 65);
    Color blue = new Color(35, 110, 190);
    Color bg = new Color(241, 245, 250);

    public StudentManagement() {

        setTitle("Hostel Management - Student Management");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JLabel heading = new JLabel(
            "STUDENT MANAGEMENT", JLabel.CENTER);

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

        // STUDENT FORM
        JPanel form = new JPanel(new GridLayout(6, 2, 15, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 220, 235)),
            new EmptyBorder(20, 25, 20, 25)
        ));

        name = new JTextField();
        gender = new JComboBox<>(
            new String[]{"Male", "Female", "Other"});
        phone = new JTextField();
        address = new JTextField();
        course = new JTextField();

        styleField(name);
        styleField(gender);
        styleField(phone);
        styleField(address);
        styleField(course);

        addField(form, "Student Name:", name);
        addField(form, "Gender:", gender);
        addField(form, "Phone:", phone);
        addField(form, "Address:", address);
        addField(form, "Course:", course);

        JButton addBtn = new JButton("ADD STUDENT");
        JButton updateBtn = new JButton("UPDATE STUDENT");

        styleButton(addBtn, blue);
        styleButton(updateBtn, new Color(20, 145, 120));

        form.add(addBtn);
        form.add(updateBtn);

        main.add(form, BorderLayout.NORTH);

        // STUDENT TABLE
        String[] columns = {
            "Student ID", "Name", "Gender",
            "Phone", "Address", "Course"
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
        scroll.setBorder(new TitledBorder("Student Records"));

        main.add(scroll, BorderLayout.CENTER);

        // BOTTOM BUTTONS
        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 10));

        bottom.setBackground(bg);

        JButton deleteBtn = new JButton("DELETE STUDENT");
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
        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearFields());
        refreshBtn.addActionListener(e -> loadStudents());
        closeBtn.addActionListener(e -> dispose());

        // TABLE SELECTION
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting() &&
                table.getSelectedRow() != -1) {

                int row = table.getSelectedRow();

                name.setText(model.getValueAt(row, 1).toString());
                gender.setSelectedItem(model.getValueAt(row, 2).toString());
                phone.setText(model.getValueAt(row, 3).toString());
                address.setText(model.getValueAt(row, 4).toString());
                course.setText(model.getValueAt(row, 5).toString());
            }
        });

        loadStudents();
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

    // LOAD STUDENTS
    void loadStudents() {

        model.setRowCount(0);

        String sql = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[] {
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("address"),
                    rs.getString("course")
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Loading Error: " + e.getMessage());
        }
    }

    // ADD STUDENT
    void addStudent() {

        if (name.getText().trim().isEmpty() ||
            phone.getText().trim().isEmpty() ||
            address.getText().trim().isEmpty() ||
            course.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Please fill all student details.");
            return;
        }

        String sql =
            "INSERT INTO students(name,gender,phone,address,course) VALUES(?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, gender.getSelectedItem().toString());
            ps.setString(3, phone.getText().trim());
            ps.setString(4, address.getText().trim());
            ps.setString(5, course.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Student Added Successfully!");

            loadStudents();
            clearFields();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Add Error: " + e.getMessage());
        }
    }

    // UPDATE STUDENT
    void updateStudent() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this, "Please select a student record.");

            return;
        }

        String sql =
            "UPDATE students SET name=?,gender=?,phone=?,address=?,course=? WHERE student_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, gender.getSelectedItem().toString());
            ps.setString(3, phone.getText().trim());
            ps.setString(4, address.getText().trim());
            ps.setString(5, course.getText().trim());

            ps.setInt(6, Integer.parseInt(
                model.getValueAt(row, 0).toString()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Student Updated Successfully!");

            loadStudents();
            clearFields();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Update Error: " + e.getMessage());
        }
    }

    // DELETE STUDENT
    void deleteStudent() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this, "Please select a student record.");

            return;
        }

        int studentId = Integer.parseInt(
            model.getValueAt(row, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this student?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM students WHERE student_id=?")) {

            ps.setInt(1, studentId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Student Deleted Successfully!");

            loadStudents();
            clearFields();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Delete Error: " + e.getMessage());
        }
    }

    // CLEAR FIELDS
    void clearFields() {

        name.setText("");
        phone.setText("");
        address.setText("");
        course.setText("");
        gender.setSelectedIndex(0);

        table.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new StudentManagement());
    }
}