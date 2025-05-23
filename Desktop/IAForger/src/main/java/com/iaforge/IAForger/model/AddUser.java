package com.iaforge.IAForger.model;

import jakarta.validation.constraints.NotNull;

import javax.swing.*;
import java.sql.*;

public class AddUser extends JFrame {
    private final String URL = "jdbc:mysql://localhost:3306/aiforgerdb";
    private final String DBuser = "root";
    private final String password = "PvvF*737106";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, DBuser, password);
    }

    public void add(User f) {
        String sql = "INSERT INTO User (username, email, password, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, f.getUsername());
            stmt.setString(2, f.getEmail());
            stmt.setString(3, f.getPassword());
            stmt.setString(4, f.getRole());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erro ao adicionar: " + e.getMessage());
        }
    }

    public String userCheck() {
        String sql = "SELECT username FROM user";
        String user, temp = "";

        try (Connection conn = conectar(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            temp = rs.getString("username");

        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        user = temp;
        return user;
    }
}
