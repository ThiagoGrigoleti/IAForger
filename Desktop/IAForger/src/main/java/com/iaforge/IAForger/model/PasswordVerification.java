package com.iaforge.IAForger.model;

import java.sql.*;
import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordVerification {
    private final String URL = "jdbc:mysql://localhost:3306/aiforgerdb";
    private final String DBuser = "root";
    private final String DBpassword = "PvvF*737106";
    private String username = " ";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, DBuser, DBpassword);
    }

    public void setUsername(String username){
        this.username = username;
    }

    public String[] getStoredPassword() {
        String[] storedCredentials = null;

        if (username == null || username.trim().isEmpty()) {
            System.out.println("Nome de usuário não pode ser vazio.");
            return null;
        }

        String sql = "SELECT hash_password, salt_password FROM user WHERE username = ?";
        try (Connection conn = conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    String storedHash = rs.getString("hash_password");
                    String storedSalt = rs.getString("salt_password");

                    if (storedHash != null && storedSalt != null) {
                        storedCredentials = new String[]{storedHash, storedSalt};
                    } else {
                        System.out.println("Usuário encontrado, mas hash ou salt estão nulos no banco para: " + username);
                    }
                } else {
                    // Nenhum usuário encontrado com esse username
                    System.out.println("Nenhum usuário encontrado com o username: " + username);
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar credenciais: " + e.getMessage());
        }
            return storedCredentials;
        }

    public static boolean verifyPassword(String plainPassword, String storedHash, String storedSaltBase64) {
        if (plainPassword == null || storedHash == null || storedSaltBase64 == null) {
            System.out.println("Parâmetros inválidos para verificação de senha.");
            return false;
        }
        if (PasswordUtils.class == null) { // Apenas uma verificação simples se PasswordUtils está acessível
            System.err.println("Classe PasswordUtils não encontrada ou não carregada.");
            return false;
        }

        try {
            byte[] saltBytes = Base64.getDecoder().decode(storedSaltBase64);
            String hashedSubmittedPassword = PasswordUtils.hashPassword(plainPassword, saltBytes); // Usa a classe PasswordUtils
            return hashedSubmittedPassword.equals(storedHash);
        } catch (IllegalArgumentException e) {
            // Isso pode acontecer se storedSaltBase64 não for um Base64 válido
            System.err.println("Erro ao decodificar o salt: " + e.getMessage());
            return false;
        } catch (Exception e) {
            // Qualquer outra exceção durante o hashing ou comparação
            System.err.println("Erro durante a verificação da senha: " + e.getMessage());
            e.printStackTrace(); // Ajuda a depurar
            return false;
        }
    }
}

