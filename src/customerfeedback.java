import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class customerfeedback {

    private JFrame frame;
    private JPanel mainPanel;
    private JTable feedbackTable;
    private DefaultTableModel tableModel;

    private int selectedRating = 0;
    private JButton[] ratingButtons = new JButton[5];
    private String[] ratingTexts = {"1", "2", "3", "4", "5"};

    private JTextField txtName, txtEmail;
    private JTextArea txtReview;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new customerfeedback().createDashboard());
    }

    public void createDashboard() {
    frame = new JFrame("Feedback Hub");
    // increase window width so heading and content have more room
    frame.setSize(1000, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());


        JPanel navPanel = new JPanel(null);
        navPanel.setPreferredSize(new Dimension(200, 500));
        navPanel.setBackground(new Color(0, 102, 153));

        JButton btnSubmit = makeNavButton("Home", 160);
    JButton btnAdmin = makeNavButton("Admin", 220);

        navPanel.add(btnSubmit);
    navPanel.add(btnAdmin);

        mainPanel = new JPanel(new CardLayout());
        JPanel formPanel = createFormPanel();
        JPanel tablePanel = createTablePanel("All Reviews");

        mainPanel.add(formPanel, "Form");
        mainPanel.add(tablePanel, "Table");

        btnSubmit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showCard("Form");
            }
        });


        btnAdmin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Show admin login and panel, pass this instance so admin can return to Home
                AdminPanel.showAdmin(frame, customerfeedback.this);
            }
        });

        frame.add(navPanel, BorderLayout.WEST);
        frame.add(mainPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private JButton makeNavButton(String text, int y) {
        JButton btn = new JButton(text);
        btn.setBounds(20, y, 160, 40);
        btn.setBackground(new Color(0, 153, 153));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(new Color(245, 245, 245));

    // Use HTML label so text can wrap/center reliably and avoid truncation
    JLabel lblTitle = new JLabel("<html><div style='text-align:left'>Customer Feedback &amp; Review Application</div></html>", SwingConstants.LEFT);
    lblTitle.setFont(new Font("Verdana", Font.BOLD, 26));
    lblTitle.setHorizontalAlignment(SwingConstants.LEFT);
    // shift slightly left and give enough width so heading displays nicely
    lblTitle.setBounds(40, 10, 820, 60);
        formPanel.add(lblTitle);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(100, 100, 100, 25);
        txtName = new JTextField();
        txtName.setBounds(220, 100, 250, 30);
        formPanel.add(lblName);
        formPanel.add(txtName);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(100, 150, 100, 25);
        txtEmail = new JTextField();
        txtEmail.setBounds(220, 150, 250, 30);
        formPanel.add(lblEmail);
        formPanel.add(txtEmail);

    JLabel lblReview = new JLabel("Feedback:");
        lblReview.setBounds(100, 200, 100, 25);
        txtReview = new JTextArea();
        txtReview.setLineWrap(true);
        txtReview.setWrapStyleWord(true);
        JScrollPane reviewScroll = new JScrollPane(txtReview);
        reviewScroll.setBounds(220, 200, 250, 100);
        formPanel.add(lblReview);
        formPanel.add(reviewScroll);

        JLabel lblRating = new JLabel("Rating:");
        lblRating.setBounds(100, 320, 100, 25);
        formPanel.add(lblRating);

        JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ratingPanel.setBounds(220, 320, 400, 40);
        for (int i = 0; i < 5; i++) {
            final int index = i + 1;
            ratingButtons[i] = new JButton(ratingTexts[i]);
            ratingButtons[i].setFocusPainted(false);
            ratingButtons[i].setFont(new Font("Tahoma",Font.PLAIN,12));
            ratingButtons[i].setMargin(new Insets(2,2,2,2));
            ratingButtons[i].addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    setRating(index);
                }
            });
            ratingPanel.add(ratingButtons[i]);
        }
        formPanel.add(ratingPanel);

        JButton submitBtn = new JButton("Submit");
        submitBtn.setBounds(220, 380, 150, 40);
        submitBtn.setBackground(new Color(0, 153, 76));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                submitFeedback();
            }
        });
        formPanel.add(submitBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBounds(380, 380, 120, 40);
        clearBtn.setBackground(new Color(204, 0, 51));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
        formPanel.add(clearBtn);

        return formPanel;
    }

    private JPanel createTablePanel(String title) {
        JPanel tablePanel = new JPanel(new BorderLayout());
        JLabel tableTitle = new JLabel(title, SwingConstants.CENTER);
        tableTitle.setFont(new Font("Verdana", Font.BOLD, 20));
        tablePanel.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Email", "Feedback", "Rating", "Time"};
        tableModel = new DefaultTableModel(columns, 0);
        feedbackTable = new JTable(tableModel);
        tablePanel.add(new JScrollPane(feedbackTable), BorderLayout.CENTER);

        // Toolbar with CRUD actions for the reviews table
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        // Refresh simply reloads the data
        refreshBtn.addActionListener(e -> loadFeedbacks());

        // Edit selected row
        editBtn.addActionListener(e -> {
            int row = feedbackTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Select a row to edit", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // Retrieve current values
            Object idObj = tableModel.getValueAt(row, 0);
            int id = (idObj instanceof Number) ? ((Number) idObj).intValue() : Integer.parseInt(idObj.toString());
            String curName = String.valueOf(tableModel.getValueAt(row, 1));
            String curEmail = String.valueOf(tableModel.getValueAt(row, 2));
            String curReview = String.valueOf(tableModel.getValueAt(row, 3));
            Object ratingObj = tableModel.getValueAt(row, 4);
            int curRating = (ratingObj instanceof Number) ? ((Number) ratingObj).intValue() : Integer.parseInt(ratingObj.toString());

            JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
            JTextField nameF = new JTextField(curName);
            JTextField emailF = new JTextField(curEmail);
            JTextArea reviewA = new JTextArea(curReview, 3, 20);
            JComboBox<Integer> ratingC = new JComboBox<>(new Integer[]{1,2,3,4,5});
            ratingC.setSelectedItem(curRating);
            form.add(new JLabel("Name:")); form.add(nameF);
            form.add(new JLabel("Email:")); form.add(emailF);
            form.add(new JLabel("Rating:")); form.add(ratingC);
            form.add(new JLabel("Review:")); form.add(new JScrollPane(reviewA));

            int res = JOptionPane.showConfirmDialog(frame, form, "Edit Review", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res == JOptionPane.OK_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "UPDATE customers SET name=?, email=?, review=?, rating=? WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, nameF.getText().trim());
                    ps.setString(2, emailF.getText().trim());
                    ps.setString(3, reviewA.getText().trim());
                    ps.setInt(4, (Integer) ratingC.getSelectedItem());
                    ps.setInt(5, id);
                    ps.executeUpdate();
                    loadFeedbacks();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Delete selected row
        deleteBtn.addActionListener(e -> {
            int row = feedbackTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Select a row to delete", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Object idObj = tableModel.getValueAt(row, 0);
            int id = (idObj instanceof Number) ? ((Number) idObj).intValue() : Integer.parseInt(idObj.toString());

            int ok = JOptionPane.showConfirmDialog(frame, "Delete selected review?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "DELETE FROM customers WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    loadFeedbacks();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        toolPanel.add(editBtn);
        toolPanel.add(deleteBtn);
        toolPanel.add(refreshBtn);
        tablePanel.add(toolPanel, BorderLayout.SOUTH);

        return tablePanel;
    }

    public void showCard(String cardName) {
        ((CardLayout) mainPanel.getLayout()).show(mainPanel, cardName);
    }

    private void setRating(int index) {
        selectedRating = index;
        for (int i = 0; i < ratingButtons.length; i++) {
            if (i == index - 1) {
                ratingButtons[i].setBackground(Color.GREEN);
                ratingButtons[i].setForeground(Color.WHITE);
            } else {
                ratingButtons[i].setBackground(null);
                ratingButtons[i].setForeground(Color.BLACK);
            }
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtEmail.setText("");
        txtReview.setText("");
        selectedRating = 0;
        for (JButton btn : ratingButtons) {
            btn.setBackground(null);
            btn.setForeground(Color.BLACK);
        }
    }

    private void submitFeedback() {
    String name = txtName.getText().trim();
    String email = txtEmail.getText().trim();
    String review = txtReview.getText().trim();

        if (name.isEmpty() || email.isEmpty() || review.isEmpty() || selectedRating == 0) {
            JOptionPane.showMessageDialog(frame, "Please fill all fields and select rating");
            return;
        }

        if (!EmailUtils.isValidEmail(email)) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid email address");
            return;
        }

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3306/connection", "root", "Sana224100")) {
            String sql = "INSERT INTO customers (name,email,review,rating) VALUES (?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, review);
            ps.setInt(4, selectedRating);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(frame, "Review Submitted!");
            clearForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Database Error: " + e.getMessage());
        }
    }

    private void loadFeedbacks() {
        tableModel.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3306/connection", "root", "Sana224100")) {
            String sql = "SELECT * FROM customers";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("review"),
                        rs.getInt("rating"),
                        rs.getTimestamp("time")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Database Error: " + e.getMessage());
        }
    }
}


