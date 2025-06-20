package com.iaforge.IAForger.view;

import com.iaforge.IAForger.model.ProductGeneral;
import com.iaforge.IAForger.model.ProductManagementDAO;
import com.iaforge.IAForger.model.ProductManagementDAOImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class AdminProductManagementView extends JFrame {

    private ProductManagementDAO productDAO;
    private DefaultTableModel tableModel;
    private JTable productTable;

    private JTextField idField;
    private JTextField nameField;
    private JTextField priceField; // Usaremos JTextField, mas faremos parsing para Long
    private JTextArea descriptionArea; // Melhor para descrições mais longas
    private JTextField categoryField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton userTableButton;

    public AdminProductManagementView() {
        productDAO = new ProductManagementDAOImpl();

        setTitle("Gerenciamento de Produtos (Admin)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        initComponents();
        loadProductsIntoTable();
    }

    private void initComponents() {
        // ----- Tabela -----
        String[] columnNames = {"ID", "Nome", "Preço", "Categoria", "Descrição"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(250); // Mais espaço para descrição

        productTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int selectedRow = productTable.getSelectedRow();
                    if (selectedRow != -1) {
                        populateFieldsFromSelectedRow(selectedRow);
                    }
                }
            }
        });
        JScrollPane tableScrollPane = new JScrollPane(productTable);

        // ----- Painel de Formulário -----
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Faz os campos preencherem o espaço horizontal

        idField = new JTextField(5);
        idField.setEditable(false);
        nameField = new JTextField(20);
        priceField = new JTextField(10);
        descriptionArea = new JTextArea(3, 20); // 3 linhas de altura
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descriptionScrollPane = new JScrollPane(descriptionArea);
        categoryField = new JTextField(15);

        // Linha 0: ID
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0; formPanel.add(idField, gbc);
        gbc.weightx = 0; // Resetar weightx

        // Linha 1: Nome
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0; formPanel.add(nameField, gbc);
        gbc.weightx = 0;

        // Linha 2: Preço
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Preço:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0; formPanel.add(priceField, gbc);
        gbc.weightx = 0;

        // Linha 3: Categoria
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Categoria:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0; formPanel.add(categoryField, gbc);
        gbc.weightx = 0;

        // Linha 4: Descrição
        gbc.gridx = 0; gbc.gridy = 4; gbc.anchor = GridBagConstraints.NORTHWEST; formPanel.add(new JLabel("Descrição:"), gbc); // Alinhar label no topo
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH; // Preencher ambos
        formPanel.add(descriptionScrollPane, gbc);
        gbc.weightx = 0; gbc.weighty = 0; gbc.fill = GridBagConstraints.HORIZONTAL; // Resetar fill e weighty
        gbc.anchor = GridBagConstraints.WEST; // Resetar anchor

        // ----- Painel de Botões -----
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addButton = new JButton("Adicionar Produto");
        updateButton = new JButton("Atualizar Selecionado");
        deleteButton = new JButton("Excluir Selecionado");
        clearButton = new JButton("Limpar Campos");
        userTableButton = new JButton("Voltar");

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearFields());
        userTableButton.addActionListener((e -> esc()));

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(userTableButton);

        // ----- Layout Principal -----
        setLayout(new BorderLayout(10, 10));
        add(formPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateFieldsFromSelectedRow(int selectedRow) {
        idField.setText(tableModel.getValueAt(selectedRow, 0).toString());
        nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
        priceField.setText(tableModel.getValueAt(selectedRow, 2).toString());
        categoryField.setText((String) tableModel.getValueAt(selectedRow, 3));
        descriptionArea.setText((String) tableModel.getValueAt(selectedRow, 4));
    }

    private void loadProductsIntoTable() {
        tableModel.setRowCount(0);
        List<ProductGeneral> products = productDAO.getAllProducts();
        for (ProductGeneral product : products) {
            tableModel.addRow(new Object[]{
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    product.getCategory(),
                    product.getDescription()
            });
        }
    }

    private void esc() {
        this.dispose();

        SwingUtilities.invokeLater(() -> {
            AdminUserManagementView adminView = new AdminUserManagementView();
            adminView.setVisible(true);
        });
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        String priceStr = priceField.getText().trim();
        String description = descriptionArea.getText().trim();
        String category = categoryField.getText().trim();

        if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome, Preço e Categoria são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long price;
        try {
            price = Long.parseLong(priceStr);
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "O preço não pode ser negativo.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preço inválido. Insira um número.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ProductGeneral newProduct = new ProductGeneral();
        newProduct.setName(name);
        newProduct.setPrice(price);
        newProduct.setDescription(description);
        newProduct.setCategory(category);

        if (productDAO.addProduct(newProduct)) {
            JOptionPane.showMessageDialog(this, "Produto adicionado com sucesso!");
            loadProductsIntoTable();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Falha ao adicionar produto.", "Erro no Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduct() {
        String idStr = idField.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um produto da tabela para atualizar.", "Nenhum Produto Selecionado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = Long.parseLong(idStr);
        String name = nameField.getText().trim();
        String priceStr = priceField.getText().trim();
        String description = descriptionArea.getText().trim();
        String category = categoryField.getText().trim();

        if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome, Preço e Categoria são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long price;
        try {
            price = Long.parseLong(priceStr);
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "O preço não pode ser negativo.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preço inválido. Insira um número.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ProductGeneral productToUpdate = new ProductGeneral();
        productToUpdate.setId(id);
        productToUpdate.setName(name);
        productToUpdate.setPrice(price);
        productToUpdate.setDescription(description);
        productToUpdate.setCategory(category);

        if (productDAO.updateProduct(productToUpdate)) {
            JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso!");
            loadProductsIntoTable();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Falha ao atualizar produto.", "Erro no Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        String idStr = idField.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um produto da tabela para excluir.", "Nenhum Produto Selecionado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir o produto ID: " + idStr + "?",
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmation == JOptionPane.YES_OPTION) {
            Long id = Long.parseLong(idStr);
            if (productDAO.deleteProduct(id)) {
                JOptionPane.showMessageDialog(this, "Produto excluído com sucesso!");
                loadProductsIntoTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Falha ao excluir produto.", "Erro no Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        descriptionArea.setText("");
        categoryField.setText("");
        productTable.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AdminProductManagementView adminProductView = new AdminProductManagementView();
            adminProductView.setVisible(true);
        });
    }
}