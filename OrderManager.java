package bai1704;

import java.sql.*;

public class OrderManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/shop_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "271105";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void addProduct(Product product) {
        String checkSql = "SELECT COUNT(*) FROM products WHERE name = ?";
        String insertSql = "INSERT INTO products (name, price) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            checkStmt.setString(1, product.getName());
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("-> CẢNH BÁO: Sản phẩm '" + product.getName() + "' đã tồn tại!");
                return;
            }

            insertStmt.setString(1, product.getName());
            insertStmt.setDouble(2, product.getPrice());
            insertStmt.executeUpdate();
            System.out.println("-> Thêm sản phẩm thành công!");
        } catch (SQLException e) {
            System.err.println("Lỗi thêm sản phẩm: " + e.getMessage());
        }
    }

    public void addCustomer(Customer customer) {
        String insertSql = "INSERT INTO customers (name, email) VALUES (?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.executeUpdate();
            System.out.println("-> Thêm khách hàng thành công!");
        } catch (SQLException e) {
            if (e.getMessage().contains("unique constraint")) {
                System.err.println("-> LỖI: Email này đã được sử dụng!");
            } else {
                System.err.println("Lỗi thêm khách hàng: " + e.getMessage());
            }
        }
    }

    public void updateCustomer(int customerId, Customer customer) {
        String updateSql = "UPDATE customers SET name = ?, email = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setInt(3, customerId);

            int rows = stmt.executeUpdate();
            if (rows > 0) System.out.println("-> Cập nhật khách hàng thành công!");
            else System.out.println("-> LỖI: Không tìm thấy khách hàng với ID " + customerId);
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật khách hàng: " + e.getMessage());
        }
    }

    public double getProductPrice(int productId) throws Exception {
        String sql = "SELECT price FROM products WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble("price");
            else throw new Exception("Không tìm thấy sản phẩm với ID: " + productId);
        }
    }
    public void createOrder(Order order) {
        String sql = "INSERT INTO orders (customer_id, order_date, total_amount) VALUES (?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, order.getCustomerId());
            stmt.setDate(2, order.getOrderDate());
            stmt.setDouble(3, order.getTotalAmount());
            stmt.executeUpdate();
            System.out.println("-> Tạo đơn hàng thành công!");
        } catch (SQLException e) {
            System.err.println("Lỗi tạo đơn hàng (Kiểm tra xem ID Khách hàng có đúng không): " + e.getMessage());
        }
    }


    public void listAllOrders() {
        String sql = "SELECT o.id, c.name AS customer_name, o.order_date, o.total_amount " +
                "FROM orders o JOIN customers c ON o.customer_id = c.id ORDER BY o.id";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- TẤT CẢ ĐƠN HÀNG ---");
            System.out.printf("%-5s | %-25s | %-12s | %-10s\n", "ID ĐH", "Tên Khách Hàng", "Ngày đặt", "Tổng tiền");
            System.out.println("----------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d | %-25s | %-12s | %-10.2f\n",
                        rs.getInt("id"), rs.getString("customer_name"), rs.getDate("order_date"), rs.getDouble("total_amount"));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách đơn hàng: " + e.getMessage());
        }
    }

    public void getOrdersByCustomer(int customerId) {
        String sql = "SELECT o.id, c.name AS customer_name, o.order_date, o.total_amount " +
                "FROM orders o JOIN customers c ON o.customer_id = c.id WHERE c.id = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                System.out.println("\n--- ĐƠN HÀNG CỦA KHÁCH HÀNG ID " + customerId + " ---");
                System.out.printf("%-5s | %-25s | %-12s | %-10s\n", "ID ĐH", "Tên Khách Hàng", "Ngày đặt", "Tổng tiền");
                System.out.println("----------------------------------------------------------------");
                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    System.out.printf("%-5d | %-25s | %-12s | %-10.2f\n",
                            rs.getInt("id"), rs.getString("customer_name"), rs.getDate("order_date"), rs.getDouble("total_amount"));
                }
                if (!hasData) System.out.println("Khách hàng này chưa có đơn hàng nào.");
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm đơn hàng: " + e.getMessage());
        }
    }
}