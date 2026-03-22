package com.brewgo.dao;

import com.brewgo.model.TrackingLocation;
import com.brewgo.util.DatabaseUtil;

import java.sql.*;

public class TrackingDao {

    public TrackingLocation getByOrderId(int orderId) throws SQLException {
        String sql = "SELECT d.*, r.phone AS rider_phone, r.vehicle_number "
                   + "FROM delivery d "
                   + "LEFT JOIN riders r ON d.riders_rider_id = r.rider_id "
                   + "WHERE d.orders_order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public TrackingLocation create(TrackingLocation d) throws SQLException {
        String sql = "INSERT INTO delivery (orders_order_id, riders_rider_id, rider_name, latitude, longitude, delivery_status) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getOrderId());
            ps.setInt(2, d.getRiderId());
            ps.setString(3, d.getRiderName());
            ps.setDouble(4, d.getLatitude());
            ps.setDouble(5, d.getLongitude());
            ps.setString(6, d.getDeliveryStatus() != null ? d.getDeliveryStatus() : "ASSIGNED");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next(); d.setId(keys.getInt(1));
            }
        }
        return d;
    }

    public boolean updateLocation(int orderId, double lat, double lng, String status) throws SQLException {
        String sql = "UPDATE delivery SET latitude=?, longitude=?, delivery_status=? WHERE orders_order_id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, lat);
            ps.setDouble(2, lng);
            ps.setString(3, status);
            ps.setInt(4, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    private TrackingLocation map(ResultSet rs) throws SQLException {
        TrackingLocation d = new TrackingLocation();
        d.setId(rs.getInt("delivery_id"));
        d.setOrderId(rs.getInt("orders_order_id"));
        d.setRiderId(rs.getInt("riders_rider_id"));
        d.setRiderName(rs.getString("rider_name"));
        d.setLatitude(rs.getDouble("latitude"));
        d.setLongitude(rs.getDouble("longitude"));
        d.setDeliveryStatus(rs.getString("delivery_status"));
        try { d.setRiderPhone(rs.getString("rider_phone")); } catch (SQLException ignored) {}
        try { d.setVehicleNumber(rs.getString("vehicle_number")); } catch (SQLException ignored) {}
        return d;
    }
}
