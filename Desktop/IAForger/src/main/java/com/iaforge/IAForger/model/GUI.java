package com.iaforge.IAForger.model;

import java.util.Base64;
import javax.swing.*;
import java.awt.*;

class JanelaCadastro extends JFrame {
    JTextField nameField, roleField, emailField;
    JPasswordField passwordField;

    public JanelaCadastro() {
        super("Sign In Form");

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10)); // GridLayout mais flexível
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField(20);
        formPanel.add(nameField);

        formPanel.add(new JLabel("Role:"));
        roleField = new JTextField(20);
        formPanel.add(roleField);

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
            this.dispose(); // Fecha janela de cadastro
            //reabrir a janela GUI principal:
            new GUI().setVisible(true);
        });

        saveBtn.addActionListener(e -> saveUserData());

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        // setVisible(true);
    }

    private void saveUserData() {
        UserDAO newUSer = new UserDAO();

        String name = nameField.getText();
        String role = roleField.getText();
        String email = emailField.getText();
        String plainPassword = new String(passwordField.getPassword());

        if (name.trim().isEmpty() || role.trim().isEmpty() || email.trim().isEmpty() || plainPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos os campos são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = new User();
            user.setUser(name, email, role);

            byte[] saltBytes = PasswordUtils.generateSalt();
            String saltString = Base64.getEncoder().encodeToString(saltBytes);
            String hashedPassword = PasswordUtils.hashPassword(plainPassword, saltBytes);

            user.setSalt_password(saltString);
            user.setHash_password(hashedPassword);

            UserDAO newUSerDAO = new UserDAO();
            newUSerDAO.add(user);

            JOptionPane.showMessageDialog(this, "Usuário cadastrado com sucesso!");
            nameField.setText("");
            roleField.setText("");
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
    JPanel p = new JPanel(new BorderLayout());
    JButton b1 = new JButton("YES");
    JButton b2 = new JButton("NO");
    JLabel txt = new JLabel("Já possui uma conta?");

    public GUI() {
        super("Sign up / Login");

        p.add(txt, BorderLayout.NORTH);
        p.add(b2, BorderLayout.WEST);
        p.add(b1, BorderLayout.EAST);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(p);

        b1.addActionListener(e -> login()); // YES -> Login
        b2.addActionListener(e -> openSignInWindow()); // NO -> Sign In

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE); // Fecha a aplicação se esta janela for fechada
        // setVisible(true); // Será definido no main
    }

    private void login() {

        String user = JOptionPane.showInputDialog(this, "Enter user:",
                "LOGIN", JOptionPane.PLAIN_MESSAGE);
        if (user == null || user.trim().isEmpty()) {
            return; // Usuário cancelou ou não inseriu nada
        }

        JPasswordField passwordField = new JPasswordField();
        int option = JOptionPane.showConfirmDialog(this,
                passwordField, "Enter password for " + user + ":",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {

            String password = new String(passwordField.getPassword());
        //--------------------------------------------------------------------------//
            PasswordVerification pv = new PasswordVerification(); // Você chamou de usernameModel, mantive pv para clareza
            pv.setUsername(user); // Define o nome de usuário para buscar no banco

            String[] storedCredentials = pv.getStoredPassword(); // Busca [hash, salt] do banco

            if (storedCredentials != null) {
                // storedCredentials[0] é o hash_password
                // storedCredentials[1] é o salt_password
                boolean isLoginSuccessful = PasswordVerification.verifyPassword(
                        password,             // Senha que o usuário digitou
                        storedCredentials[0], // Hash armazenado no banco
                        storedCredentials[1]  // Salt armazenado no banco
                );

                if (isLoginSuccessful) {
                    JOptionPane.showMessageDialog(this, "Login bem-sucedido!");
                    // Aqui você pode fechar a janela de login e abrir a próxima janela da aplicação
                    // this.dispose();
                    // new JanelaPrincipalApp().setVisible(true); // Exemplo
                } else {
                    JOptionPane.showMessageDialog(this, "Nome de usuário ou senha incorretos.", "Falha no Login", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                // Usuário não encontrado no banco (getStoredPassword retornou null)
                JOptionPane.showMessageDialog(this, "Nome de usuário ou senha incorretos.", "Falha no Login", JOptionPane.ERROR_MESSAGE);
            }// TODO: Adicionar lógica de autenticação real

        //--------------------------------------------------------------------------//
            System.out.println("User: " + user + ", Pass: " + password);
            JOptionPane.showMessageDialog(this, "Login attempt (simulated).");
            // Se o login for bem-sucedido, você pode fechar esta janela (dispose())
            // e abrir uma janela de dashboard, por exemplo.
            // this.dispose();
            // new DashboardWindow().setVisible(true);
        }
        // Se você usou setVisible(false) no início, reexiba a janela aqui
        // setVisible(true);
    }

    private void openSignInWindow() {
        JanelaCadastro signInFrame = new JanelaCadastro();
        signInFrame.setVisible(true);

        this.dispose();
    }

    public static void main(String[] args) {
        // rodar a GUI na Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new GUI().setVisible(true);
            }
        });
    }
}