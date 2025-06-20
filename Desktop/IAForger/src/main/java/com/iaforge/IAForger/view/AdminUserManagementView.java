package com.iaforge.IAForger.view;

import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.model.UserManagementDAO;
import com.iaforge.IAForger.model.UserManagementDAOImpl;
import com.iaforge.IAForger.model.PasswordUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Base64;
import java.util.List;

public class AdminUserManagementView extends JFrame {

    private UserManagementDAO userDAO;
    private DefaultTableModel tableModel;
    private JTable userTable;

    private JTextField idField;
    private JTextField usernameField;
    private JTextField emailField;
    private JComboBox<String> roleComboBox;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton resetPasswordButton;// Novo botão
    private JButton productButton;

    public AdminUserManagementView() {
        userDAO = new UserManagementDAOImpl(); // Instancia o DAO

        setTitle("Gerenciamento de Usuários (Admin)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Fecha apenas esta janela
        setSize(1000, 600);
        setLocationRelativeTo(null);

        initComponents();
        loadUsersIntoTable();
    }

    private void initComponents() {
        // ----- Tabela ----- //
        String[] columnNames = {"ID", "Username", "Email", "Role"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); //seleciona apenas uma linha

        // Listener para preencher campos ao clicar em uma linha da tabela
        userTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int selectedRow = userTable.getSelectedRow();
                    if (selectedRow != -1) {
                        populateFieldsFromSelectedRow(selectedRow);
                    }
                }
            }
        });

        JScrollPane tableScrollPane = new JScrollPane(userTable);

        // ----- Painel de Formulário -----
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        idField = new JTextField(5);
        idField.setEditable(false);
        usernameField = new JTextField(15);
        emailField = new JTextField(15);
        String[] roles = {"Customer", "admin"}; // Adicione os roles que você usa
        roleComboBox = new JComboBox<>(roles);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; formPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; formPanel.add(roleComboBox, gbc);

        // ----- Painel de Botões -----
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addButton = new JButton("Adicionar Usuário");
        updateButton = new JButton("Atualizar Selecionado");
        deleteButton = new JButton("Excluir Selecionado");
        clearButton = new JButton("Limpar Campos");
        resetPasswordButton = new JButton("Resetar Senha do Selecionado");
        productButton = new JButton("Tabela de Produtos");

        productButton.addActionListener(e -> productTable());
        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());
        clearButton.addActionListener(e -> clearFields());
        resetPasswordButton.addActionListener(e -> resetPassword());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(resetPasswordButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(productButton);

        // ----- Layout Principal -----
        setLayout(new BorderLayout(10, 10));
        add(tableScrollPane, BorderLayout.CENTER);
        add(formPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateFieldsFromSelectedRow(int selectedRow) {
        Long id = (Long) tableModel.getValueAt(selectedRow, 0);
        // Buscar o usuário completo do DAO para ter todos os dados,
        // embora a tabela já tenha a maioria do que precisamos para os campos.
         User user = userDAO.getUserById(id); // Opcional, se precisar de mais dados que não estão na tabela

        idField.setText(String.valueOf(id));
        usernameField.setText((String) tableModel.getValueAt(selectedRow, 1));
        emailField.setText((String) tableModel.getValueAt(selectedRow, 2));
        roleComboBox.setSelectedItem((String) tableModel.getValueAt(selectedRow, 3));
    }

    private void loadUsersIntoTable() {
        // Limpa a tabela
        tableModel.setRowCount(0);
        List<User> users = userDAO.getAllUsers();
        for (User user : users) {
            tableModel.addRow(new Object[]{
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole()
            });
        }
    }

    private void addUser() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();

        if (username.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username e Email são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Solicitar senha para novo usuário
        JPasswordField passwordField = new JPasswordField();
        int option = JOptionPane.showConfirmDialog(this, passwordField, "Definir senha para " + username, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return; // Usuário cancelou
        }
        String plainPassword = new String(passwordField.getPassword());
        if (plainPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A senha não pode estar vazia.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            byte[] saltBytes = PasswordUtils.generateSalt();
            String saltString = Base64.getEncoder().encodeToString(saltBytes);
            String hashedPassword = PasswordUtils.hashPassword(plainPassword, saltBytes);

            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setRole(role);
            newUser.setHash_password(hashedPassword);
            newUser.setSalt_password(saltString);

            if (userDAO.addUser(newUser)) {
                JOptionPane.showMessageDialog(this, "Usuário adicionado com sucesso!");
                loadUsersIntoTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Falha ao adicionar usuário.", "Erro no Banco", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao processar senha: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateUser() {
        String idStr = idField.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário da tabela para atualizar.", "Nenhum Usuário Selecionado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = Long.parseLong(idStr);
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();

        if (username.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username e Email são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User userToUpdate = new User();
        userToUpdate.setId(id);
        userToUpdate.setUsername(username);
        userToUpdate.setEmail(email);
        userToUpdate.setRole(role);
        // A senha não é atualizada aqui. Use o botão "Resetar Senha".

        if (userDAO.updateUser(userToUpdate)) {
            JOptionPane.showMessageDialog(this, "Usuário atualizado com sucesso!");
            loadUsersIntoTable();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Falha ao atualizar usuário.", "Erro no Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteUser() {
        String idStr = idField.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário da tabela para excluir.", "Nenhum Usuário Selecionado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir o usuário ID: " + idStr + "?",
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmation == JOptionPane.YES_OPTION) {
            Long id = Long.parseLong(idStr);
            if (userDAO.deleteUser(id)) {
                JOptionPane.showMessageDialog(this, "Usuário excluído com sucesso!");
                loadUsersIntoTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Falha ao excluir usuário.", "Erro no Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void productTable() {

        this.dispose();

        SwingUtilities.invokeLater(() -> {
            AdminProductManagementView adminProductView = new AdminProductManagementView();
            adminProductView.setVisible(true);
        });
    }

    private void resetPassword() {
        String idStr = idField.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário da tabela para resetar a senha.", "Nenhum Usuário Selecionado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Long id = Long.parseLong(idStr);
        String username = usernameField.getText(); // mostrar na mensagem

        JPasswordField passwordField = new JPasswordField();
        int option = JOptionPane.showConfirmDialog(this, passwordField, "Definir NOVA senha para " + username, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return; // Usuário cancelou
        }
        String plainPassword = new String(passwordField.getPassword());
        if (plainPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A nova senha não pode estar vazia.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            byte[] saltBytes = PasswordUtils.generateSalt();
            String saltString = Base64.getEncoder().encodeToString(saltBytes);
            String hashedPassword = PasswordUtils.hashPassword(plainPassword, saltBytes);

            if (userDAO.resetUserPassword(id, hashedPassword, saltString)) {
                JOptionPane.showMessageDialog(this, "Senha do usuário " + username + " resetada com sucesso!");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Falha ao resetar a senha.", "Erro no Banco", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao processar nova senha: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void clearFields() {
        idField.setText("");
        usernameField.setText("");
        emailField.setText("");
        roleComboBox.setSelectedIndex(0);
        userTable.clearSelection();
    }

    public static void main(String[] args) {
        // rodar a GUI na Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            AdminUserManagementView adminView = new AdminUserManagementView();
            adminView.setVisible(true);
        });
    }
}