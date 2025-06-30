package com.iaforge.IAForger.model;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class OrderDAOImpl implements OrderDAO {

    private Properties loadDbProperties() throws IOException {
        Properties props = new Properties();
        String propertiesFilePath = "config/db.properties"; // Caminho para db.properties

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
    public Long addOrder(Order order) {
        String sql = "INSERT INTO orders (user_id, order_date, total_amount) VALUES (?, ?, ?)";
        Long generatedId = null;
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, order.getUser().getId());
            stmt.setTimestamp(2, Timestamp.valueOf(order.getOrderDate()));
            stmt.setBigDecimal(3, order.getTotalAmount());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getLong(1);
                        order.setId(generatedId); // Define o ID gerado no objeto Order
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao adicionar pedido: " + e.getMessage());
            e.printStackTrace();
        }
        return generatedId;
    }

    @Override
    public Order getOrderById(Long id) {
        String sql = "SELECT o.id, o.user_id, o.order_date, o.total_amount," +
                "u.username, u.email, u.role, u.hash_password, u.salt_password " + // Inclui campos do usuário
                "FROM orders o JOIN user u ON o.user_id = u.id WHERE o.id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getLong("id"));
                    order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));

                    // Popular o objeto User associado
                    User user = new User();
                    user.setId(rs.getLong("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setHash_password(rs.getString("hash_password"));
                    user.setSalt_password(rs.getString("salt_password"));
                    order.setUser(user);
                    return order;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar pedido por ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.id, o.user_id, o.order_date, o.total_amount, " +
                "u.username, u.email, u.role, u.hash_password, u.salt_password " +
                "FROM orders o JOIN user u ON o.user_id = u.id WHERE o.user_id = ? ORDER BY o.order_date DESC";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getLong("id"));
                    order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));

                    // Popular o objeto User associado
                    User user = new User();
                    user.setId(rs.getLong("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setHash_password(rs.getString("hash_password"));
                    user.setSalt_password(rs.getString("salt_password"));
                    order.setUser(user);

                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar pedidos por ID de usuário: " + e.getMessage());
            e.printStackTrace();
        }
        return orders;
    }

    @Override
    public boolean updateTotalAmount(Long orderId, BigDecimal newTotalAmount) {
        String sql = "UPDATE orders SET total_amount = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, newTotalAmount);
            stmt.setLong(2, orderId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar valor total do pedido: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}