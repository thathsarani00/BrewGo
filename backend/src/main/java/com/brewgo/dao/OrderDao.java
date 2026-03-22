package com.brewgo.dao;

import com.brewgo.model.Order;
import com.brewgo.model.OrderItem;
import com.brewgo.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    private static final String ORDER_SELECT =
        "SELECT o.order_id, o.users_user_id, o.total_amount, o.status, o.order_type, o.delivery_address, o.created_at, " +
        "p.payment_method, p.payment_status " +
        "FROM orders o " +
        "LEFT JOIN payments p ON p.orders_order_id = o.order_id ";

    public Order create(Order order) throws SQLException {
        String oSql = "INSERT INTO orders (users_user_id, total_amount, status, order_type, delivery_address) VALUES (?,?,?,?,?)";
        String iSql = "INSERT INTO order_items (orders_order_id, products_product_id, quantity, price) VALUES (?,?,?,?)";
        String invSql = "UPDATE inventory SET quantity_available = GREATEST(0, quantity_available - ?) WHERE products_product_id = ?";
        String pSql = "INSERT INTO payments (orders_order_id, payment_method, payment_status) VALUES (?,?,?)";

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = conn.prepareStatement(oSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, order.getUserId());
                    ps.setDouble(2, order.getTotalAmount());
                    ps.setString(3, "PENDING");
                    ps.setString(4, order.getDeliveryType() != null ? order.getDeliveryType() : "DELIVERY");
                    ps.setString(5, order.getDeliveryAddress());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); orderId = keys.getInt(1); }
                }
                order.setId(orderId);

                if (order.getItems() != null && !order.getItems().isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(iSql);
                         PreparedStatement inv = conn.prepareStatement(invSql)) {
                        for (OrderItem item : order.getItems()) {
                            ps.setInt(1, orderId);
                            ps.setInt(2, item.getProductId());
                            ps.setInt(3, item.getQuantity());
                            ps.setDouble(4, item.getUnitPrice());
                            ps.addBatch();
                            inv.setInt(1, item.getQuantity());
                            inv.setInt(2, item.getProductId());
                            inv.addBatch();
                        }
                        ps.executeBatch();
                        inv.executeBatch();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(pSql)) {
                    ps.setInt(1, orderId);
                    ps.setString(2, order.getPaymentMethod() != null ? order.getPaymentMethod() : "CASH");
                    ps.setString(3, "PENDING");
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) { conn.rollback(); throw e; }
        }
        return getById(order.getId());
    }

    public Order getById(int id) throws SQLException {
        String sql = ORDER_SELECT + "WHERE o.order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Order o = mapOrder(rs);
                o.setItems(getItems(id));
                return o;
            }
        }
    }

    public List<Order> getAll() throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = ORDER_SELECT + "ORDER BY o.created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order o = mapOrder(rs);
                o.setItems(getItems(o.getId()));
                list.add(o);
            }
        }
        return list;
    }

    public List<Order> getByUserId(int userId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = ORDER_SELECT + "WHERE o.users_user_id = ? ORDER BY o.created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrder(rs);
                    o.setItems(getItems(o.getId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public boolean updateStatus(int id, String orderStatus, String paymentStatus) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status=? WHERE order_id=?")) {
                    ps.setString(1, orderStatus); ps.setInt(2, id); ps.executeUpdate();
                }
                if (paymentStatus != null) {
                    String check = "SELECT COUNT(*) FROM payments WHERE orders_order_id=?";
                    boolean exists;
                    try (PreparedStatement ps = conn.prepareStatement(check)) {
                        ps.setInt(1, id);
                        try (ResultSet rs = ps.executeQuery()) { rs.next(); exists = rs.getInt(1) > 0; }
                    }
                    if (exists) {
                        try (PreparedStatement ps = conn.prepareStatement("UPDATE payments SET payment_status=? WHERE orders_order_id=?")) {
                            ps.setString(1, paymentStatus); ps.setInt(2, id); ps.executeUpdate();
                        }
                    }
                }
                conn.commit();
                return true;
            } catch (SQLException e) { conn.rollback(); throw e; }
        }
    }

    private List<OrderItem> getItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.order_item_id, oi.orders_order_id, oi.products_product_id, " +
                     "pr.name AS product_name, oi.quantity, oi.price, " +
                     "(oi.quantity * oi.price) AS subtotal " +
                     "FROM order_items oi " +
                     "LEFT JOIN products pr ON pr.product_id = oi.products_product_id " +
                     "WHERE oi.orders_order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("order_item_id"));
                    item.setOrderId(rs.getInt("orders_order_id"));
                    item.setProductId(rs.getInt("products_product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("price"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("order_id"));
        o.setUserId(rs.getInt("users_user_id"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setOrderStatus(rs.getString("status"));
        o.setDeliveryType(rs.getString("order_type"));
        o.setDeliveryAddress(rs.getString("delivery_address"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setCreatedAt(rs.getString("created_at"));
        return o;
    }
}
