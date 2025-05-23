package com.iaforge.IAForger.model;

import javax.swing.*;
import java.awt.*;

class JanelaCadastro extends JFrame {
    JTextField nameField, roleField, emailField;
    JPasswordField passwordField;

    public JanelaCadastro() {
        super("Sign In Form");
//        AddUser newUSer = new AddUser();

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
            this.dispose(); // Fecha apenas esta janela de cadastro
            //reabrir a janela GUI principal:
            new GUI().setVisible(true);
        });

        saveBtn.addActionListener(e -> saveUserData());

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        // setVisible(true); // A visibilidade será controlada por quem chama
    }

    private void saveUserData() {
        AddUser newUSer = new AddUser();

        String name = nameField.getText();
        String role = roleField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = new User(name, email, role, password);
            newUSer.add(user);
            JOptionPane.showMessageDialog(this, "Funciona!");
            nameField.setText("");
            roleField.setText("");
            emailField.setText("");
            passwordField.setText("");
        }catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Salário inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}

public class GUI extends JFrame {
    JPanel p = new JPanel(new BorderLayout());
    JButton b1 = new JButton("YES"); // Login
    JButton b2 = new JButton("NO");  // Sign In
    JLabel txt = new JLabel("Já possui uma conta?");

    public GUI() {
        super("Sign up / Login"); // Título mais claro

        p.add(txt, BorderLayout.NORTH);
        p.add(b2, BorderLayout.WEST); // Botão "NO" (Sign In)
        p.add(b1, BorderLayout.EAST); // Botão "YES" (Login)
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(p);

        b1.addActionListener(e -> login()); // YES -> Login
        b2.addActionListener(e -> openSignInWindow()); // NO -> Sign In (abrir nova janela)

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE); // Fecha a aplicação se esta janela for fechada
        // setVisible(true); // Será definido no main
    }

    private void login() {
        // Esconde a janela atual temporariamente para os diálogos
        // setVisible(false); // Opcional, JOptionPane é modal e bloqueará esta janela

        String user = JOptionPane.showInputDialog(this, "Enter user:",
                "LOGIN", JOptionPane.PLAIN_MESSAGE);
        if (user == null || user.trim().isEmpty()) {
            // setVisible(true); // Reexibe se escondeu
            return; // Usuário cancelou ou não inseriu nada
        }

        JPasswordField passwordField = new JPasswordField();
        int option = JOptionPane.showConfirmDialog(this,
                passwordField, "Enter password for " + user + ":",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String password = new String(passwordField.getPassword());
            // TODO: Adicionar lógica de autenticação real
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
        // 1. Cria a nova janela de cadastro
        JanelaCadastro signInFrame = new JanelaCadastro();
        signInFrame.setVisible(true);

        // 2. Fecha a janela atual (GUI)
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