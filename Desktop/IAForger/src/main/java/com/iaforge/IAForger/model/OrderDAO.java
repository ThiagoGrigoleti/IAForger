package com.iaforge.IAForger.model;

import java.math.BigDecimal;
import java.util.List;

public interface OrderDAO {
    Long addOrder(Order order); // Retorna o ID do pedido gerado
    Order getOrderById(Long id);
    List<Order> getOrdersByUserId(Long userId);
    boolean updateTotalAmount(Long orderId, BigDecimal newTotalAmount);
}