package com.iaforge.IAForger.model;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ProductManagementDAOImpl implements ProductManagementDAO {

    private Properties loadDbProperties() throws IOException {
        Properties props = new Properties();
        String propertiesFilePath = "config/db.properties";

        try (InputStream input = new FileInputStream(propertiesFilePath)) {
            props.load(input);
        } catch (IOException ex) {
            System.err.println("Não foi possível carregar " + propertiesFilePath + " do sistema de arquivos. Tentando via classpath...");
            try (InputStream input = getClass().getClassLoader().getResourceAsStream(propertiesFilePath)) {
                if (input == null) {
                    System.err.println("Desculpe, não foi possível encontrar " + propertiesFilePath + " no classpath.");
                    throw new IOException("Arquivo " + propertiesFilePath + " não encontrado no classpath nem no sistema de arquivos.");
                }
                props.load(input);
            }
        }
        return props;
    }

    private Connection conectar() throws SQLException {
        try {
            Properties props = loadDbProperties();
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.username");
            String password = props.getProperty("db.password");

            if (url == null || user == null || password == null) {
                throw new SQLException("Credenciais do banco de dados não encontradas ou incompletas no arquivo db.properties.");
            }
            return DriverManager.getConnection(url, user, password);

        } catch (IOException e) {
            System.err.println("Erro ao carregar as configurações do banco de dados: " + e.getMessage());
            throw new SQLException("Não foi possível carregar as configurações do banco: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean addProduct(ProductGeneral product) {
        String sql = "INSERT INTO product (price, name, description, category) VALUES (?, ?, ?, ?)";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, product.getPrice());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getDescription());
            stmt.setString(4, product.getCategory());
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        product.setId(generatedKeys.getLong(1));
                    }
                }
            }
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao adicionar produto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<ProductGeneral> getAllProducts() {
        List<ProductGeneral> products = new ArrayList<>();
        String sql = "SELECT id, price, name, description, category FROM product";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ProductGeneral product = new ProductGeneral();
                product.setId(rs.getLong("id"));
                product.setPrice(rs.getLong("price"));
                product.setName(rs.getString("name"));
                product.setDescription(rs.getString("description"));
                product.setCategory(rs.getString("category"));
                products.add(product);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar produtos: " + e.getMessage());
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public ProductGeneral getProductById(Long id) {
        String sql = "SELECT id, price, name, description, category FROM product WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ProductGeneral product = new ProductGeneral();
                    product.setId(rs.getLong("id"));
                    product.setPrice(rs.getLong("price"));
                    product.setName(rs.getString("name"));
                    product.setDescription(rs.getString("description"));
                    product.setCategory(rs.getString("category"));
                    return product;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar produto por ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public ProductGeneral getProductByName(String name) {
        String sql = "SELECT id, price, name, description, category FROM product WHERE name = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ProductGeneral product = new ProductGeneral();
                    product.setId(rs.getLong("id"));
                    product.setPrice(rs.getLong("price"));
                    product.setName(rs.getString("name"));
                    product.setDescription(rs.getString("description"));
                    product.setCategory(rs.getString("category"));
                    return product;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar produto por nome: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean updateProduct(ProductGeneral product) {
        String sql = "UPDATE product SET price = ?, name = ?, description = ?, category = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, product.getPrice());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getDescription());
            stmt.setString(4, product.getCategory());
            stmt.setLong(5, product.getId());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar produto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteProduct(Long id) {
        String sql = "DELETE FROM product WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar produto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateProductCategory(Long id, String newCategory) {
        String sql = "UPDATE product SET category = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newCategory);
            stmt.setLong(2, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar categoria do produto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}