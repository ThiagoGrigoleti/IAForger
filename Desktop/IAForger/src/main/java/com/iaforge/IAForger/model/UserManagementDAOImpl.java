package com.iaforge.IAForger.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserManagementDAOImpl implements UserManagementDAO {
    private final String URL = "jdbc:mysql://localhost:3306/aiforgerdb";
    private final String DB_USER = "root"; // Renomeado para evitar conflito com a classe User
    private final String DB_PASSWORD = "PvvF*737106";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
    }

    @Override
    public boolean addUser(User user) {
        // Este método é baseado no seu UserDAO.java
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
        String sql = "SELECT id, username, email, role, hash_password, salt_password FROM User"; // Adicionei hash e salt se precisar deles na listagem por algum motivo (geralmente não para display)
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setHash_password(rs.getString("hash_password")); // Opcional carregar aqui
                user.setSalt_password(rs.getString("salt_password")); // Opcional carregar aqui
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
        // IMPORTANTE: Decida se o admin pode alterar a senha diretamente ou se deve haver um "reset".
        // Este exemplo atualiza username, email e role. A senha/hash/salt não são alterados aqui.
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