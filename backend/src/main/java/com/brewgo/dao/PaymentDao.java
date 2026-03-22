package com.brewgo.dao;

import com.brewgo.model.Payment;
import com.brewgo.util.DatabaseUtil;

import java.sql.*;

public class PaymentDao {

    public Payment getByOrderId(int orderId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE orders_order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean updateStatus(int orderId, String status) throws SQLException {
        String sql = status.equals("PAID")
            ? "UPDATE payments SET payment_status=?, paid_at=NOW() WHERE orders_order_id=?"
            : "UPDATE payments SET payment_status=? WHERE orders_order_id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Set payment_status=PAID and store the PayHere payment ID returned in the notification. */
    public boolean updateStatusWithPayhereId(int orderId, String status, String payherePaymentId)
            throws SQLException {
        String sql = "UPDATE payments SET payment_status=?, payhere_payment_id=?, paid_at=NOW() " +
                     "WHERE orders_order_id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, payherePaymentId);
            ps.setInt(3, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    private Payment map(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("payment_id"));
        p.setOrderId(rs.getInt("orders_order_id"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setPaymentStatus(rs.getString("payment_status"));
        p.setPayherePaymentId(rs.getString("payhere_payment_id"));
        p.setPaidAt(rs.getString("paid_at"));
        return p;
    }
}
