package com.rajuproject.OrderService.service;

import com.rajuproject.OrderService.entity.Order;
import com.rajuproject.OrderService.exception.CustomException;
import com.rajuproject.OrderService.external.client.PaymentService;
import com.rajuproject.OrderService.external.client.ProductService;
import com.rajuproject.OrderService.external.client.request.PaymentRequest;
import com.rajuproject.OrderService.external.client.response.PaymentResponse;
import com.rajuproject.OrderService.model.OrderRequest;
import com.rajuproject.OrderService.model.OrderResponse;
import com.rajuproject.OrderService.repository.OrderRepository;
import com.rajuproject.ProductService.model.ProductResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;

@Service
@Log4j2
public class OrderServiceImpl implements OrderService{

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public long placeOrder(OrderRequest orderRequest) {

        //Order Entity--->Save the data with Status i.e order created
        //Product Service--> Block products(Reduce the quantity)
        //Payment Service--> payments-> Success-> COMPLETE, Else
        //CANCELLED

        log.info("Placing Order Request:{}", orderRequest);


        productService.reduceQuantity(orderRequest.getProductId(), orderRequest.getQuantity());

        log.info("creating order with status CREATED");

        Order order=Order.builder()
                .amount(orderRequest.getTotalAmount())
                .orderStatus("CREATED")
                .productId(orderRequest.getProductId())
                .quantity(orderRequest.getQuantity())
                .orderDate(Instant.now())
                .build();

        order=orderRepository.save(order);

        log.info("calling payment service to complete the payment");

        PaymentRequest paymentRequest=
                PaymentRequest.builder()
                        .orderId(order.getId())
                        .paymentMode(orderRequest.getPaymentMode())
                        .amount(orderRequest.getTotalAmount())
                        .build();

        String orderStatus=null;


        try {
            paymentService.doPayment(paymentRequest);
            log.info("Payment done successfullly. Changing the order status to Placed");
            orderStatus="PLACED";

        } catch (Exception e) {
            log.info("Error in payment. Changing the order status to Failed");
            orderStatus="PAYMENT_FAILED";
        }

        order.setOrderStatus(orderStatus);
        orderRepository.save(order);


        log.info("Order places successfully with Order Id:{}", order.getId() );
        return order.getId() ;
    }

    @Override
    public OrderResponse getOrderDetails(long orderId) {

        log.info("get order details for orderId:{}", orderId);

        Order order=orderRepository.findById(orderId)
                .orElseThrow(()-> new CustomException("Order not found for the orderId:{}" +orderId,
                        "NOT_FOUND",
                        404));

        log.info("Invoking product service to fetch the product for the id:{}", +order.getProductId());

        ProductResponse productResponse
                =restTemplate.getForObject(
                        "http://product-service/product/" +order.getProductId(),
                ProductResponse.class
                );

        PaymentResponse paymentResponse
                =restTemplate.getForObject(
                        "http://payment-service/payment/order/" +order.getId(),
                PaymentResponse.class
        );

        OrderResponse.ProductDetails productDetails
                =OrderResponse.ProductDetails.builder()
                .productId(productResponse.getProductId())
                .productName(productResponse.getProductName())
                .price(productResponse.getPrice())
                .quantity(productResponse.getQuantity())
                .build();

        OrderResponse.PaymentDetails paymentDetails
                =OrderResponse.PaymentDetails.builder()
                .paymentId(paymentResponse.getPaymentId())
                .paymentStatus(paymentResponse.getPaymentStatus())
                .paymentMode(paymentResponse.getPaymentMode())
                .paymentDate(paymentResponse.getPaymentDate())
                .amount(paymentResponse.getAmount())
                .build();

        OrderResponse orderResponse
                =OrderResponse.builder()
                .orderId(order.getId())
                .date(order.getOrderDate())
                .orderStatus(order.getOrderStatus())
                .amount(order.getAmount())
                .productDetails(productDetails)
                .paymentDetails(paymentDetails)
                .build();

        return orderResponse;
    }
}
