package com.iaforge.IAForger.model;

import java.util.List;

public interface OrderItemDAO {
    boolean addOrderItem(OrderItem item);
    OrderItem getOrderItemById(Long id);
    List<OrderItem> getOrderItemsByOrderId(Long orderId);
}