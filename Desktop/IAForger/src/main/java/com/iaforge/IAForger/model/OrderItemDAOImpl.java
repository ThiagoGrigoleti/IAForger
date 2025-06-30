package com.iaforge.IAForger.model;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class OrderItemDAOImpl implements OrderItemDAO {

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
    public boolean addOrderItem(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price_at_sale, total_item_price) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, item.getOrder().getId());
            stmt.setLong(2, item.getProduct().getId());
            stmt.setInt(3, item.getQuantity());
            stmt.setBigDecimal(4, item.getUnitPriceAtSale());
            stmt.setBigDecimal(5, item.getTotalItemPrice());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao adicionar item de pedido: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public OrderItem getOrderItemById(Long id) {
        String sql = "SELECT oi.id, oi.order_id, oi.product_id, oi.quantity, oi.unit_price_at_sale, oi.total_item_price, " +
                "p.name AS product_name, p.price AS product_price, p.description AS product_description, p.category AS product_category " +
                "FROM order_items oi JOIN product p ON oi.product_id = p.id WHERE oi.id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getLong("id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPriceAtSale(rs.getBigDecimal("unit_price_at_sale"));
                    item.setTotalItemPrice(rs.getBigDecimal("total_item_price"));

                    // Criar e setar o objeto ProductGeneral
                    ProductGeneral product = new ProductGeneral();
                    product.setId(rs.getLong("product_id"));
                    product.setName(rs.getString("product_name"));
                    product.setPrice(rs.getLong("product_price")); // Cuidado aqui, seu ProductGeneral usa Long para price, mas o DB Decimal
                    product.setDescription(rs.getString("product_description"));
                    product.setCategory(rs.getString("product_category"));
                    item.setProduct(product);

                    // O Order completo (com User) não é carregado aqui para evitar loop infinito.
                    // Se precisar do Order completo, use OrderDAO.getOrderById(item.getOrder().getId())
                    Order orderStub = new Order();
                    orderStub.setId(rs.getLong("order_id"));
                    item.setOrder(orderStub);

                    return item;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar item de pedido por ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<OrderItem> getOrderItemsByOrderId(Long orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.id, oi.order_id, oi.product_id, oi.quantity, oi.unit_price_at_sale, oi.total_item_price, " +
                "p.name AS product_name, p.price AS product_price, p.description AS product_description, p.category AS product_category " +
                "FROM order_items oi JOIN product p ON oi.product_id = p.id WHERE oi.order_id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getLong("id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPriceAtSale(rs.getBigDecimal("unit_price_at_sale"));
                    item.setTotalItemPrice(rs.getBigDecimal("total_item_price"));

                    ProductGeneral product = new ProductGeneral();
                    product.setId(rs.getLong("product_id"));
                    product.setName(rs.getString("product_name"));
                    product.setPrice(rs.getLong("product_price")); // Cuidado aqui, seu ProductGeneral usa Long para price
                    product.setDescription(rs.getString("product_description"));
                    product.setCategory(rs.getString("product_category"));
                    item.setProduct(product);

                    Order orderStub = new Order();
                    orderStub.setId(rs.getLong("order_id"));
                    item.setOrder(orderStub); // Apenas um stub para evitar recursão infinita em DAOs bidirecionais

                    items.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar itens de pedido por ID de pedido: " + e.getMessage());
            e.printStackTrace();
        }
        return items;
    }
}