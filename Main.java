package bai1704;

import java.sql.Date;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final OrderManager manager = new OrderManager();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== HỆ THỐNG QUẢN LÝ ĐƠN HÀNG ===");
            System.out.println("1. Thêm sản phẩm mới");
            System.out.println("2. Thêm khách hàng mới");
            System.out.println("3. Cập nhật thông tin khách hàng");
            System.out.println("4. Tạo đơn hàng mới");
            System.out.println("5. Hiển thị danh sách tất cả đơn hàng");
            System.out.println("6. Tìm kiếm đơn hàng theo ID Khách hàng");
            System.out.println("7. Thoát");
            System.out.print("Chọn chức năng (1-7): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": handleAddProduct(); break;
                case "2": handleAddCustomer(); break;
                case "3": handleUpdateCustomer(); break;
                case "4": handleCreateOrder(); break;
                case "5": manager.listAllOrders(); break;
                case "6": handleGetOrdersByCustomer(); break;
                case "7":
                    System.out.println("Tạm biệt!");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("Lựa chọn không hợp lệ, vui lòng chọn lại!");
            }
        }
    }

    private static void handleAddProduct() {
        try {
            System.out.println("\n--- THÊM SẢN PHẨM ---");
            String name = getNonEmptyString("Nhập tên sản phẩm: ");
            double price = getDoubleInput("Nhập giá sản phẩm: ");
            manager.addProduct(new Product(name, price));
        } catch (Exception e) { System.err.println("Lỗi: " + e.getMessage()); }
    }

    private static void handleAddCustomer() {
        try {
            System.out.println("\n--- THÊM KHÁCH HÀNG ---");
            String name = getNonEmptyString("Nhập tên khách hàng: ");
            String email = getNonEmptyString("Nhập email: ");
            manager.addCustomer(new Customer(name, email));
        } catch (Exception e) { System.err.println("Lỗi: " + e.getMessage()); }
    }

    private static void handleUpdateCustomer() {
        try {
            System.out.println("\n--- CẬP NHẬT KHÁCH HÀNG ---");
            int id = getIntInput("Nhập ID khách hàng cần sửa: ");
            String name = getNonEmptyString("Nhập tên mới: ");
            String email = getNonEmptyString("Nhập email mới: ");
            manager.updateCustomer(id, new Customer(name, email));
        } catch (Exception e) { System.err.println("Lỗi: " + e.getMessage()); }
    }

    private static void handleCreateOrder() {
        try {
            System.out.println("\n--- TẠO ĐƠN HÀNG ---");
            int customerId = getIntInput("Nhập ID Khách hàng: ");
            int productId = getIntInput("Nhập ID Sản phẩm: ");
            int quantity = getIntInput("Nhập số lượng: ");

            // Lấy giá sản phẩm từ CSDL để tính tổng tiền
            double price = manager.getProductPrice(productId);
            double totalAmount = price * quantity;
            Date today = new Date(System.currentTimeMillis());

            Order newOrder = new Order(customerId, today, totalAmount);
            manager.createOrder(newOrder);
            System.out.printf("=> Đã tính tổng tiền: %.2f (Giá: %.2f x SL: %d)\n", totalAmount, price, quantity);
        } catch (Exception e) { System.err.println("Lỗi: " + e.getMessage()); }
    }

    private static void handleGetOrdersByCustomer() {
        try {
            System.out.println("\n--- TÌM ĐƠN HÀNG CỦA KHÁCH ---");
            int id = getIntInput("Nhập ID Khách hàng: ");
            manager.getOrdersByCustomer(id);
        } catch (Exception e) { System.err.println("Lỗi: " + e.getMessage()); }
    }

    private static String getNonEmptyString(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) throw new IllegalArgumentException("Dữ liệu không được bỏ trống!");
        return input;
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) throw new IllegalArgumentException("Dữ liệu không được bỏ trống!");
        try { return Integer.parseInt(input); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Vui lòng nhập một số nguyên!"); }
    }

    private static double getDoubleInput(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) throw new IllegalArgumentException("Dữ liệu không được bỏ trống!");
        try { return Double.parseDouble(input); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Vui lòng nhập một số hợp lệ!"); }
    }
}