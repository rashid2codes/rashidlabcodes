import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class Dashboard extends JFrame {

    JLabel studentsCount, roomsCount, bedsCount, feesCount;

    Color dark = new Color(20, 35, 65);
    Color blue = new Color(35, 110, 190);
    Color background = new Color(241, 245, 250);

    Dashboard() {

        setTitle("Hostel Management System");
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // LEFT SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(dark);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel(" HOSTEL PRO");
        logo.setFont(new Font("Arial", Font.BOLD, 23));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(45));

        addSideButton(sidebar, "Dashboard", () -> loadSummary());

        addSideButton(sidebar, "Students", () ->
            new StudentManagement());

        addSideButton(sidebar, "Rooms", () ->
            new RoomManagement());

        addSideButton(sidebar, "Room Allocation", () ->
            new RoomAllocation());

        addSideButton(sidebar, "Fees", () ->
            new FeeManagement());

        addSideButton(sidebar, "Complaints", () ->
            new ComplaintManagement());

      
        sidebar.add(Box.createVerticalGlue());

        addSideButton(sidebar, "Logout", () -> {
            dispose();
            new Login();
        });

        add(sidebar, BorderLayout.WEST);

        // MAIN PANEL
        JPanel main = new JPanel(new BorderLayout(15, 20));
        main.setBackground(background);
        main.setBorder(new EmptyBorder(20, 25, 20, 25));

        // TOP HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(background);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(background);

        JLabel title = new JLabel("Hostel Management Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(dark);

        JLabel subtitle = new JLabel(
            "Manage your hostel operations in one place");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        JButton refresh = new JButton("REFRESH");
        styleButton(refresh, blue);
        refresh.addActionListener(e -> loadSummary());

        header.add(heading, BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        // HOSTEL BANNER
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(background);

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(40, 90, 150));
        banner.setPreferredSize(new Dimension(900, 180));
        banner.setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel bannerText = new JPanel();
        bannerText.setBackground(new Color(40, 90, 150));
        bannerText.setLayout(new BoxLayout(
            bannerText, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("WELCOME TO YOUR HOSTEL");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel message = new JLabel(
            "Smart management. Better living.");
        message.setForeground(Color.WHITE);
        message.setFont(new Font("Arial", Font.PLAIN, 16));

        bannerText.add(welcome);
        bannerText.add(Box.createVerticalStrut(12));
        bannerText.add(message);

        banner.add(bannerText, BorderLayout.CENTER);

        // HOSTEL IMAGE
        ImageIcon image = new ImageIcon(
            "D:\\HostelManagement\\ProjectFiles\\WhatsApp Image 2026-12-13 at 1.01.00 AM.jpeg"
        );

        if (image.getIconWidth() > 0) {

            Image scaled = image.getImage().getScaledInstance(
                280, 120, Image.SCALE_SMOOTH
            );

            JLabel photo = new JLabel(new ImageIcon(scaled));

            photo.setBorder(BorderFactory.createEmptyBorder(
                0, 10, 0, 0
            ));

            banner.add(photo, BorderLayout.EAST);
        }

        center.add(banner, BorderLayout.NORTH);

        // STATISTICS CARDS
        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setBackground(background);

        studentsCount = new JLabel("0");
        roomsCount = new JLabel("0");
        bedsCount = new JLabel("0");
        feesCount = new JLabel("0");

        cards.add(createCard("TOTAL STUDENTS",
            studentsCount, new Color(48, 115, 210)));

        cards.add(createCard("TOTAL ROOMS",
            roomsCount, new Color(20, 155, 130)));

        cards.add(createCard("AVAILABLE BEDS",
            bedsCount, new Color(225, 145, 35)));

        cards.add(createCard("TOTAL FEE RECORDS",
            feesCount, new Color(140, 85, 190)));

        center.add(cards, BorderLayout.CENTER);

        main.add(center, BorderLayout.CENTER);

        // FOOTER
        JLabel footer = new JLabel(
            "  Hostel Management System | Admin Panel",
            JLabel.CENTER);

        footer.setFont(new Font("Arial", Font.PLAIN, 12));
        footer.setForeground(Color.GRAY);
        footer.setBorder(new EmptyBorder(10, 0, 0, 0));

        main.add(footer, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        loadSummary();

        setVisible(true);
    }

    // SIDEBAR BUTTON
    void addSideButton(JPanel panel, String name, Runnable action) {

        JButton button = new JButton(name);

        button.setMaximumSize(new Dimension(190, 43));
        button.setPreferredSize(new Dimension(190, 43));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(dark);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 12, 10, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> action.run());

        panel.add(button);
        panel.add(Box.createVerticalStrut(8));
    }

    // STATISTICS CARD
    JPanel createCard(String name, JLabel value, Color accent) {

        JPanel card = new JPanel(new BorderLayout(10, 15));

        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 225, 235), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel title = new JLabel(name);
        title.setFont(new Font("Arial", Font.BOLD, 15));
        title.setForeground(new Color(90, 100, 115));

        value.setFont(new Font("Arial", Font.BOLD, 36));
        value.setForeground(accent);
        value.setHorizontalAlignment(JLabel.CENTER);

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // BUTTON STYLE
    void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // LOAD DATABASE SUMMARY
    void loadSummary() {

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            ResultSet rs = st.executeQuery(
                "SELECT COUNT(*) FROM students");

            if (rs.next())
                studentsCount.setText(rs.getString(1));

            rs = st.executeQuery(
                "SELECT COUNT(*) FROM rooms");

            if (rs.next())
                roomsCount.setText(rs.getString(1));

            rs = st.executeQuery(
                "SELECT COALESCE(SUM(capacity - occupied), 0) FROM rooms");

            if (rs.next())
                bedsCount.setText(rs.getString(1));

            rs = st.executeQuery(
                "SELECT COUNT(*) FROM fees");

            if (rs.next())
                feesCount.setText(rs.getString(1));

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Database Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new Dashboard());
    }
}