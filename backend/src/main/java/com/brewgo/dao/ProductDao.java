package com.brewgo.dao;

import com.brewgo.model.Product;
import com.brewgo.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    private static final String SELECT_BASE =
        "SELECT p.product_id, p.categories_category_id, p.name, p.description, p.price, p.image_url, " +
        "COALESCE(i.quantity_available, 0) AS stock_qty " +
        "FROM products p " +
        "LEFT JOIN inventory i ON i.products_product_id = p.product_id ";

    public List<Product> getAll(Integer categoryId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = SELECT_BASE +
                (categoryId != null ? "WHERE p.categories_category_id = ? " : "") +
                "ORDER BY p.product_id";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (categoryId != null) ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Product getById(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.product_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Product create(Product p) throws SQLException {
        String pSql = "INSERT INTO products (categories_category_id, name, description, price, image_url) VALUES (?,?,?,?,?)";
        String iSql = "INSERT INTO inventory (products_product_id, quantity_available) VALUES (?,?)";
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int productId;
                try (PreparedStatement ps = conn.prepareStatement(pSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, p.getCategoryId());
                    ps.setString(2, p.getName());
                    ps.setString(3, p.getDescription());
                    ps.setDouble(4, p.getPrice());
                    ps.setString(5, p.getImageUrl());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); productId = keys.getInt(1); }
                }
                try (PreparedStatement ps = conn.prepareStatement(iSql)) {
                    ps.setInt(1, productId);
                    ps.setInt(2, p.getStockQty() > 0 ? p.getStockQty() : 99);
                    ps.executeUpdate();
                }
                conn.commit();
                return getById(productId);
            } catch (SQLException e) { conn.rollback(); throw e; }
        }
    }

    public Product update(int id, Product p) throws SQLException {
        String pSql = "UPDATE products SET categories_category_id=?, name=?, description=?, price=?, image_url=? WHERE product_id=?";
        String iSql = "INSERT INTO inventory (products_product_id, quantity_available) VALUES (?,?) " +
                      "ON DUPLICATE KEY UPDATE quantity_available=VALUES(quantity_available)";
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(pSql)) {
                    ps.setInt(1, p.getCategoryId());
                    ps.setString(2, p.getName());
                    ps.setString(3, p.getDescription());
                    ps.setDouble(4, p.getPrice());
                    ps.setString(5, p.getImageUrl());
                    ps.setInt(6, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(iSql)) {
                    ps.setInt(1, id);
                    ps.setInt(2, p.getStockQty());
                    ps.executeUpdate();
                }
                conn.commit();
                return getById(id);
            } catch (SQLException e) { conn.rollback(); throw e; }
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Delete inventory first (FK), then product
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM inventory WHERE products_product_id=?")) {
                    ps.setInt(1, id); ps.executeUpdate();
                }
                boolean deleted;
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE product_id=?")) {
                    ps.setInt(1, id); deleted = ps.executeUpdate() > 0;
                }
                conn.commit();
                return deleted;
            } catch (SQLException e) { conn.rollback(); throw e; }
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("product_id"));
        p.setCategoryId(rs.getInt("categories_category_id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getDouble("price"));
        p.setImageUrl(rs.getString("image_url"));
        p.setStockQty(rs.getInt("stock_qty"));
        p.setAvailable(p.getStockQty() > 0);
        return p;
    }
}
