package com.iaforge.IAForger.view;

import com.iaforge.IAForger.model.*;

import java.util.Base64;
import javax.swing.*;
import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class JanelaCadastro extends JFrame {
    JTextField nameField, emailField;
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
        String name = nameField.getText();
        String email = emailField.getText();
        String plainPassword = new String(passwordField.getPassword());

        if (name.trim().isEmpty() || email.trim().isEmpty() || plainPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos os campos são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validação de e-mail para permitir apenas Gmail
        String gmailRegex = "^[a-zA-Z0-9._%+-]+@gmail\\.com$";
        Pattern pattern = Pattern.compile(gmailRegex);
        Matcher matcher = pattern.matcher(email);

        if (!matcher.matches()) {
            JOptionPane.showMessageDialog(this, "Por favor, utilize um endereço de e-mail do Gmail.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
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


    public static class GUI extends JFrame {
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
            setDefaultCloseOperation(EXIT_ON_CLOSE);
        }

        private void login() {

            String usernameInput = JOptionPane.showInputDialog(this, "Enter user:",
                    "LOGIN", JOptionPane.PLAIN_MESSAGE);
            if (usernameInput == null || usernameInput.trim().isEmpty()) {
                return; // Usuário cancelou ou não inseriu nada
            }

            JPasswordField passwordField = new JPasswordField();
            int option = JOptionPane.showConfirmDialog(this,
                    passwordField, "Enter password for " + usernameInput + ":",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (option == JOptionPane.OK_OPTION) {
                String plainPasswordInput = new String(passwordField.getPassword());

                UserManagementDAO userDAO = new UserManagementDAOImpl();
                User user = userDAO.getUserByUsername(usernameInput);

                if (user != null) {

                    boolean passwordMatch = PasswordVerification.verifyPassword(
                            plainPasswordInput,
                            user.getHash_password(),
                            user.getSalt_password()
                    );

                    if (passwordMatch) {
                        //verifica o 'role'
                        // JOptionPane.showMessageDialog(this, "Login bem-sucedido!");
                        this.dispose(); // Fecha a janela de login

                        if ("admin".equalsIgnoreCase(user.getRole())) {
                            //administrador
                            SwingUtilities.invokeLater(() -> {
                                AdminUserManagementView adminView = new AdminUserManagementView();
                                adminView.setVisible(true);
                            });
                        } else {
                            // Não é administrador, abrir uma janela de usuário comum
                            // TODO: Substituir pela sua janela de usuário padrão
                            SwingUtilities.invokeLater(() -> {
                                StandartUserView userView = new StandartUserView();
                                userView.setVisible(true);
//                            JOptionPane.showMessageDialog(null, "Bem-vindo, " + user.getUsername() + "! (Área do usuário padrão)");
                            });
                        }
                    } else {
                        // Senha incorreta
                        JOptionPane.showMessageDialog(this, "Nome de usuário ou senha incorretos.", "Falha no Login", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    // User não encontrado
                    JOptionPane.showMessageDialog(this, "Nome de usuário ou senha incorretos.", "Falha no Login", JOptionPane.ERROR_MESSAGE);
                }
            }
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
}