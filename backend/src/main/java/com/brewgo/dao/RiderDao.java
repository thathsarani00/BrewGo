package com.brewgo.dao;

import com.brewgo.model.Rider;
import com.brewgo.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RiderDao {

    public List<Rider> getAll() throws SQLException {
        List<Rider> list = new ArrayList<>();
        String sql = "SELECT * FROM riders ORDER BY rider_id";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Rider getById(int id) throws SQLException {
        String sql = "SELECT * FROM riders WHERE rider_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Rider create(Rider r) throws SQLException {
        String sql = "INSERT INTO riders (rider_name, current_status, vehicle_number, phone, users_user_id) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getRiderName());
            ps.setString(2, r.getCurrentStatus() != null ? r.getCurrentStatus() : "AVAILABLE");
            ps.setString(3, r.getVehicleNumber());
            ps.setString(4, r.getPhone());
            if (r.getUserId() > 0) {
                ps.setInt(5, r.getUserId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next(); return getById(keys.getInt(1));
            }
        }
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE riders SET current_status=? WHERE rider_id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(int id, Rider r) throws SQLException {
        String sql = "UPDATE riders SET rider_name=?, phone=?, vehicle_number=? WHERE rider_id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getRiderName());
            ps.setString(2, r.getPhone());
            ps.setString(3, r.getVehicleNumber());
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        // Delete any delivery assignments first, then the rider
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM delivery WHERE riders_rider_id = ?")) {
                    ps.setInt(1, id); ps.executeUpdate();
                }
                boolean deleted;
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM riders WHERE rider_id = ?")) {
                    ps.setInt(1, id); deleted = ps.executeUpdate() > 0;
                }
                conn.commit();
                return deleted;
            } catch (SQLException e) { conn.rollback(); throw e; }
        }
    }

    private Rider map(ResultSet rs) throws SQLException {
        Rider r = new Rider();
        r.setId(rs.getInt("rider_id"));
        r.setRiderName(rs.getString("rider_name"));
        r.setCurrentStatus(rs.getString("current_status"));
        r.setVehicleNumber(rs.getString("vehicle_number"));
        r.setPhone(rs.getString("phone"));
        r.setUserId(rs.getInt("users_user_id"));
        return r;
    }
}
