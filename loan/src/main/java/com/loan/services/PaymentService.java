package com.loan.services;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Order;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    private final RazorpayClient razorpay;

    public PaymentService(@Value("${razorpay.key}") String key,
                          @Value("${razorpay.secret}") String secret) throws RazorpayException {
        this.razorpay = new RazorpayClient(key, secret);
    }

    public Order createOrder(Double amount, String receipt) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount.intValue() * 100); // in paise
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", receipt);
        return razorpay.orders.create(orderRequest);
    }
}





