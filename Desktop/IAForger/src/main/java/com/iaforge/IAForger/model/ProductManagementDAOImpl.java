package com.iaforge.IAForger.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductManagementDAOImpl implements ProductManagementDAO{
    private final String URL = "jdbc:mysql://localhost:3306/aiforgerdb";
    private final String DB_USER = "root"; // Renomeado para evitar conflito com a classe "User"
    private final String DB_PASSWORD = "PvvF*737106";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
    }

    public boolean addProduct(ProductGeneral product){
        String sql = "INSERT INTO User (price, name, description, category) VALUES (?, ?, ?, ?)";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, product.getPrice());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getDescription());
            stmt.setString(4, product.getCategory());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao adicionar produto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<ProductGeneral> getAllProducts() {
        List<ProductGeneral> Products = new ArrayList<>();
        String sql = "SELECT id, price, name, description, category FROM product";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ProductGeneral PRODUCT = new ProductGeneral();
                PRODUCT.setId(rs.getLong("id"));
                PRODUCT.setPrice(rs.getLong("price"));
                PRODUCT.setName(rs.getString("name"));
                PRODUCT.setDescription(rs.getString("description"));
                PRODUCT.setCategory(rs.getString("category"));
                Products.add(PRODUCT);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar produtos: " + e.getMessage());
            e.printStackTrace();
        }

        return Products;
    }

    public ProductGeneral getProductById(Long id) {
        String sql = "SELECT id, price, name, description, category FROM product";

        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ProductGeneral PRODUCT = new ProductGeneral();
                    PRODUCT.setId(rs.getLong("id"));
                    PRODUCT.setPrice(rs.getLong("price"));
                    PRODUCT.setName(rs.getString("name"));
                    PRODUCT.setDescription(rs.getString("description"));
                    PRODUCT.setCategory(rs.getString("category"));
                    return PRODUCT;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar produto por ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public ProductGeneral getProductByName(String name) {
        String sql = "SELECT id, price, name, description, category FROM product";

        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ProductGeneral PRODUCT = new ProductGeneral();
                    PRODUCT.setId(rs.getLong("id"));
                    PRODUCT.setPrice(rs.getLong("price"));
                    PRODUCT.setName(rs.getString("name"));
                    PRODUCT.setDescription(rs.getString("description"));
                    PRODUCT.setCategory(rs.getString("category"));
                    return PRODUCT;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar produto por ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateProduct(ProductGeneral product) {
        String sql = "UPDATE product SET price = ?, name = ?, description = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, product.getPrice());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getDescription());
            stmt.setLong(4, product.getId());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar produto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
