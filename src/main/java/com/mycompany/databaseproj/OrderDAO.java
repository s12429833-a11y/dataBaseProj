
package com.mycompany.databaseproj;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

public class OrderDAO {

    // حفظ طلب كامل يحتوي على عدة منتجات
    public boolean addOrders(ArrayList<Order> orderItems) {

        if (orderItems == null || orderItems.isEmpty()) {
            return false;
        }

        String insertSQL = """
                INSERT INTO public.orders
                    (order_id, item_id, player_id, employee_id, quantity, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {
                int orderId;

                String sequenceSQL =
                        "SELECT nextval('public.orders_order_id_seq')";

                try (PreparedStatement ps =
                             connection.prepareStatement(sequenceSQL);
                     ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        connection.rollback();
                        return false;
                    }

                    orderId = rs.getInt(1);
                }

                try (PreparedStatement ps =
                             connection.prepareStatement(insertSQL)) {

                    for (Order order : orderItems) {

                        if (order == null
                                || order.getItem() == null
                                || order.getQuantity() <= 0) {

                            throw new SQLException("Invalid order item.");
                        }

                        order.setOrderId(orderId);

                        ps.setInt(1, orderId);
                        ps.setInt(2, order.getItem().getId());
                        ps.setInt(3, order.getPlayerId());

                        if (order.getEmployeeId() == null) {
                            ps.setNull(4, Types.INTEGER);
                        } else {
                            ps.setInt(4, order.getEmployeeId());
                        }

                        ps.setInt(5, order.getQuantity());
                        ps.setString(6, toDatabaseStatus(order.getStatus()));

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                connection.commit();

                System.out.println(
                        "Order saved successfully. Order ID: " + orderId
                );

                return true;

            } catch (SQLException e) {
                connection.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // إضافة سجل طلب واحد
    public boolean addOrder(Order order) {

        if (order == null
                || order.getOrderId() == null
                || order.getItem() == null) {
            return false;
        }

        String sql = """
                INSERT INTO public.orders
                    (order_id, item_id, player_id, employee_id, quantity, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setInt(1, order.getOrderId());
                ps.setInt(2, order.getItem().getId());
                ps.setInt(3, order.getPlayerId());

                if (order.getEmployeeId() == null) {
                    ps.setNull(4, Types.INTEGER);
                } else {
                    ps.setInt(4, order.getEmployeeId());
                }

                ps.setInt(5, order.getQuantity());
                ps.setString(6, toDatabaseStatus(order.getStatus()));

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // جلب جميع الطلبات من قاعدة البيانات
    public ArrayList<Order> getAllOrders(ArrayList<MenuItem> menuItems) {

        ArrayList<Order> orders = new ArrayList<>();

        String sql = """
                SELECT order_id, item_id, player_id,
                       employee_id, quantity, status
                FROM public.orders
                ORDER BY order_id, item_id
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return orders;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int itemId = rs.getInt("item_id");

                    MenuItem item = findMenuItem(menuItems, itemId);

                    if (item == null) {
                        continue;
                    }

                    Order order = new Order(
                            item,
                            rs.getInt("quantity"),
                            rs.getInt("player_id")
                    );

                    order.setOrderId(rs.getInt("order_id"));

                    int employeeId = rs.getInt("employee_id");

                    if (!rs.wasNull()) {
                        order.setEmployeeId(employeeId);
                    }

                    order.setStatus(rs.getString("status"));

                    orders.add(order);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    // تحديث حالة منتج معين داخل الطلب
    public boolean updateOrderStatus(
            int orderId,
            int itemId,
            String status) {

        String sql = """
                UPDATE public.orders
                SET status = ?
                WHERE order_id = ? AND item_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setString(1, toDatabaseStatus(status));
                ps.setInt(2, orderId);
                ps.setInt(3, itemId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // تحديث حالة الطلب كاملًا بجميع منتجاته
    public boolean updateOrderStatus(int orderId, String status) {

        String sql = """
                UPDATE public.orders
                SET status = ?
                WHERE order_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setString(1, toDatabaseStatus(status));
                ps.setInt(2, orderId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // تعيين موظف مسؤول عن الطلب كاملًا
    public boolean assignEmployeeToOrder(
            int orderId,
            int employeeId) {

        String sql = """
                UPDATE public.orders
                SET employee_id = ?,
                    status = 'Preparing'
                WHERE order_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setInt(1, employeeId);
                ps.setInt(2, orderId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private MenuItem findMenuItem(
            ArrayList<MenuItem> menuItems,
            int itemId) {

        if (menuItems == null) {
            return null;
        }

        for (MenuItem item : menuItems) {

            if (item != null && item.getId() == itemId) {
                return item;
            }
        }

        return null;
    }

    private String toDatabaseStatus(String status) {

        if (status == null) {
            return "Preparing";
        }

        switch (status.trim().toUpperCase()) {

            case "READY":
            case "PREPARED":
                return "Ready";

            case "CANCELLED":
                return "Cancelled";

            case "PREPARING":
            default:
                return "Preparing";
        }
    }

    // إنشاء طلب مع خصم الرصيد وحفظ حركة المحفظة
    public boolean placeOrder(
            ArrayList<Order> orderItems,
            int playerId,
            BigDecimal total) {

        if (orderItems == null || orderItems.isEmpty()
                || total == null
                || total.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        String balanceSQL = """
                UPDATE public.player
                SET balance = balance - ?
                WHERE player_id = ?
                AND balance >= ?
                RETURNING balance
                """;

        String transactionSQL = """
                INSERT INTO public.wallet_transactions
                (player_id, type, source, amount, balance_after, description)
                VALUES (?, 'DEDUCT', 'MENU', ?, ?, ?)
                """;

        String sequenceSQL =
                "SELECT nextval('public.orders_order_id_seq')";

        String orderSQL = """
                INSERT INTO public.orders
                    (order_id, item_id, player_id, employee_id, quantity, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            con.setAutoCommit(false);

            try {

                total = total.setScale(2, RoundingMode.HALF_UP);

                // 1. خصم الرصيد
                BigDecimal newBalance;

                try (PreparedStatement ps =
                             con.prepareStatement(balanceSQL)) {

                    ps.setBigDecimal(1, total);
                    ps.setInt(2, playerId);
                    ps.setBigDecimal(3, total);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        newBalance = rs.getBigDecimal("balance");
                    }
                }

                // 2. تسجيل حركة المحفظة
                try (PreparedStatement ps =
                             con.prepareStatement(transactionSQL)) {

                    ps.setInt(1, playerId);
                    ps.setBigDecimal(2, total);
                    ps.setBigDecimal(3, newBalance);
                    ps.setString(4, "Food Order");

                    ps.executeUpdate();
                }

                // 3. إنشاء رقم واحد للطلب
                int orderId;

                try (PreparedStatement ps =
                             con.prepareStatement(sequenceSQL);
                     ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Could not generate order ID.");
                    }

                    orderId = rs.getInt(1);
                }

                // 4. حفظ جميع المنتجات بنفس رقم الطلب
                try (PreparedStatement ps =
                             con.prepareStatement(orderSQL)) {

                    for (Order order : orderItems) {

                        if (order == null
                                || order.getItem() == null
                                || order.getQuantity() <= 0
                                || order.getPlayerId() != playerId) {

                            throw new SQLException("Invalid order item.");
                        }

                        order.setOrderId(orderId);

                        ps.setInt(1, orderId);
                        ps.setInt(2, order.getItem().getId());
                        ps.setInt(3, playerId);

                        if (order.getEmployeeId() == null) {
                            ps.setNull(4, Types.INTEGER);
                        } else {
                            ps.setInt(4, order.getEmployeeId());
                        }

                        ps.setInt(5, order.getQuantity());
                        ps.setString(6, toDatabaseStatus(order.getStatus()));

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // 5. تأكيد جميع العمليات
                con.commit();

                return true;

            } catch (SQLException | RuntimeException ex) {

                con.rollback();
                ex.printStackTrace();

                return false;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
