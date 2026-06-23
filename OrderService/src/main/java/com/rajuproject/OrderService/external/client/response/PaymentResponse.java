package com.rajuproject.OrderService.external.client.response;

import com.rajuproject.OrderService.model.PaymentMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {

    private long paymentId;
    private String paymentStatus;
    private PaymentMode paymentMode;
    private Instant paymentDate;
    private long amount;
    private long orderId;

}
