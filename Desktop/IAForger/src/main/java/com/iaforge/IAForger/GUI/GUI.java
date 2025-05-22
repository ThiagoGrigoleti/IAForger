package com.iaforge.IAForger.GUI;

import org.springframework.boot.ExitCodeEvent;

import javax.swing.*;
import java.awt.*;

public class GUI extends JFrame{
    JPanel p = new JPanel(new BorderLayout());
    JButton b1 = new JButton("YES");
    JButton b2 = new JButton("NO");
    JLabel txt = new JLabel("Já possui uma conta?");


    GUI(){
        super("Sign up");

        add(p);
        p.add(txt, BorderLayout.NORTH);
        p.add(b2, BorderLayout.WEST);
        p.add(b1, BorderLayout.EAST);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        b1.addActionListener(e -> login());
        b2.addActionListener(e -> signIn());

        pack();
        setLocationRelativeTo(null); // centralize
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void login() {
        setVisible(false);
        JPasswordField jp = new JPasswordField();
        JOptionPane.showInputDialog(null, "Enter user: ", "LOGIN", JOptionPane.INFORMATION_MESSAGE);
        int x =  JOptionPane.showConfirmDialog(null, jp,"Enter password: ", JOptionPane.OK_CANCEL_OPTION);
        setVisible(true);
    }

    private void signIn() {
        JTextField name, role, password;
        // Layout
        setLayout(new BorderLayout());

        // Painel de formulário
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Nome:"));
        name = new JTextField();
        formPanel.add(name);

        formPanel.add(new JLabel("Cargo:"));
        role = new JTextField();
        formPanel.add(role);

        formPanel.add(new JLabel("Salário:"));
        password = new JTextField();
        formPanel.add(password);

        JButton cadastrarBtn = new JButton("Cadastrar");
        formPanel.add(cadastrarBtn);

        JButton listarBtn = new JButton("Listar Funcionários");
        formPanel.add(listarBtn);

        add(formPanel, BorderLayout.NORTH);

        JPanel sul = new JPanel(new GridLayout(1,4));
        JButton editar = new JButton("Editar Nome");
        JButton editar2 = new JButton("Editar Cargo");
        JButton editar3 = new JButton("Editar Salário");
        JButton ok = new JButton("Fechar");
        sul.add(editar);
        sul.add(editar2);
        sul.add(editar3);
        sul.add(ok);
        sul.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(sul, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null); // centralizar
        setVisible(true);
    }

    public static void main (String[] args){
        new GUI();

//        JPasswordField jp = new JPasswordField();
//         JOptionPane.showInputDialog(null, "Enter user: ", "LOGIN", JOptionPane.INFORMATION_MESSAGE);
//       int x =  JOptionPane.showConfirmDialog(null, jp,"Enter password: ", JOptionPane.OK_CANCEL_OPTION);

    }
}
