package com.iaforge.IAForger.view;

import com.iaforge.IAForger.controller.NFE;
import com.iaforge.IAForger.model.ProductGeneral;
import com.iaforge.IAForger.model.ProductManagementDAO;
import com.iaforge.IAForger.model.ProductManagementDAOImpl;
import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.model.Order;
import com.iaforge.IAForger.model.OrderDAO;
import com.iaforge.IAForger.model.OrderDAOImpl;
import com.iaforge.IAForger.model.OrderItem;
import com.iaforge.IAForger.model.OrderItemDAO;
import com.iaforge.IAForger.model.OrderItemDAOImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.PatternSyntaxException;

public class StandartUserView extends JFrame {
    private NFE nfeService;

    private ProductManagementDAO productDAO;
    private OrderDAO orderDAO;
    private OrderItemDAO orderItemDAO;
    private User currentUser;

    private DefaultTableModel tableModel;
    private JTable productTable;
    private TableRowSorter<DefaultTableModel> sorter;

    private JLabel selectedProductNameLabel;
    private JLabel selectedProductPriceLabel;
    private JLabel selectedProductCategoryLabel;
    private JTextArea selectedProductDescriptionArea;
    private JSpinner quantitySpinner;
    private JButton addToCartButton;
    private JButton checkoutButton;
    private JButton removeItemButton;

    private JTextField searchNameField;
    private JTextField searchCategoryField;

    //Componentes do Carrinho
    private DefaultTableModel cartTableModel;
    private JTable cartTable;
    private JLabel cartTotalLabel;
    private List<OrderItem> cartItems;

    public StandartUserView(User currentUser) {
        this.currentUser = currentUser;
        this.productDAO = new ProductManagementDAOImpl();
        this.orderDAO = new OrderDAOImpl();
        this.orderItemDAO = new OrderItemDAOImpl();
        this.cartItems = new ArrayList<>();
        this.nfeService = new NFE();

        this.currentUser = currentUser;
        this.productDAO = new ProductManagementDAOImpl();
        this.orderDAO = new OrderDAOImpl();
        this.orderItemDAO = new OrderItemDAOImpl();
        this.cartItems = new ArrayList<>();

        setTitle("Bem-vindo(a), " + currentUser.getUsername() + "! Navegue pelos Produtos");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadProductsIntoTable();
        updateCartDisplay();
    }

    private void initComponents() {
        String[] productColumnNames = {"ID", "Nome", "Preço", "Categoria"};
        tableModel = new DefaultTableModel(productColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(sorter);

        JScrollPane tableScrollPane = new JScrollPane(productTable);

        productTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRowInView = productTable.getSelectedRow();
                    if (selectedRowInView != -1) {
                        int selectedModelRow = productTable.convertRowIndexToModel(selectedRowInView);
                        displaySelectedProductDetails(selectedModelRow);
                    } else {
                        clearProductDetails();
                    }
                }
            }
        });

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

        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        quantitySpinner.setEnabled(false);

        addToCartButton = new JButton("Adicionar ao Carrinho");
        addToCartButton.addActionListener(e -> addProductToCart());
        addToCartButton.setEnabled(false);

        gbc.gridx = 0; gbc.gridy = 0; detailsPanel.add(selectedProductNameLabel, gbc);
        gbc.gridx = 0; gbc.gridy = 1; detailsPanel.add(selectedProductPriceLabel, gbc);
        gbc.gridx = 0; gbc.gridy = 2; detailsPanel.add(selectedProductCategoryLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        detailsPanel.add(new JLabel("Descrição:"), gbc);
        gbc.gridx = 0; gbc.gridy = 4;
        detailsPanel.add(descriptionScrollPane, gbc);
        gbc.weighty = 0;

        gbc.gridx = 0; gbc.gridy = 5; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST;
        detailsPanel.add(new JLabel("Quantidade:"), gbc);
        gbc.gridx = 0; gbc.gridy = 6;
        detailsPanel.add(quantitySpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER;
        detailsPanel.add(addToCartButton, gbc);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchNameField = new JTextField(20);
        searchCategoryField = new JTextField(15);

        searchPanel.add(new JLabel("Buscar por Nome:"));
        searchPanel.add(searchNameField);
        searchPanel.add(new JLabel("Buscar por Categoria:"));
        searchPanel.add(searchCategoryField);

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

        JPanel cartPanel = new JPanel(new BorderLayout(5, 5));
        cartPanel.setBorder(BorderFactory.createTitledBorder("Seu Carrinho"));

        String[] cartColumnNames = {"Produto", "Qtd", "Preço Unit.", "Total Item"};
        cartTableModel = new DefaultTableModel(cartColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane cartScrollPane = new JScrollPane(cartTable);

        cartTotalLabel = new JLabel("Total do Carrinho: R$ 0.00");
        cartTotalLabel.setFont(cartTotalLabel.getFont().deriveFont(Font.BOLD, 14f));

        JPanel cartButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        removeItemButton = new JButton("Remover Item");
        checkoutButton = new JButton("Finalizar Compra");

        removeItemButton.addActionListener(e -> removeItemFromCart());
        checkoutButton.addActionListener(e -> processCheckout());

        cartButtonPanel.add(removeItemButton);
        cartButtonPanel.add(checkoutButton);

        cartPanel.add(cartScrollPane, BorderLayout.CENTER);
        cartPanel.add(cartTotalLabel, BorderLayout.NORTH);
        cartPanel.add(cartButtonPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout(10, 10));
        add(searchPanel, BorderLayout.NORTH);

        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, detailsPanel);
        mainSplitPane.setResizeWeight(0.7);

        JSplitPane rightSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, mainSplitPane, cartPanel);
        rightSplitPane.setResizeWeight(0.6);

        add(rightSplitPane, BorderLayout.CENTER);

        updateCartButtonsState();
    }

    private void loadProductsIntoTable() {
        tableModel.setRowCount(0);
        List<ProductGeneral> products = productDAO.getAllProducts();
        for (ProductGeneral product : products) {
            tableModel.addRow(new Object[]{
                    product.getId(),
                    product.getName(),
                    BigDecimal.valueOf(product.getPrice()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP),
                    product.getCategory()
            });
        }
    }

    private void filterProducts() {
        RowFilter<DefaultTableModel, Object> rf = null;
        String textName = searchNameField.getText();
        String textCategory = searchCategoryField.getText();

        try {
            rf = RowFilter.andFilter(List.of(
                    RowFilter.regexFilter("(?i)" + textName, 1),
                    RowFilter.regexFilter("(?i)" + textCategory, 3)
            ));
        } catch (PatternSyntaxException e) {
            System.err.println("Erro na sintaxe da regex de filtro: " + e.getMessage());
            return;
        }
        sorter.setRowFilter(rf);
    }


    private void displaySelectedProductDetails(int selectedModelRow) {
        Long productId = (Long) tableModel.getValueAt(selectedModelRow, 0);
        ProductGeneral product = productDAO.getProductById(productId);

        if (product != null) {
            selectedProductNameLabel.setText("Nome: " + product.getName());
            BigDecimal priceAsBigDecimal = BigDecimal.valueOf(product.getPrice()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
            selectedProductPriceLabel.setText("Preço: R$ " + String.format("%.2f", priceAsBigDecimal));
            selectedProductCategoryLabel.setText("Categoria: " + product.getCategory());
            selectedProductDescriptionArea.setText(product.getDescription());
            addToCartButton.setEnabled(true);
            quantitySpinner.setEnabled(true);
            quantitySpinner.setValue(1);
        } else {
            clearProductDetails();
        }
    }

    private void clearProductDetails() {
        selectedProductNameLabel.setText("Nome: ");
        selectedProductPriceLabel.setText("Preço: ");
        selectedProductCategoryLabel.setText("Categoria: ");
        selectedProductDescriptionArea.setText("");
        addToCartButton.setEnabled(false);
        quantitySpinner.setEnabled(false);
        quantitySpinner.setValue(1);
    }

    private void addProductToCart() {
        int selectedRowInView = productTable.getSelectedRow();
        if (selectedRowInView != -1) {
            int selectedModelRow = productTable.convertRowIndexToModel(selectedRowInView);

            Long productId = (Long) tableModel.getValueAt(selectedModelRow, 0);
            ProductGeneral productToAdd = productDAO.getProductById(productId);
            int quantity = (int) quantitySpinner.getValue();

            if (productToAdd != null && quantity > 0) {
                boolean foundInCart = false;
                for (OrderItem item : cartItems) {
                    if (item.getProduct().getId().equals(productToAdd.getId())) {
                        item.setQuantity(item.getQuantity() + quantity);
                        item.setUnitPriceAtSale(BigDecimal.valueOf(productToAdd.getPrice()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP));
                        foundInCart = true;
                        break;
                    }
                }

                if (!foundInCart) {
                    BigDecimal unitPrice = BigDecimal.valueOf(productToAdd.getPrice()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
                    OrderItem newItem = new OrderItem(null, productToAdd, quantity, unitPrice);
                    cartItems.add(newItem);
                }

                clearProductDetails();
                productTable.clearSelection();
                updateCartDisplay();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Selecione um produto e uma quantidade válida para adicionar ao carrinho.",
                        "Erro ao Adicionar",
                        JOptionPane.WARNING_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Nenhum produto selecionado para adicionar ao carrinho.",
                    "Erro",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeItemFromCart() {
        int selectedCartRow = cartTable.getSelectedRow();
        if (selectedCartRow != -1) {
            cartItems.remove(selectedCartRow);
            updateCartDisplay();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selecione um item no carrinho para remover.",
                    "Nenhum Item Selecionado",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateCartDisplay() {
        cartTableModel.setRowCount(0);
        BigDecimal totalCartAmount = BigDecimal.ZERO;

        for (OrderItem item : cartItems) {
            BigDecimal unitPrice = item.getUnitPriceAtSale();
            BigDecimal itemTotalPrice = unitPrice.multiply(new BigDecimal(item.getQuantity()));
            cartTableModel.addRow(new Object[]{
                    item.getProduct().getName(),
                    item.getQuantity(),
                    String.format("R$ %.2f", unitPrice),
                    String.format("R$ %.2f", itemTotalPrice)
            });
            totalCartAmount = totalCartAmount.add(itemTotalPrice);
        }
        cartTotalLabel.setText("Total do Carrinho: R$ " + String.format("%.2f", totalCartAmount));
        updateCartButtonsState();
    }

    private void updateCartButtonsState() {
        boolean cartHasItems = !cartItems.isEmpty();
        checkoutButton.setEnabled(cartHasItems);
        removeItemButton.setEnabled(cartHasItems);
    }

    private void processCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seu carrinho está vazio.", "Carrinho Vazio", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal totalOrderAmount = BigDecimal.ZERO;
        for (OrderItem item : cartItems) {
            totalOrderAmount = totalOrderAmount.add(item.getTotalItemPrice());
        }

        Order newOrder = new Order(currentUser, totalOrderAmount, "Pending");
        Long orderId = orderDAO.addOrder(newOrder);

        if (orderId != null) {
            newOrder.setId(orderId);

            boolean allItemsAdded = true;
            for (OrderItem item : cartItems) {
                item.setOrder(newOrder);
                boolean itemAdded = orderItemDAO.addOrderItem(item);
                if (!itemAdded) {
                    allItemsAdded = false;
                    System.err.println("Falha ao adicionar item " + item.getProduct().getName() + " ao pedido " + orderId);
                    break;
                }
            }

            if (allItemsAdded) {
                // Tenta enviar o e-mail de confirmação
                try {
                    nfeService.emitir(newOrder);
                    JOptionPane.showMessageDialog(this,
                            "Compra finalizada com sucesso! Pedido #" + newOrder.getId() + "\nTotal: R$ " + String.format("%.2f", totalOrderAmount) + "\nConfirmação enviada para " + newOrder.getUser().getEmail(),
                            "Checkout Concluído",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    System.err.println("Erro ao enviar e-mail de confirmação: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this,
                            "Compra finalizada, mas houve um erro ao enviar a confirmação por e-mail.",
                            "Checkout Concluído (Com Aviso)",
                            JOptionPane.WARNING_MESSAGE);
                }

                cartItems.clear();
                updateCartDisplay();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Erro ao finalizar a compra. Alguns itens não puderam ser adicionados.",
                        "Erro no Checkout",
                        JOptionPane.ERROR_MESSAGE);
            }

        } else {
            JOptionPane.showMessageDialog(this,
                    "Falha ao criar o pedido principal.",
                    "Erro no Checkout",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        });
    }
}