import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminPanel {
    // hard-coded admin credentials
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    public static void showAdmin(Component parent, customerfeedback app) {
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);

        int result = JOptionPane.showConfirmDialog(parent, panel, "Admin Login",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (authenticate(user, pass)) {
            SwingUtilities.invokeLater(() -> showAdminWindow(app));
        } else {
            JOptionPane.showMessageDialog(parent, "Invalid credentials", "Access Denied", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static boolean authenticate(String user, String pass) {
        return ADMIN_USER.equals(user) && ADMIN_PASS.equals(pass);
    }

    private static void showAdminWindow(customerfeedback app) {
        JFrame frame = new JFrame("Admin - All Customer Feedbacks");
        frame.setSize(800, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] cols = {"ID", "Name", "Email", "Review", "Rating", "Time"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM customers";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("review"),
                    rs.getInt("rating"),
                    rs.getTimestamp("time")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        frame.add(new JScrollPane(table), BorderLayout.CENTER);

    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton backBtn = new JButton("Back to Home");
    JButton addBtn = new JButton("Add");
    JButton editBtn = new JButton("Edit");
    JButton deleteBtn = new JButton("Delete");
    JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> {
            // reload data
            model.setRowCount(0);
            try (Connection conn = DBConnection.getConnection()) {
                String sql = "SELECT * FROM customers";
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("Review"),
                            rs.getInt("rating"),
                            rs.getTimestamp("time")
                    });
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        addBtn.addActionListener(e -> {
            JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
            JTextField nameF = new JTextField();
            JTextField emailF = new JTextField();
            JTextArea reviewA = new JTextArea(3, 20);
            JComboBox<Integer> ratingC = new JComboBox<>(new Integer[]{1,2,3,4,5});
            form.add(new JLabel("Name:")); form.add(nameF);
            form.add(new JLabel("Email:")); form.add(emailF);
            form.add(new JLabel("Rating:")); form.add(ratingC);
            form.add(new JLabel("Review:")); form.add(new JScrollPane(reviewA));

            int res = JOptionPane.showConfirmDialog(frame, form, "Add Customer Feedback", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res == JOptionPane.OK_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "INSERT INTO customers (name,email,review,rating) VALUES (?,?,?,?)";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    String nameVal = nameF.getText().trim();
                    String emailVal = emailF.getText().trim();
                    if (!EmailUtils.isValidEmail(emailVal)) {
                        JOptionPane.showMessageDialog(frame, "Please enter a valid email address", "Validation", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    ps.setString(1, nameVal);
                    ps.setString(2, emailVal);
                    ps.setString(3, reviewA.getText().trim());
                    ps.setInt(4, (Integer) ratingC.getSelectedItem());
                    ps.executeUpdate();
                    refresh.doClick();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        backBtn.addActionListener(e -> {
            // Close admin window and show main home card
            frame.dispose();
            if (app != null) {
                // ensure UI change happens on EDT
                SwingUtilities.invokeLater(() -> app.showCard("Form"));
            }
        });

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Select a row to edit", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Integer id = (Integer) model.getValueAt(row, 0);
            String curName = (String) model.getValueAt(row, 1);
            String curEmail = (String) model.getValueAt(row, 2);
            String curReview = (String) model.getValueAt(row, 3);
            Integer curRating = (Integer) model.getValueAt(row, 4);

            JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
            JTextField nameF = new JTextField(curName);
            JTextField emailF = new JTextField(curEmail);
            JTextArea reviewA = new JTextArea(curReview,3,20);
            JComboBox<Integer> ratingC = new JComboBox<>(new Integer[]{1,2,3,4,5});
            ratingC.setSelectedItem(curRating);
            form.add(new JLabel("Name:")); form.add(nameF);
            form.add(new JLabel("Email:")); form.add(emailF);
            form.add(new JLabel("Rating:")); form.add(ratingC);
            form.add(new JLabel("Review:")); form.add(new JScrollPane(reviewA));

            int res = JOptionPane.showConfirmDialog(frame, form, "Edit Customer Feedback", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res == JOptionPane.OK_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "UPDATE customers SET name=?,email=?,review=?,rating=? WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    String nameVal = nameF.getText().trim();
                    String emailVal = emailF.getText().trim();
                    if (!EmailUtils.isValidEmail(emailVal)) {
                        JOptionPane.showMessageDialog(frame, "Please enter a valid email address", "Validation", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    ps.setString(1, nameVal);
                    ps.setString(2, emailVal);
                    ps.setString(3, reviewA.getText().trim());
                    ps.setInt(4, (Integer) ratingC.getSelectedItem());
                    ps.setInt(5, id);
                    ps.executeUpdate();
                    refresh.doClick();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Select a row to delete", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Integer id = (Integer) model.getValueAt(row, 0);
            int ok = JOptionPane.showConfirmDialog(frame, "Delete selected row?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "DELETE FROM customers WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    refresh.doClick();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

    btnPanel.add(backBtn);
    btnPanel.add(addBtn);
    btnPanel.add(editBtn);
    btnPanel.add(deleteBtn);
    btnPanel.add(refresh);
        frame.add(btnPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }
}
