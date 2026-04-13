import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.util.List;

/**
 * Printable receipt dialog shown after a successful order.
 */
public class ReceiptDialog extends JDialog implements Printable {

    private int orderId;
    private JTextArea receiptArea;

    public ReceiptDialog(Frame parent, int orderId) {
        super(parent, "Order Receipt", true);
        this.orderId = orderId;
        buildUI();
        loadReceipt();
        setSize(480, 600);
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        // Header
        JLabel title = new JLabel("HANDWOVEN HUB - OFFICIAL RECEIPT", SwingConstants.CENTER);
        title.setFont(new Font("Tahoma", Font.BOLD, 14));
        title.setForeground(new Color(127, 61, 61));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(title, BorderLayout.NORTH);

        // Receipt content
        receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        add(new JScrollPane(receiptArea), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton printBtn = new JButton("Print Receipt");
        printBtn.setBackground(new Color(168, 35, 35));
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(new Font("Tahoma", Font.BOLD, 12));
        printBtn.setFocusPainted(false);
        printBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        printBtn.addActionListener(e -> printReceipt());

        JButton closeBtn = new JButton("Close");
        closeBtn.setBackground(new Color(206, 145, 145));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Tahoma", Font.BOLD, 12));
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dispose());

        btnPanel.add(printBtn);
        btnPanel.add(closeBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadReceipt() {
        DatabaseManager db = DatabaseManager.getInstance();
        Object[] order = db.getOrderById(orderId);
        List<Object[]> items = db.getOrderItems(orderId);

        if (order == null) {
            receiptArea.setText("Receipt not found.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("================================================\n");
        sb.append("           HANDWOVEN HUB\n");
        sb.append("   Poblacion Ward II, Minglanilla Cebu\n");
        sb.append("   handwovenhub@gmail.com | 0935-315-2547\n");
        sb.append("================================================\n\n");
        sb.append(String.format("Receipt No : #%04d\n", (int) order[0]));
        sb.append(String.format("Date       : %s\n", order[5]));
        sb.append(String.format("Customer   : %s\n", order[2]));
        sb.append(String.format("Email      : %s\n", order[3] != null ? order[3] : "N/A"));
        sb.append(String.format("Address    : %s\n", order[4] != null ? order[4] : "N/A"));
        sb.append(String.format("Status     : %s\n", order[7]));
        sb.append("\n------------------------------------------------\n");
        sb.append(String.format("%-25s %4s %10s\n", "ITEM", "QTY", "AMOUNT"));
        sb.append("------------------------------------------------\n");

        double subtotal = 0;
        for (Object[] item : items) {
            String name = (String) item[0];
            int qty = (int) item[1];
            double price = (double) item[2];
            double lineTotal = qty * price;
            subtotal += lineTotal;
            if (name.length() > 24) name = name.substring(0, 21) + "...";
            sb.append(String.format("%-25s %4d %10.2f\n", name, qty, lineTotal));
        }

        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-25s %4s %10.2f\n", "SUBTOTAL", "", subtotal));
        sb.append(String.format("%-25s %4s %10.2f\n", "TOTAL", "", (double) order[6]));
        sb.append("================================================\n\n");
        sb.append("   Thank you for supporting local artisans!\n");
        sb.append("   Handmade -- Handcrafted -- Hand-loomed\n");
        sb.append("================================================\n");

        receiptArea.setText(sb.toString());
        receiptArea.setCaretPosition(0);
    }

    private void printReceipt() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "Print failed: " + e.getMessage(),
                    "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        if (pageIndex > 0) return NO_SUCH_PAGE;
        Graphics2D g2 = (Graphics2D) g;
        g2.translate(pf.getImageableX(), pf.getImageableY());
        g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
        String[] lines = receiptArea.getText().split("\n");
        int y = 15;
        for (String line : lines) {
            g2.drawString(line, 5, y);
            y += 14;
            if (y > pf.getImageableHeight() - 10) break;
        }
        return PAGE_EXISTS;
    }
}
