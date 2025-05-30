package com.iaforge.IAForger.model;

import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserManagementDAOImpl implements UserManagementDAO {

    private Properties loadDbProperties() throws IOException {
        Properties props = new Properties();
        String propertiesFilePath = "config/db.properties";

        try (InputStream input = new FileInputStream(propertiesFilePath)) {
            props.load(input);
        } catch (IOException ex) {
            System.err.println("Não foi possível carregar " + propertiesFilePath + ". Tentando via classpath...");
            try (InputStream input = getClass().getClassLoader().getResourceAsStream(propertiesFilePath)) {
                if (input == null) {
                    System.err.println("Desculpe, não foi possível encontrar " + propertiesFilePath + " no classpath.");
                    throw new IOException("Arquivo " + propertiesFilePath + " não encontrado.");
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
    public boolean addUser(User user) {
        String sql = "INSERT INTO User (username, hash_password, salt_password, email, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getHash_password());
            stmt.setString(3, user.getSalt_password());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getRole());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao adicionar usuário: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, email, role, hash_password, salt_password FROM User";
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setHash_password(rs.getString("hash_password"));
                user.setSalt_password(rs.getString("salt_password"));
                users.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários: " + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public User getUserById(Long id) {
        String sql = "SELECT id, username, email, role, hash_password, salt_password FROM User WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setHash_password(rs.getString("hash_password"));
                    user.setSalt_password(rs.getString("salt_password"));
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário por ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public User getUserByUsername(String username) {
        String sql = "SELECT id, username, email, role, hash_password, salt_password FROM User WHERE username = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setHash_password(rs.getString("hash_password"));
                    user.setSalt_password(rs.getString("salt_password"));
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário por username: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }


    @Override
    public boolean updateUser(User user) {
        String sql = "UPDATE User SET username = ?, email = ?, role = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getRole());
            stmt.setLong(4, user.getId());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar usuário: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteUser(Long id) {
        String sql = "DELETE FROM User WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar usuário: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateUserRole(Long id, String newRole) {
        String sql = "UPDATE User SET role = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newRole);
            stmt.setLong(2, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar role do usuário: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean resetUserPassword(Long id, String newHashedPassword, String newSalt) {
        String sql = "UPDATE User SET hash_password = ?, salt_password = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newHashedPassword);
            stmt.setString(2, newSalt);
            stmt.setLong(3, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao resetar senha do usuário: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}