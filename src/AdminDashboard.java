import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

/**
 * Admin Dashboard — full CRUD for products, order management, user management.
 */
public class AdminDashboard extends JFrame {

    private JTabbedPane tabs;
    private DatabaseManager db = DatabaseManager.getInstance();

    // Products tab
    private JTable productTable;
    private DefaultTableModel productModel;

    // Orders tab
    private JTable orderTable;
    private DefaultTableModel orderModel;

    // Users tab
    private JTable userTable;
    private DefaultTableModel userModel;

    // Stats labels
    private JLabel lblProducts, lblUsers, lblOrders, lblRevenue;

    public AdminDashboard() {
        setTitle("Admin Dashboard - Handwoven Hub");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        buildUI();
        refreshStats();
    }

    private void buildUI() {
        // ── Top bar ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(168, 35, 35));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("HANDWOVEN HUB — ADMIN PANEL");
        title.setFont(new Font("Tahoma", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        topBar.add(title, BorderLayout.WEST);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBar.setOpaque(false);
        JLabel welcome = new JLabel("Welcome, " + SessionManager.getInstance().getFullName());
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Tahoma", Font.PLAIN, 12));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(127, 61, 61));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            SessionManager.getInstance().logout();
            new LogIn().setVisible(true);
            dispose();
        });
        rightBar.add(welcome);
        rightBar.add(logoutBtn);
        topBar.add(rightBar, BorderLayout.EAST);

        // ── Stats bar ────────────────────────────────────────────────────────
        JPanel statsBar = new JPanel(new GridLayout(1, 4, 10, 0));
        statsBar.setBackground(new Color(206, 145, 145));
        statsBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        lblProducts = createStatCard("Total Products", "0", new Color(127, 61, 61));
        lblUsers    = createStatCard("Customers", "0", new Color(127, 61, 61));
        lblOrders   = createStatCard("Total Orders", "0", new Color(127, 61, 61));
        lblRevenue  = createStatCard("Revenue", "₱0.00", new Color(127, 61, 61));

        statsBar.add(wrapStat("Products", lblProducts));
        statsBar.add(wrapStat("Customers", lblUsers));
        statsBar.add(wrapStat("Orders", lblOrders));
        statsBar.add(wrapStat("Revenue", lblRevenue));

        // ── Tabs ─────────────────────────────────────────────────────────────
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 13));
        tabs.addTab("📦 Products", buildProductsTab());
        tabs.addTab("🛒 Orders", buildOrdersTab());
        tabs.addTab("👥 Users", buildUsersTab());

        // ── Layout ───────────────────────────────────────────────────────────
        JPanel north = new JPanel(new BorderLayout());
        north.add(topBar, BorderLayout.NORTH);
        north.add(statsBar, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(north, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JLabel createStatCard(String label, String value, Color color) {
        JLabel lbl = new JLabel(value, SwingConstants.CENTER);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 20));
        lbl.setForeground(color);
        return lbl;
    }

    private JPanel wrapStat(String title, JLabel valueLbl) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 145, 145)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("Tahoma", Font.PLAIN, 11));
        t.setForeground(new Color(127, 61, 61));
        p.add(t, BorderLayout.NORTH);
        p.add(valueLbl, BorderLayout.CENTER);
        return p;
    }

    // ── PRODUCTS TAB ─────────────────────────────────────────────────────────

    private JPanel buildProductsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Name", "Category", "Price (₱)", "Stock", "Image"};
        productModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(productModel);
        productTable.setRowHeight(28);
        productTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        productTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        productTable.getTableHeader().setBackground(new Color(168, 35, 35));
        productTable.getTableHeader().setForeground(Color.WHITE);
        productTable.setSelectionBackground(new Color(206, 145, 145));
        productTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(60);
        productTable.getColumnModel().getColumn(5).setPreferredWidth(200);

        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setBackground(Color.WHITE);

        JButton addBtn  = makeBtn("Add Product",    new Color(168, 35, 35));
        JButton editBtn = makeBtn("Edit Product",   new Color(127, 61, 61));
        JButton delBtn  = makeBtn("Delete Product", new Color(180, 60, 60));
        JButton refBtn  = makeBtn("Refresh",        new Color(206, 145, 145));

        addBtn.addActionListener(e  -> showProductDialog(null));
        editBtn.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product first."); return; }
            showProductDialog(row);
        });
        delBtn.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product first."); return; }
            int id = (int) productModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                db.deleteProduct(id);
                loadProducts();
                refreshStats();
            }
        });
        refBtn.addActionListener(e -> { loadProducts(); refreshStats(); });

        btnPanel.add(addBtn); btnPanel.add(editBtn); btnPanel.add(delBtn); btnPanel.add(refBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadProducts();
        return panel;
    }

    private void loadProducts() {
        productModel.setRowCount(0);
        for (Object[] p : db.getAllProducts()) {
            productModel.addRow(new Object[]{p[0], p[1], p[5], String.format("%.2f", p[3]), p[4], p[6]});
        }
    }

    private void showProductDialog(Integer editRow) {
        boolean isEdit = editRow != null;
        JDialog dlg = new JDialog(this, isEdit ? "Edit Product" : "Add Product", true);
        dlg.setSize(480, 420);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField fName  = new JTextField(20);
        JTextArea  fDesc  = new JTextArea(3, 20);
        fDesc.setLineWrap(true);
        JTextField fPrice = new JTextField(10);
        JTextField fStock = new JTextField(10);
        JTextField fCat   = new JTextField(15);
        JTextField fImage = new JTextField(20);
        JButton browseBtn = makeBtn("Browse...", new Color(206, 145, 145));

        if (isEdit) {
            fName.setText((String) productModel.getValueAt(editRow, 1));
            fCat.setText((String) productModel.getValueAt(editRow, 2));
            fPrice.setText(productModel.getValueAt(editRow, 3).toString());
            fStock.setText(productModel.getValueAt(editRow, 4).toString());
            fImage.setText((String) productModel.getValueAt(editRow, 5));
            // Load description from DB
            int pid = (int) productModel.getValueAt(editRow, 0);
            for (Object[] p : db.getAllProducts()) {
                if ((int) p[0] == pid) { fDesc.setText((String) p[2]); break; }
            }
        }

        browseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "jpg","jpeg","png","gif"));
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                java.io.File selected = fc.getSelectedFile();
                // Copy image into project's src/images/ folder so it's always accessible
                java.io.File destDir = new java.io.File("src/images");
                destDir.mkdirs();
                java.io.File dest = new java.io.File(destDir, selected.getName());
                try {
                    java.nio.file.Files.copy(selected.toPath(), dest.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    // Save as absolute path so CustomerDashboard can load it
                    fImage.setText(dest.getAbsolutePath());
                    JOptionPane.showMessageDialog(dlg,
                        "Image copied to src/images/" + selected.getName(),
                        "Image Saved", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    // If copy fails, just use the original path
                    fImage.setText(selected.getAbsolutePath());
                }
            }
        });

        addFormRow(form, gbc, "Name *",       fName,  0);
        addFormRow(form, gbc, "Description",  new JScrollPane(fDesc), 1);
        addFormRow(form, gbc, "Price (₱) *",  fPrice, 2);
        addFormRow(form, gbc, "Stock *",      fStock, 3);
        addFormRow(form, gbc, "Category *",   fCat,   4);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.3;
        form.add(new JLabel("Image Path"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JPanel imgRow = new JPanel(new BorderLayout(5, 0));
        imgRow.add(fImage, BorderLayout.CENTER);
        imgRow.add(browseBtn, BorderLayout.EAST);
        form.add(imgRow, gbc);

        dlg.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton saveBtn   = makeBtn("Save", new Color(168, 35, 35));
        JButton cancelBtn = makeBtn("Cancel", new Color(127, 61, 61));
        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            try {
                String name  = fName.getText().trim();
                String desc  = fDesc.getText().trim();
                double price = Double.parseDouble(fPrice.getText().trim());
                int stock    = Integer.parseInt(fStock.getText().trim());
                String cat   = fCat.getText().trim();
                String img   = fImage.getText().trim();

                if (name.isEmpty() || cat.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Name and Category are required.");
                    return;
                }
                if (isEdit) {
                    int pid = (int) productModel.getValueAt(editRow, 0);
                    db.updateProduct(pid, name, desc, price, stock, cat, img);
                } else {
                    db.addProduct(name, desc, price, stock, cat, img);
                }
                loadProducts();
                refreshStats();
                dlg.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Price and Stock must be valid numbers.");
            }
        });
        btns.add(saveBtn); btns.add(cancelBtn);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── ORDERS TAB ───────────────────────────────────────────────────────────

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 4));
        legend.setBackground(new Color(245, 245, 245));
        legend.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        legend.add(colorDot(new Color(255, 220, 100), "Pending"));
        legend.add(colorDot(new Color(100, 200, 100), "Completed"));
        legend.add(colorDot(new Color(220, 100, 100), "Cancelled"));
        panel.add(legend, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Username", "Customer", "Date", "Total (₱)", "Status"};
        orderModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        orderTable = new JTable(orderModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(new Color(168, 35, 35));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setForeground(Color.BLACK);
                    String status = (String) getModel().getValueAt(row, 5);
                    if ("Pending".equals(status)) {
                        c.setBackground(new Color(255, 243, 180));
                    } else if ("Completed".equals(status)) {
                        c.setBackground(new Color(220, 255, 220));
                    } else if ("Cancelled".equals(status)) {
                        c.setBackground(new Color(255, 220, 220));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        };
        orderTable.setRowHeight(28);
        orderTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        orderTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        orderTable.getTableHeader().setBackground(new Color(168, 35, 35));
        orderTable.getTableHeader().setForeground(Color.WHITE);
        orderTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton viewBtn     = makeBtn("View Receipt",   new Color(168, 35, 35));
        JButton paidBtn     = makeBtn("Mark Completed", new Color(60, 150, 60));
        JButton pendingBtn  = makeBtn("Mark Pending",   new Color(200, 150, 0));
        JButton cancelBtn   = makeBtn("Mark Cancelled", new Color(180, 60, 60));
        JButton refBtn      = makeBtn("Refresh",        new Color(206, 145, 145));

        viewBtn.addActionListener(e -> {
            int row = orderTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select an order first."); return; }
            int oid = (int) orderModel.getValueAt(row, 0);
            new ReceiptDialog(this, oid).setVisible(true);
        });
        paidBtn.addActionListener(e    -> updateSelectedOrderStatus("Completed"));
        pendingBtn.addActionListener(e -> updateSelectedOrderStatus("Pending"));
        cancelBtn.addActionListener(e  -> updateSelectedOrderStatus("Cancelled"));
        refBtn.addActionListener(e     -> loadOrders());

        btnPanel.add(viewBtn);
        btnPanel.add(paidBtn);
        btnPanel.add(pendingBtn);
        btnPanel.add(cancelBtn);
        btnPanel.add(refBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadOrders();
        return panel;
    }

    private JPanel colorDot(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setForeground(color);
        dot.setFont(new Font("Tahoma", Font.BOLD, 16));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 11));
        p.add(dot); p.add(lbl);
        return p;
    }

    private void loadOrders() {
        orderModel.setRowCount(0);
        for (Object[] o : db.getAllOrders()) {
            orderModel.addRow(new Object[]{o[0], o[1], o[2], o[3], String.format("%.2f", o[4]), o[5]});
        }
    }

    private void updateSelectedOrderStatus(String status) {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table first.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int oid = (int) orderModel.getValueAt(row, 0);
        db.updateOrderStatus(oid, status);
        loadOrders();
        refreshStats();
        // Re-select the same row so admin can see the updated status
        if (row < orderTable.getRowCount()) {
            orderTable.setRowSelectionInterval(row, row);
        }
        JOptionPane.showMessageDialog(this,
            "Order #" + oid + " marked as " + status + ".",
            "Status Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── USERS TAB ────────────────────────────────────────────────────────────

    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Username", "Full Name", "Email", "Phone", "Role"};
        userModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        userTable = new JTable(userModel);
        userTable.setRowHeight(28);
        userTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        userTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        userTable.getTableHeader().setBackground(new Color(168, 35, 35));
        userTable.getTableHeader().setForeground(Color.WHITE);
        userTable.setSelectionBackground(new Color(206, 145, 145));

        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton delBtn = makeBtn("Delete User", new Color(180, 60, 60));
        JButton refBtn = makeBtn("Refresh",     new Color(206, 145, 145));

        delBtn.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
            String role = (String) userModel.getValueAt(row, 5);
            if ("admin".equals(role)) { JOptionPane.showMessageDialog(this, "Cannot delete admin account."); return; }
            int uid = (int) userModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this user?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { db.deleteUser(uid); loadUsers(); refreshStats(); }
        });
        refBtn.addActionListener(e -> loadUsers());

        btnPanel.add(delBtn); btnPanel.add(refBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadUsers();
        return panel;
    }

    private void loadUsers() {
        userModel.setRowCount(0);
        for (Object[] u : db.getAllUsers()) {
            userModel.addRow(u);
        }
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────

    private void refreshStats() {
        lblProducts.setText(String.valueOf(db.getTotalProducts()));
        lblUsers.setText(String.valueOf(db.getTotalUsers()));
        lblOrders.setText(String.valueOf(db.getTotalOrders()));
        lblRevenue.setText(String.format("₱%.2f", db.getTotalRevenue()));
    }

    private JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Tahoma", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String label, Component field, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 12));
        lbl.setForeground(new Color(127, 61, 61));
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panel.add(field, gbc);
    }
}
