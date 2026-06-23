package com.rajuproject.OrderService.service;

import com.rajuproject.OrderService.model.OrderRequest;
import com.rajuproject.OrderService.model.OrderResponse;

public interface OrderService {
     long placeOrder(OrderRequest orderRequest);

     OrderResponse getOrderDetails(long orderId);
}
