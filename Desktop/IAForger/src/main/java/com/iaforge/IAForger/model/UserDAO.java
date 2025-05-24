package com.iaforge.IAForger.model;

import javax.swing.*;
import java.sql.*;

public class UserDAO extends JFrame {
    private final String URL = "jdbc:mysql://localhost:3306/aiforgerdb";
    private final String DBuser = "root";
    private final String DBpassword = "PvvF*737106";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, DBuser, DBpassword);
    }

    public void add(User f) {

        String sql = "INSERT INTO User (username, hash_password, salt_password, email, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, f.getUsername());
            stmt.setString(2, f.getHash_password());
            stmt.setString(3, f.getSalt_password());
            stmt.setString(4, f.getEmail());
            stmt.setString(5, f.getRole());
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao adicionar: " + e.getMessage());
        }
    }

//    public String userCheck() {
//        String sql = "SELECT password FROM user";
//        String user, temp = "";
//
//        try (Connection conn = conectar(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
//            temp = rs.getString("username");
//
//        } catch (SQLException e) {
//            System.out.println("Erro ao listar: " + e.getMessage());
//        }
//        user = temp;
//        System.out.println("user");
//        return null;
//
//
//    }
//    public static void main (String[] args) {
//        UserDAO p = new UserDAO();
//    }
}
