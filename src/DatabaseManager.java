import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all database operations using a single shared SQLite connection.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:handwovenhub.db";
    private static DatabaseManager instance;
    private Connection conn;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(DB_URL);
            exec("PRAGMA busy_timeout=5000");  // wait up to 5 seconds if locked
            exec("PRAGMA journal_mode=WAL");   // WAL allows concurrent reads
            exec("PRAGMA foreign_keys=ON");
            initDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    /** Returns the single shared connection, reconnecting if needed. */
    private Connection conn() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(DB_URL);
                exec("PRAGMA busy_timeout=5000");
                exec("PRAGMA journal_mode=WAL");
                exec("PRAGMA foreign_keys=ON");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return conn;
    }

    private void exec(String sql) throws SQLException {
        Statement st = conn.createStatement();
        st.execute(sql);
        st.close();
    }

    // ─── INIT ────────────────────────────────────────────────────────────────

    private void initDatabase() throws SQLException {
        exec("CREATE TABLE IF NOT EXISTS users (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "username TEXT UNIQUE NOT NULL," +
            "password TEXT NOT NULL," +
            "full_name TEXT, email TEXT, phone TEXT, address TEXT," +
            "role TEXT NOT NULL DEFAULT 'customer')");

        exec("CREATE TABLE IF NOT EXISTS products (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL, description TEXT," +
            "price REAL NOT NULL, stock INTEGER DEFAULT 0," +
            "category TEXT, image_path TEXT)");

        exec("CREATE TABLE IF NOT EXISTS orders (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "user_id INTEGER NOT NULL, order_date TEXT NOT NULL," +
            "total_amount REAL NOT NULL, status TEXT DEFAULT 'Pending'," +
            "FOREIGN KEY(user_id) REFERENCES users(id))");

        exec("CREATE TABLE IF NOT EXISTS order_items (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "order_id INTEGER NOT NULL, product_id INTEGER NOT NULL," +
            "quantity INTEGER NOT NULL, unit_price REAL NOT NULL," +
            "FOREIGN KEY(order_id) REFERENCES orders(id)," +
            "FOREIGN KEY(product_id) REFERENCES products(id))");

        exec("CREATE TABLE IF NOT EXISTS cart (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "user_id INTEGER NOT NULL, product_id INTEGER NOT NULL," +
            "quantity INTEGER NOT NULL DEFAULT 1," +
            "FOREIGN KEY(user_id) REFERENCES users(id)," +
            "FOREIGN KEY(product_id) REFERENCES products(id))");

        seedData();
    }

    private void seedData() throws SQLException {
        PreparedStatement ps = conn().prepareStatement(
            "INSERT OR IGNORE INTO users(username,password,full_name,email,role) VALUES(?,?,?,?,?)");
        ps.setString(1,"admin"); ps.setString(2,"admin123");
        ps.setString(3,"Administrator"); ps.setString(4,"handwovenhub@gmail.com");
        ps.setString(5,"admin"); ps.executeUpdate(); ps.close();

        ResultSet rs = conn().createStatement().executeQuery("SELECT COUNT(*) FROM products");
        if (rs.getInt(1) > 0) { rs.close(); return; }
        rs.close();

        String[][] products = {
            {"Handwoven Table Runner","Beautiful handwoven table runner.","345.00","10","Table Runners","/images/SHOP1.jpg"},
            {"Artisan Woven Tote Bag","Handcrafted woven tote bag.","449.00","8","Bags","/images/SHOP2.jpg"},
            {"Handcrafted Throw Pillows","Soft woven throw pillows.","237.00","15","Pillows","/images/SHOP3.jpg"},
            {"Rustic Woven Wall Hanging","Rustic handwoven wall hanging.","219.00","12","Wall Hanging","/images/SHOP4.jpg"},
            {"Boho Fringe Scarf","Boho-style fringe scarf.","129.00","20","Scarves","/images/boho.png"},
            {"Indigo Shibori Scarf","Indigo shibori-dyed scarf.","146.00","18","Scarves","/images/indigo.png"},
            {"Autumn Harvest Scarf","Warm autumn tones scarf.","158.00","14","Scarves","/images/autumn.png"}
        };
        ps = conn().prepareStatement(
            "INSERT INTO products(name,description,price,stock,category,image_path) VALUES(?,?,?,?,?,?)");
        for (String[] p : products) {
            ps.setString(1,p[0]); ps.setString(2,p[1]);
            ps.setDouble(3,Double.parseDouble(p[2])); ps.setInt(4,Integer.parseInt(p[3]));
            ps.setString(5,p[4]); ps.setString(6,p[5]); ps.executeUpdate();
        }
        ps.close();
    }

    // ─── USERS ───────────────────────────────────────────────────────────────

    public String[] loginUser(String username, String password) {
        try {
            PreparedStatement ps = conn().prepareStatement(
                "SELECT id,username,full_name,role FROM users WHERE username=? AND password=?");
            ps.setString(1,username); ps.setString(2,password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String[] r = {String.valueOf(rs.getInt("id")), rs.getString("username"),
                              rs.getString("full_name"), rs.getString("role")};
                rs.close(); ps.close(); return r;
            }
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean registerUser(String username, String password, String fullName,
                                String email, String phone, String address) {
        try {
            PreparedStatement ps = conn().prepareStatement(
                "INSERT INTO users(username,password,full_name,email,phone,address,role) VALUES(?,?,?,?,?,?,'customer')");
            ps.setString(1,username); ps.setString(2,password); ps.setString(3,fullName);
            ps.setString(4,email); ps.setString(5,phone); ps.setString(6,address);
            ps.executeUpdate(); ps.close(); return true;
        } catch (SQLException e) { return false; }
    }

    public boolean usernameExists(String username) {
        try {
            PreparedStatement ps = conn().prepareStatement("SELECT id FROM users WHERE username=?");
            ps.setString(1,username);
            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();
            rs.close(); ps.close(); return exists;
        } catch (SQLException e) { return false; }
    }

    public List<Object[]> getAllUsers() {
        List<Object[]> list = new ArrayList<>();
        try {
            Statement st = conn().createStatement();
            ResultSet rs = st.executeQuery("SELECT id,username,full_name,email,phone,role FROM users ORDER BY id");
            while (rs.next()) list.add(new Object[]{rs.getInt("id"),rs.getString("username"),
                rs.getString("full_name"),rs.getString("email"),rs.getString("phone"),rs.getString("role")});
            rs.close(); st.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public void deleteUser(int userId) {
        try {
            PreparedStatement ps = conn().prepareStatement("DELETE FROM users WHERE id=? AND role!='admin'");
            ps.setInt(1,userId); ps.executeUpdate(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── PRODUCTS ────────────────────────────────────────────────────────────

    public List<Object[]> getAllProducts() {
        List<Object[]> list = new ArrayList<>();
        try {
            Statement st = conn().createStatement();
            ResultSet rs = st.executeQuery("SELECT id,name,description,price,stock,category,image_path FROM products ORDER BY id");
            while (rs.next()) list.add(new Object[]{rs.getInt("id"),rs.getString("name"),rs.getString("description"),
                rs.getDouble("price"),rs.getInt("stock"),rs.getString("category"),rs.getString("image_path")});
            rs.close(); st.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> getProductsByCategory(String category) {
        List<Object[]> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn().prepareStatement(
                "SELECT id,name,description,price,stock,category,image_path FROM products WHERE category=? ORDER BY id");
            ps.setString(1,category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Object[]{rs.getInt("id"),rs.getString("name"),rs.getString("description"),
                rs.getDouble("price"),rs.getInt("stock"),rs.getString("category"),rs.getString("image_path")});
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addProduct(String name, String desc, double price, int stock, String category, String imagePath) {
        try {
            PreparedStatement ps = conn().prepareStatement(
                "INSERT INTO products(name,description,price,stock,category,image_path) VALUES(?,?,?,?,?,?)");
            ps.setString(1,name); ps.setString(2,desc); ps.setDouble(3,price);
            ps.setInt(4,stock); ps.setString(5,category); ps.setString(6,imagePath);
            ps.executeUpdate(); ps.close(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateProduct(int id, String name, String desc, double price, int stock, String category, String imagePath) {
        try {
            PreparedStatement ps = conn().prepareStatement(
                "UPDATE products SET name=?,description=?,price=?,stock=?,category=?,image_path=? WHERE id=?");
            ps.setString(1,name); ps.setString(2,desc); ps.setDouble(3,price);
            ps.setInt(4,stock); ps.setString(5,category); ps.setString(6,imagePath); ps.setInt(7,id);
            ps.executeUpdate(); ps.close(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteProduct(int id) {
        try {
            PreparedStatement ps = conn().prepareStatement("DELETE FROM products WHERE id=?");
            ps.setInt(1,id); ps.executeUpdate(); ps.close(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ─── CART ────────────────────────────────────────────────────────────────

    public void addToCart(int userId, int productId, int qty) {
        try {
            PreparedStatement check = conn().prepareStatement(
                "SELECT id,quantity FROM cart WHERE user_id=? AND product_id=?");
            check.setInt(1,userId); check.setInt(2,productId);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                int cartId = rs.getInt("id"); rs.close(); check.close();
                PreparedStatement upd = conn().prepareStatement("UPDATE cart SET quantity=quantity+? WHERE id=?");
                upd.setInt(1,qty); upd.setInt(2,cartId); upd.executeUpdate(); upd.close();
            } else {
                rs.close(); check.close();
                PreparedStatement ins = conn().prepareStatement("INSERT INTO cart(user_id,product_id,quantity) VALUES(?,?,?)");
                ins.setInt(1,userId); ins.setInt(2,productId); ins.setInt(3,qty); ins.executeUpdate(); ins.close();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Object[]> getCart(int userId) {
        List<Object[]> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn().prepareStatement(
                "SELECT c.id,p.id as pid,p.name,p.price,c.quantity,p.image_path " +
                "FROM cart c JOIN products p ON c.product_id=p.id WHERE c.user_id=?");
            ps.setInt(1,userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Object[]{rs.getInt("id"),rs.getInt("pid"),rs.getString("name"),
                rs.getDouble("price"),rs.getInt("quantity"),rs.getString("image_path")});
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public void removeFromCart(int cartId) {
        try {
            PreparedStatement ps = conn().prepareStatement("DELETE FROM cart WHERE id=?");
            ps.setInt(1,cartId); ps.executeUpdate(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── ORDERS ──────────────────────────────────────────────────────────────

    public int placeOrder(int userId, List<Object[]> cartItems, double total) {
        Connection c = conn();
        try {
            c.setAutoCommit(false);

            PreparedStatement orderPs = c.prepareStatement(
                "INSERT INTO orders(user_id,order_date,total_amount,status) VALUES(?,datetime('now','localtime'),?,'Pending')",
                Statement.RETURN_GENERATED_KEYS);
            orderPs.setInt(1, userId); orderPs.setDouble(2, total);
            orderPs.executeUpdate();
            ResultSet keys = orderPs.getGeneratedKeys();
            int orderId = keys.getInt(1);
            keys.close(); orderPs.close();

            for (Object[] item : cartItems) {
                int pid = (int) item[1]; double price = (double) item[3]; int qty = (int) item[4];
                PreparedStatement ip = c.prepareStatement(
                    "INSERT INTO order_items(order_id,product_id,quantity,unit_price) VALUES(?,?,?,?)");
                ip.setInt(1, orderId); ip.setInt(2, pid); ip.setInt(3, qty); ip.setDouble(4, price);
                ip.executeUpdate(); ip.close();

                PreparedStatement sp = c.prepareStatement("UPDATE products SET stock=stock-? WHERE id=?");
                sp.setInt(1, qty); sp.setInt(2, pid); sp.executeUpdate(); sp.close();
            }

            PreparedStatement cp = c.prepareStatement("DELETE FROM cart WHERE user_id=?");
            cp.setInt(1, userId); cp.executeUpdate(); cp.close();

            c.commit();
            c.setAutoCommit(true);
            return orderId;

        } catch (SQLException e) {
            try { c.rollback(); c.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return -1;
        }
    }

    public List<Object[]> getOrdersByUser(int userId) {
        List<Object[]> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn().prepareStatement(
                "SELECT id,order_date,total_amount,status FROM orders WHERE user_id=? ORDER BY id DESC");
            ps.setInt(1,userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Object[]{rs.getInt("id"),rs.getString("order_date"),
                rs.getDouble("total_amount"),rs.getString("status")});
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> getAllOrders() {
        List<Object[]> list = new ArrayList<>();
        try {
            Statement st = conn().createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT o.id,u.username,u.full_name,o.order_date,o.total_amount,o.status " +
                "FROM orders o JOIN users u ON o.user_id=u.id ORDER BY o.id DESC");
            while (rs.next()) list.add(new Object[]{rs.getInt("id"),rs.getString("username"),
                rs.getString("full_name"),rs.getString("order_date"),
                rs.getDouble("total_amount"),rs.getString("status")});
            rs.close(); st.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> getOrderItems(int orderId) {
        List<Object[]> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn().prepareStatement(
                "SELECT p.name,oi.quantity,oi.unit_price " +
                "FROM order_items oi JOIN products p ON oi.product_id=p.id WHERE oi.order_id=?");
            ps.setInt(1,orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Object[]{rs.getString("name"),rs.getInt("quantity"),rs.getDouble("unit_price")});
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Object[] getOrderById(int orderId) {
        try {
            PreparedStatement ps = conn().prepareStatement(
                "SELECT o.id,u.username,u.full_name,u.email,u.address,o.order_date,o.total_amount,o.status " +
                "FROM orders o JOIN users u ON o.user_id=u.id WHERE o.id=?");
            ps.setInt(1,orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Object[] r = {rs.getInt("id"),rs.getString("username"),rs.getString("full_name"),
                    rs.getString("email"),rs.getString("address"),rs.getString("order_date"),
                    rs.getDouble("total_amount"),rs.getString("status")};
                rs.close(); ps.close(); return r;
            }
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void updateOrderStatus(int orderId, String status) {
        try {
            PreparedStatement ps = conn().prepareStatement("UPDATE orders SET status=? WHERE id=?");
            ps.setString(1,status); ps.setInt(2,orderId); ps.executeUpdate(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── STATS ───────────────────────────────────────────────────────────────

    public int getTotalProducts() {
        try { Statement st = conn().createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM products");
            int n = rs.getInt(1); rs.close(); st.close(); return n;
        } catch (SQLException e) { return 0; }
    }

    public int getTotalUsers() {
        try { Statement st = conn().createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users WHERE role='customer'");
            int n = rs.getInt(1); rs.close(); st.close(); return n;
        } catch (SQLException e) { return 0; }
    }

    public int getTotalOrders() {
        try { Statement st = conn().createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM orders");
            int n = rs.getInt(1); rs.close(); st.close(); return n;
        } catch (SQLException e) { return 0; }
    }

    public double getTotalRevenue() {
        try { Statement st = conn().createStatement();
            ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(total_amount),0) FROM orders WHERE status='Completed'");
            double n = rs.getDouble(1); rs.close(); st.close(); return n;
        } catch (SQLException e) { return 0; }
    }
}
