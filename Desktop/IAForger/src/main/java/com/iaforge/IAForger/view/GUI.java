package com.iaforge.IAForger.view;

import com.iaforge.IAForger.model.*;

import java.util.Base64;
import javax.swing.*;
import java.awt.*;

class JanelaCadastro extends JFrame {
    JTextField nameField, roleField, emailField;
    JPasswordField passwordField;

    public JanelaCadastro() {
        super("Sign In Form");

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField(20);
        formPanel.add(nameField);

        formPanel.add(new JLabel("E-mail:"));
        emailField = new JTextField(20);
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton closeBtn = new JButton("Close");

        buttonPanel.add(saveBtn);
        buttonPanel.add(closeBtn);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        closeBtn.addActionListener(e -> {
            this.dispose();
            new GUI().setVisible(true);
        });

        saveBtn.addActionListener(e -> saveUserData());

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void saveUserData() {
        UserDAO newUSer = new UserDAO();

        String name = nameField.getText();
        String email = emailField.getText();
        String plainPassword = new String(passwordField.getPassword());

        if (name.trim().isEmpty() || email.trim().isEmpty() || plainPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos os campos são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = new User();
            user.setUsername(name);
            user.setEmail(email);
            user.setRole("Customer");

            byte[] saltBytes = PasswordUtils.generateSalt();
            String saltString = Base64.getEncoder().encodeToString(saltBytes);
            String hashedPassword = PasswordUtils.hashPassword(plainPassword, saltBytes);

            user.setSalt_password(saltString);
            user.setHash_password(hashedPassword);

            UserManagementDAOImpl newUSerDAO = new UserManagementDAOImpl();
            newUSerDAO.addUser(user);

            JOptionPane.showMessageDialog(this, "Usuário cadastrado com sucesso!");
            nameField.setText("");
            emailField.setText("");
            passwordField.setText("");

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar usuário: " + ex.getMessage(), "Erro Crítico", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}


public class GUI extends JFrame {
    JPanel p = new JPanel(new GridLayout(3, 2, 10, 10));
    JButton b1 = new JButton("Login");
    JButton b2 = new JButton("Cadastrar");
    JLabel txt = new JLabel("Senha:");
    JLabel txt2 = new JLabel("Nome de usuário:");
    JTextField usename = new JTextField();
    JPasswordField pssField = new JPasswordField();

    public GUI() {
        super("Sign up / Login");

        p.add(txt2);
        p.add(usename);
        p.add(txt);
        p.add(pssField);
        p.add(b2);
        p.add(b1);

        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(p);

        b1.addActionListener(e -> login());
        b2.addActionListener(e -> openSignInWindow());

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void login() {
        String usernameInput = usename.getText().trim();
        String plainPasswordInput = new String(pssField.getPassword());

        if (usernameInput.isEmpty() || plainPasswordInput.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome de usuário e senha são obrigatórios.",
                    "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        UserManagementDAO userDAO = new UserManagementDAOImpl();
        User user = userDAO.getUserByUsername(usernameInput);

        if (user != null) {
            boolean passwordMatch = PasswordVerification.verifyPassword(
                    plainPasswordInput,
                    user.getHash_password(),
                    user.getSalt_password()
            );

            if (passwordMatch) {
                this.dispose();

                if ("admin".equalsIgnoreCase(user.getRole())) {
                    SwingUtilities.invokeLater(() -> {
                        AdminUserManagementView adminView = new AdminUserManagementView();
                        adminView.setVisible(true);
                    });
                } else {
                    SwingUtilities.invokeLater(() -> {
                        StandartUserView userView = new StandartUserView(user);
                        userView.setVisible(true);
                    });
                }
            } else {
                JOptionPane.showMessageDialog(this, "Nome de usuário ou senha incorretos.", "Falha no Login", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Usuário não encontrado.", "Falha no Login", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openSignInWindow() {
        JanelaCadastro signInFrame = new JanelaCadastro();
        signInFrame.setVisible(true);

        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new GUI().setVisible(true);
            }
        });
    }
}