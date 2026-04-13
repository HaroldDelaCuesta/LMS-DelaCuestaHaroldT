package internalpage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class addbook extends JInternalFrame {

    private JTable bookTable;
    private DefaultTableModel tableModel;

    public addbook() {
        // --- Frame Setup ---
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20)); 

        // --- Header ---
        JLabel titleLabel = new JLabel("Library Inventory Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(44, 62, 80));
        add(titleLabel, BorderLayout.NORTH);

        // --- LEFT SIDE: The Book Form ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        formPanel.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Form Fields
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Book ISBN / ID:"), gbc);
        gbc.gridy = 1; JTextField txtIsbn = new JTextField(); formPanel.add(txtIsbn, gbc);

        gbc.gridy = 2; formPanel.add(new JLabel("Book Title:"), gbc);
        gbc.gridy = 3; JTextField txtTitle = new JTextField(); formPanel.add(txtTitle, gbc);

        gbc.gridy = 4; formPanel.add(new JLabel("Author Name:"), gbc);
        gbc.gridy = 5; JTextField txtAuthor = new JTextField(); formPanel.add(txtAuthor, gbc);

        gbc.gridy = 6; formPanel.add(new JLabel("Quantity (Copies):"), gbc);
        gbc.gridy = 7; JTextField txtQty = new JTextField(); formPanel.add(txtQty, gbc);

        gbc.gridy = 8; gbc.insets = new Insets(25, 10, 5, 10);
        JButton btnAdd = new JButton("ADD NEW BOOK");
        btnAdd.setBackground(new Color(39, 174, 96)); // Success Green
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAdd.setPreferredSize(new Dimension(0, 40));
        formPanel.add(btnAdd, gbc);
        
        gbc.gridy = 9; gbc.insets = new Insets(5, 10, 10, 10);
        JButton btnClear = new JButton("CLEAR FORM");
        btnClear.setBackground(new Color(149, 165, 166)); // Neutral Gray
        btnClear.setForeground(Color.WHITE);
        formPanel.add(btnClear, gbc);

        // --- RIGHT SIDE: The Live Inventory Grid ---
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setOpaque(false);

        // Setup the Table Model
        String[] columns = {"Internal ID", "ISBN", "Book Title", "Author", "Stock"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } 
        };
        
        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(30);
        bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        bookTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        bookTable.getTableHeader().setBackground(new Color(230, 230, 230));
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Hide the Internal ID column from the user, but keep it for the database
        bookTable.getColumnModel().getColumn(0).setMinWidth(0);
        bookTable.getColumnModel().getColumn(0).setMaxWidth(0);
        bookTable.getColumnModel().getColumn(0).setWidth(0);
        
        JScrollPane scrollPane = new JScrollPane(bookTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Buttons for the Table
        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tableActions.setOpaque(false);
        
        JButton btnDelete = new JButton("Delete Selected Book");
        btnDelete.setBackground(new Color(231, 76, 60)); // Danger Red
        btnDelete.setForeground(Color.WHITE);

        tableActions.add(btnDelete);
        tablePanel.add(tableActions, BorderLayout.SOUTH);

        // Assemble Main Layout
        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // --- Initial Data Load ---
        loadBooksIntoTable();

        // --- ACTION LISTENERS ---

        // 1. CLEAR FORM
        btnClear.addActionListener(e -> {
            txtIsbn.setText(""); txtTitle.setText(""); txtAuthor.setText(""); txtQty.setText("");
        });

        // 2. ADD BOOK
        btnAdd.addActionListener(e -> {
            String isbn = txtIsbn.getText().trim();
            String title = txtTitle.getText().trim();
            String author = txtAuthor.getText().trim();
            String qtyStr = txtQty.getText().trim();

            if(isbn.isEmpty() || title.isEmpty() || author.isEmpty() || qtyStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all book details.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int qty = Integer.parseInt(qtyStr); // Ensure qty is a number
                
                // Self-closing Database Connection
                try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
                     PreparedStatement insert = con.prepareStatement("INSERT INTO book_details(isbn, title, author, quantity) VALUES (?, ?, ?, ?)")) {
                    
                    insert.setString(1, isbn);
                    insert.setString(2, title);
                    insert.setString(3, author);
                    insert.setInt(4, qty);

                    if(insert.executeUpdate() > 0) {
                        JOptionPane.showMessageDialog(this, "Book added to inventory!");
                        txtIsbn.setText(""); txtTitle.setText(""); txtAuthor.setText(""); txtQty.setText("");
                        loadBooksIntoTable(); // Refresh grid
                        
                        // Update the dashboard cards silently behind the scenes!
                        Component[] frames = getDesktopPane().getComponents();
                        for (Component frame : frames) {
                            if (frame instanceof dashabord) {
                                // Forces the home screen to recount if it's open behind this
                                frame.repaint(); 
                            }
                        }
                    }
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Quantity must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                if(ex.getMessage().contains("UNIQUE constraint failed")) {
                    JOptionPane.showMessageDialog(this, "A book with this ISBN already exists!", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 3. DELETE BOOK
        btnDelete.addActionListener(e -> {
            int selectedRow = bookTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a book from the table to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int bookId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            String bookTitle = tableModel.getValueAt(selectedRow, 2).toString();

            int confirm = JOptionPane.showConfirmDialog(this, "Permanently delete '" + bookTitle + "' from inventory?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
                     PreparedStatement del = con.prepareStatement("DELETE FROM book_details WHERE book_id = ?")) {
                    
                    del.setInt(1, bookId);
                    
                    if(del.executeUpdate() > 0) {
                        JOptionPane.showMessageDialog(this, "Book removed from inventory.");
                        loadBooksIntoTable(); // Refresh grid
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
                }
            }
        });
    }

    // --- Database Fetching ---
    private void loadBooksIntoTable() {
        tableModel.setRowCount(0); 
        try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM book_details ORDER BY title")) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("isbn"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getInt("quantity")
                });
            }
        } catch (Exception e) {
            System.err.println("Failed to load inventory: " + e.getMessage());
        }
    }
}