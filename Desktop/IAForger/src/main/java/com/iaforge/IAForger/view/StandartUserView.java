package com.iaforge.IAForger.view;

import com.iaforge.IAForger.model.ProductGeneral;
import com.iaforge.IAForger.model.ProductManagementDAO;
import com.iaforge.IAForger.model.ProductManagementDAOImpl;
import com.iaforge.IAForger.controller.NFE;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter; // Importação adicionada
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.DocumentEvent; // Importação adicionada
import javax.swing.event.DocumentListener; // Importação adicionada
import java.awt.*;
import java.util.List;
import java.util.regex.PatternSyntaxException; // Importação adicionada

public class StandartUserView extends JFrame {

    private ProductManagementDAO productDAO;
    private DefaultTableModel tableModel;
    private JTable productTable;
    private TableRowSorter<DefaultTableModel> sorter; // Adicionado TableRowSorter

    private JLabel selectedProductNameLabel;
    private JLabel selectedProductPriceLabel;
    private JLabel selectedProductCategoryLabel;
    private JTextArea selectedProductDescriptionArea;
    private JButton buyButton;

    // Campos de busca
    private JTextField searchNameField;
    private JTextField searchCategoryField;

    public StandartUserView() {
        productDAO = new ProductManagementDAOImpl();

        setTitle("Bem-vindo! Navegue pelos Produtos");
        setSize(1000, 700); // Aumentado um pouco o tamanho para os campos de busca
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadProductsIntoTable();
    }

    private void initComponents() {
        // ----- Tabela de Produtos -----
        String[] columnNames = {"ID", "Nome", "Preço", "Categoria"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Torna as células não editáveis
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Configura o sorter para a tabela (necessário para filtrar)
        sorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(sorter);

        JScrollPane tableScrollPane = new JScrollPane(productTable);

        // Listener para exibir detalhes do produto ao selecionar uma linha
        productTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) { // Garante que o evento só é disparado uma vez
                    int selectedRowInView = productTable.getSelectedRow();
                    if (selectedRowInView != -1) {
                        // Converte o índice da linha da view para o índice do modelo
                        int selectedModelRow = productTable.convertRowIndexToModel(selectedRowInView);
                        displaySelectedProductDetails(selectedModelRow);
                    } else {
                        clearProductDetails();
                    }
                }
            }
        });

        // ----- Painel de Detalhes do Produto Selecionado -----
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Detalhes do Produto Selecionado"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        selectedProductNameLabel = new JLabel("Nome: ");
        selectedProductPriceLabel = new JLabel("Preço: ");
        selectedProductCategoryLabel = new JLabel("Categoria: ");
        selectedProductDescriptionArea = new JTextArea(5, 30);
        selectedProductDescriptionArea.setEditable(false);
        selectedProductDescriptionArea.setLineWrap(true);
        selectedProductDescriptionArea.setWrapStyleWord(true);
        JScrollPane descriptionScrollPane = new JScrollPane(selectedProductDescriptionArea);

        buyButton = new JButton("Comprar Item Selecionado");
        buyButton.addActionListener(e -> buyProduct());
        buyButton.setEnabled(false); // Desabilitado inicialmente

        // Adicionar componentes ao painel de detalhes
        gbc.gridx = 0; gbc.gridy = 0; detailsPanel.add(selectedProductNameLabel, gbc);
        gbc.gridx = 0; gbc.gridy = 1; detailsPanel.add(selectedProductPriceLabel, gbc);
        gbc.gridx = 0; gbc.gridy = 2; detailsPanel.add(selectedProductCategoryLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        detailsPanel.add(new JLabel("Descrição:"), gbc); // Label para a descrição
        gbc.gridx = 0; gbc.gridy = 4;
        detailsPanel.add(descriptionScrollPane, gbc);
        gbc.weighty = 0; // Resetar weighty para a próxima linha

        gbc.gridx = 0; gbc.gridy = 5; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER;
        detailsPanel.add(buyButton, gbc);

        // ----- Painel de Busca -----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchNameField = new JTextField(20);
        searchCategoryField = new JTextField(15);

        searchPanel.add(new JLabel("Buscar por Nome:"));
        searchPanel.add(searchNameField);
        searchPanel.add(new JLabel("Buscar por Categoria:"));
        searchPanel.add(searchCategoryField);

        // Adicionar DocumentListeners aos campos de busca
        searchNameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterProducts(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterProducts(); }
            @Override
            public void changedUpdate(DocumentEvent e) { /* Não usado para PlainDocument */ }
        });

        searchCategoryField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterProducts(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterProducts(); }
            @Override
            public void changedUpdate(DocumentEvent e) { /* Não usado para PlainDocument */ }
        });


        // ----- Layout Principal da Janela -----
        setLayout(new BorderLayout(10, 10)); // Margens entre os painéis
        add(searchPanel, BorderLayout.NORTH); // Painel de busca no topo
        add(tableScrollPane, BorderLayout.CENTER); // Tabela no centro
        add(detailsPanel, BorderLayout.EAST); // Detalhes à direita
    }

    private void loadProductsIntoTable() {
        tableModel.setRowCount(0); // Limpa a tabela
        List<ProductGeneral> products = productDAO.getAllProducts();
        for (ProductGeneral product : products) {
            tableModel.addRow(new Object[]{
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    product.getCategory()
            });
        }
    }

    // Método para filtrar a tabela
    private void filterProducts() {
        RowFilter<DefaultTableModel, Object> rf = null;
        String textName = searchNameField.getText();
        String textCategory = searchCategoryField.getText();

        try {
            // Cria um filtro combinado (AND)
            // Filtra por nome (coluna 1) e por categoria (coluna 3)
            rf = RowFilter.andFilter(List.of(
                    RowFilter.regexFilter("(?i)" + textName, 1), // 1 é o índice da coluna "Nome"
                    RowFilter.regexFilter("(?i)" + textCategory, 3) // 3 é o índice da coluna "Categoria"
            ));
        } catch (PatternSyntaxException e) {
            // Caso a regex seja inválida (ex: se o usuário digitar algo malformado)
            System.err.println("Erro na sintaxe da regex de filtro: " + e.getMessage());
            return;
        }
        sorter.setRowFilter(rf);
    }


    private void displaySelectedProductDetails(int selectedModelRow) {
        // Obter o ID do produto usando o índice do modelo, não da view
        Long productId = (Long) tableModel.getValueAt(selectedModelRow, 0);
        ProductGeneral product = productDAO.getProductById(productId);

        if (product != null) {
            selectedProductNameLabel.setText("Nome: " + product.getName());
            selectedProductPriceLabel.setText("Preço: R$ " + String.format("%.2f", product.getPrice() / 100.0));
            selectedProductCategoryLabel.setText("Categoria: " + product.getCategory());
            selectedProductDescriptionArea.setText(product.getDescription());
            buyButton.setEnabled(true);
        } else {
            clearProductDetails();
        }
    }

    private void clearProductDetails() {
        selectedProductNameLabel.setText("Nome: ");
        selectedProductPriceLabel.setText("Preço: ");
        selectedProductCategoryLabel.setText("Categoria: ");
        selectedProductDescriptionArea.setText("");
        buyButton.setEnabled(false);
    }

    private void buyProduct() {
        NFE nfe = new NFE();
        int selectedRowInView = productTable.getSelectedRow();
        if (selectedRowInView != -1) {
            int selectedModelRow = productTable.convertRowIndexToModel(selectedRowInView);
            String productName = (String) tableModel.getValueAt(selectedModelRow, 1);
            Long productId = (Long) tableModel.getValueAt(selectedModelRow, 0);
            JOptionPane.showMessageDialog(this,
                    "Você comprou: " + productName + " (ID: " + productId + ")!\n" +
                            "O comprovante será enviado para seu email em instantes.",
                    "Compra Realizada",
                    JOptionPane.INFORMATION_MESSAGE);
            nfe.emitir();
            // Aqui você adicionaria a lógica real de compra (diminuir estoque, registrar pedido, etc.)
            clearProductDetails();
            productTable.clearSelection();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Nenhum produto selecionado para compra.",
                    "Erro",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StandartUserView view = new StandartUserView();
            view.setVisible(true);
        });
    }
}