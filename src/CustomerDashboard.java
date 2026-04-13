import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Customer Dashboard — browse products, manage cart, place orders, view history.
 */
public class CustomerDashboard extends JFrame {

    private DatabaseManager db = DatabaseManager.getInstance();
    private SessionManager  session = SessionManager.getInstance();

    private JTabbedPane tabs;

    // Shop tab
    private JPanel productsPanel;
    private JComboBox<String> categoryFilter;

    // Cart tab
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel cartTotalLabel;

    // Orders tab
    private JTable orderTable;
    private DefaultTableModel orderModel;

    public CustomerDashboard() {
        setTitle("Handwoven Hub — Customer Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 660);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        // ── Top bar ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(168, 35, 35));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("HANDWOVEN HUB");
        title.setFont(new Font("Tahoma", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        topBar.add(title, BorderLayout.WEST);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBar.setOpaque(false);
        JLabel welcome = new JLabel("Hello, " + session.getFullName() + "!");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Tahoma", Font.PLAIN, 12));

        JButton logoutBtn = makeBtn("Logout", new Color(127, 61, 61));
        logoutBtn.addActionListener(e -> {
            session.logout();
            new LogIn().setVisible(true);
            dispose();
        });
        rightBar.add(welcome);
        rightBar.add(logoutBtn);
        topBar.add(rightBar, BorderLayout.EAST);

        // ── Tabs ─────────────────────────────────────────────────────────────
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 13));
        tabs.addTab("🛍 Shop",       buildShopTab());
        tabs.addTab("🛒 My Cart",    buildCartTab());
        tabs.addTab("📋 My Orders",  buildOrdersTab());

        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ── SHOP TAB ─────────────────────────────────────────────────────────────

    private JPanel buildShopTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterBar.setBackground(new Color(206, 145, 145));
        filterBar.add(new JLabel("Filter by Category:"));
        categoryFilter = new JComboBox<>(new String[]{
            "All", "Table Runners", "Bags", "Pillows", "Wall Hanging", "Scarves"
        });
        categoryFilter.setFont(new Font("Tahoma", Font.PLAIN, 12));
        categoryFilter.addActionListener(e -> loadProducts());
        filterBar.add(categoryFilter);

        JButton refreshBtn = makeBtn("Refresh", new Color(168, 35, 35));
        refreshBtn.addActionListener(e -> loadProducts());
        filterBar.add(refreshBtn);
        panel.add(filterBar, BorderLayout.NORTH);

        // Products grid (scrollable)
        productsPanel = new JPanel();
        productsPanel.setLayout(new WrapLayout(FlowLayout.LEFT, 15, 15));
        productsPanel.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(productsPanel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll, BorderLayout.CENTER);

        loadProducts();
        return panel;
    }

    private void loadProducts() {
        productsPanel.removeAll();
        String selected = (String) categoryFilter.getSelectedItem();
        List<Object[]> products = "All".equals(selected)
            ? db.getAllProducts()
            : db.getProductsByCategory(selected);

        for (Object[] p : products) {
            productsPanel.add(buildProductCard(p));
        }
        productsPanel.revalidate();
        productsPanel.repaint();
    }

    private JPanel buildProductCard(Object[] p) {
        int    pid   = (int)    p[0];
        String name  = (String) p[1];
        String desc  = (String) p[2];
        double price = (double) p[3];
        int    stock = (int)    p[4];
        String imgPath = (String) p[6];

        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setPreferredSize(new Dimension(200, 300));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 145, 145), 1),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        // Image — supports both classpath resources and absolute file paths
        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(180, 150));
        imgLabel.setBorder(BorderFactory.createLineBorder(new Color(230, 200, 200)));
        try {
            ImageIcon icon = null;
            if (imgPath != null && !imgPath.isEmpty()) {
                // Try as absolute file path first
                java.io.File imgFile = new java.io.File(imgPath);
                if (imgFile.exists()) {
                    icon = new ImageIcon(imgFile.getAbsolutePath());
                } else {
                    // Fall back to classpath resource
                    java.net.URL url = getClass().getResource(imgPath);
                    if (url != null) icon = new ImageIcon(url);
                }
            }
            if (icon != null && icon.getIconWidth() > 0) {
                Image scaled = icon.getImage().getScaledInstance(180, 150, Image.SCALE_SMOOTH);
                imgLabel.setIcon(new ImageIcon(scaled));
            } else {
                imgLabel.setText("No Image");
                imgLabel.setForeground(Color.GRAY);
            }
        } catch (Exception e) {
            imgLabel.setText("No Image");
            imgLabel.setForeground(Color.GRAY);
        }
        card.add(imgLabel, BorderLayout.NORTH);

        // Info
        JPanel info = new JPanel(new GridLayout(3, 1, 2, 2));
        info.setBackground(Color.WHITE);
        JLabel nameLbl = new JLabel("<html><b>" + name + "</b></html>");
        nameLbl.setFont(new Font("Tahoma", Font.PLAIN, 11));
        nameLbl.setForeground(new Color(127, 61, 61));
        JLabel priceLbl = new JLabel("₱" + String.format("%.2f", price));
        priceLbl.setFont(new Font("Tahoma", Font.BOLD, 13));
        priceLbl.setForeground(new Color(168, 35, 35));
        JLabel stockLbl = new JLabel(stock > 0 ? "In Stock: " + stock : "Out of Stock");
        stockLbl.setFont(new Font("Tahoma", Font.PLAIN, 10));
        stockLbl.setForeground(stock > 0 ? new Color(0, 128, 0) : Color.RED);
        info.add(nameLbl); info.add(priceLbl); info.add(stockLbl);
        card.add(info, BorderLayout.CENTER);

        // Add to cart button
        JButton addBtn = makeBtn("Add to Cart", new Color(168, 35, 35));
        addBtn.setEnabled(stock > 0);
        addBtn.addActionListener(e -> {
            db.addToCart(session.getUserId(), pid, 1);
            JOptionPane.showMessageDialog(this,
                name + " added to cart!", "Cart", JOptionPane.INFORMATION_MESSAGE);
            loadCart();
        });
        card.add(addBtn, BorderLayout.SOUTH);

        return card;
    }

    // ── CART TAB ─────────────────────────────────────────────────────────────

    private JPanel buildCartTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Cart ID", "Product", "Unit Price (₱)", "Qty", "Subtotal (₱)"};
        cartModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(28);
        cartTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        cartTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        cartTable.getTableHeader().setBackground(new Color(168, 35, 35));
        cartTable.getTableHeader().setForeground(Color.WHITE);
        cartTable.setSelectionBackground(new Color(206, 145, 145));
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(250);

        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // Bottom bar
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 5, 5, 5));

        cartTotalLabel = new JLabel("Total: ₱0.00");
        cartTotalLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        cartTotalLabel.setForeground(new Color(127, 61, 61));
        bottom.add(cartTotalLabel, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton removeBtn  = makeBtn("Remove Item",  new Color(180, 60, 60));
        JButton checkoutBtn = makeBtn("Checkout",    new Color(168, 35, 35));
        JButton refBtn     = makeBtn("Refresh",      new Color(206, 145, 145));

        removeBtn.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select an item first."); return; }
            int cartId = (int) cartModel.getValueAt(row, 0);
            db.removeFromCart(cartId);
            loadCart();
        });
        checkoutBtn.addActionListener(e -> handleCheckout());
        refBtn.addActionListener(e -> loadCart());

        btnPanel.add(removeBtn); btnPanel.add(refBtn); btnPanel.add(checkoutBtn);
        bottom.add(btnPanel, BorderLayout.EAST);
        panel.add(bottom, BorderLayout.SOUTH);

        loadCart();
        return panel;
    }

    private void loadCart() {
        cartModel.setRowCount(0);
        double total = 0;
        for (Object[] item : db.getCart(session.getUserId())) {
            double subtotal = (double) item[3] * (int) item[4];
            total += subtotal;
            cartModel.addRow(new Object[]{
                item[0], item[2],
                String.format("%.2f", item[3]),
                item[4],
                String.format("%.2f", subtotal)
            });
        }
        cartTotalLabel.setText(String.format("Total: ₱%.2f", total));
    }

    private void handleCheckout() {
        List<Object[]> cartItems = db.getCart(session.getUserId());
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double total = cartItems.stream()
            .mapToDouble(i -> (double) i[3] * (int) i[4]).sum();

        // Build item summary
        StringBuilder summary = new StringBuilder();
        summary.append("ORDER SUMMARY\n");
        summary.append("─────────────────────────────\n");
        for (Object[] item : cartItems) {
            summary.append(String.format("• %s  x%d  ₱%.2f\n",
                item[2], item[4], (double) item[3] * (int) item[4]));
        }
        summary.append("─────────────────────────────\n");
        summary.append(String.format("TOTAL:  ₱%.2f\n\n", total));
        summary.append("⚠ Your order will be marked as PENDING\n");
        summary.append("until payment is confirmed by the admin.\n\n");
        summary.append("Proceed with checkout?");

        int confirm = JOptionPane.showConfirmDialog(this,
            summary.toString(),
            "Confirm Order", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int orderId = db.placeOrder(session.getUserId(), cartItems, total);
            if (orderId > 0) {
                loadCart();
                loadOrders();
                tabs.setSelectedIndex(2);
                JOptionPane.showMessageDialog(this,
                    "✅ Order #" + orderId + " placed successfully!\n\n" +
                    "Status: PENDING PAYMENT\n" +
                    "Please wait for the admin to confirm your payment.\n" +
                    "You can view your receipt in the My Orders tab.",
                    "Order Placed", JOptionPane.INFORMATION_MESSAGE);
                new ReceiptDialog(this, orderId).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Order failed. Please try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── ORDERS TAB ───────────────────────────────────────────────────────────

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Order ID", "Date", "Total (₱)", "Status"};
        orderModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        orderTable = new JTable(orderModel);
        orderTable.setRowHeight(28);
        orderTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        orderTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        orderTable.getTableHeader().setBackground(new Color(168, 35, 35));
        orderTable.getTableHeader().setForeground(Color.WHITE);
        orderTable.setSelectionBackground(new Color(206, 145, 145));

        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton viewBtn = makeBtn("View Receipt", new Color(168, 35, 35));
        JButton refBtn  = makeBtn("Refresh",      new Color(206, 145, 145));

        viewBtn.addActionListener(e -> {
            int row = orderTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select an order first."); return; }
            int oid = (int) orderModel.getValueAt(row, 0);
            new ReceiptDialog(this, oid).setVisible(true);
        });
        refBtn.addActionListener(e -> loadOrders());

        btnPanel.add(viewBtn); btnPanel.add(refBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadOrders();
        return panel;
    }

    private void loadOrders() {
        orderModel.setRowCount(0);
        for (Object[] o : db.getOrdersByUser(session.getUserId())) {
            orderModel.addRow(new Object[]{o[0], o[1], String.format("%.2f", o[2]), o[3]});
        }
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────

    private JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Tahoma", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * FlowLayout that wraps components to next line when panel width is exceeded.
     */
    static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }
        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }
        @Override
        public Dimension minimumLayoutSize(Container target) {
            return layoutSize(target, false);
        }
        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth == 0) targetWidth = Integer.MAX_VALUE;
                int hgap = getHgap(), vgap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);
                int width = 0, height = 0, rowWidth = 0, rowHeight = 0;
                int nmembers = target.getComponentCount();
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowWidth + d.width > maxWidth) {
                            width = Math.max(width, rowWidth);
                            height += rowHeight + vgap;
                            rowWidth = 0; rowHeight = 0;
                        }
                        rowWidth += d.width + hgap;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                width = Math.max(width, rowWidth);
                height += rowHeight + insets.top + insets.bottom + vgap * 2;
                return new Dimension(width, height);
            }
        }
    }
}
