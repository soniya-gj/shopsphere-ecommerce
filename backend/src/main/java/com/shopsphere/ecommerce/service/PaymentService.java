package com.shopsphere.ecommerce.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.shopsphere.ecommerce.dto.request.VerifyPaymentRequest;
import com.shopsphere.ecommerce.dto.response.PaymentOrderResponse;
import com.shopsphere.ecommerce.dto.response.PaymentVerificationResponse;
import com.shopsphere.ecommerce.entity.CustomerOrder;
import com.shopsphere.ecommerce.entity.OrderStatus;
import com.shopsphere.ecommerce.entity.Payment;
import com.shopsphere.ecommerce.entity.PaymentStatus;
import com.shopsphere.ecommerce.repository.OrderRepository;
import com.shopsphere.ecommerce.repository.PaymentRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class PaymentService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    @Value("${razorpay.currency:INR}")
    private String currency;

    public PaymentService(
            RazorpayClient razorpayClient,
            PaymentRepository paymentRepository,
            OrderRepository orderRepository
    ) {
        this.razorpayClient = razorpayClient;
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public PaymentOrderResponse createPaymentOrder(
            Long orderId,
            String customerEmail
    ) {
        CustomerOrder customerOrder = getOrder(orderId);

        validateOrderOwner(customerOrder, customerEmail);

        if (customerOrder.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is not awaiting payment"
            );
        }

        if (paymentRepository.existsByCustomerOrderIdAndStatus(
                orderId, PaymentStatus.SUCCESS)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order has already been paid"
            );
        }

        BigDecimal amount = customerOrder.getTotalAmount()
                .setScale(2, RoundingMode.HALF_UP);

        int amountInPaise = amount
                .multiply(BigDecimal.valueOf(100))
                .intValueExact();

        try {
            JSONObject request = new JSONObject();
            request.put("amount", amountInPaise);
            request.put("currency", currency);
            request.put("receipt", "shopsphere_order_" + orderId);

            Order razorpayOrder = razorpayClient.orders.create(request);
            String gatewayOrderId = razorpayOrder.get("id");

            Payment payment = new Payment(
                    customerOrder,
                    gatewayOrderId,
                    amount,
                    currency
            );

            paymentRepository.save(payment);

            return new PaymentOrderResponse(
                    gatewayOrderId,
                    orderId,
                    keyId,
                    amount,
                    amountInPaise,
                    currency,
                    PaymentStatus.INITIATED.name()
            );

        } catch (RazorpayException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to create Razorpay order",
                    exception
            );
        }
    }

    @Transactional
    public PaymentVerificationResponse verifyPayment(
            VerifyPaymentRequest request,
            String customerEmail
    ) {
        String gatewayOrderId = request.getRazorpayOrderId();
        String gatewayPaymentId = request.getRazorpayPaymentId();
        String signature = request.getRazorpaySignature();

        Payment payment = paymentRepository
                .findByGatewayOrderId(gatewayOrderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment order not found"
                ));

        CustomerOrder customerOrder = payment.getCustomerOrder();

        validateOrderOwner(customerOrder, customerEmail);

        // Idempotency: repeat verification of the same successful payment.
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            if (gatewayPaymentId.equals(payment.getGatewayPaymentId())) {
                return successfulResponse(payment, customerOrder);
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order has already been paid with another payment"
            );
        }

        if (!verifySignature(gatewayOrderId, gatewayPaymentId, signature)) {
            payment.markFailed();

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid Razorpay payment signature"
            );
        }

        try {
            com.razorpay.Payment gatewayPayment =
                    razorpayClient.payments.fetch(gatewayPaymentId);

            String fetchedOrderId = gatewayPayment.get("order_id");
            Number fetchedAmount = gatewayPayment.get("amount");
            String fetchedCurrency = gatewayPayment.get("currency");
            String gatewayStatus = gatewayPayment.get("status");

            int expectedAmountInPaise = payment.getAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .intValueExact();

            if (!gatewayOrderId.equals(fetchedOrderId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Payment does not belong to this order"
                );
            }

            if (fetchedAmount == null
                    || fetchedAmount.intValue() != expectedAmountInPaise) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Payment amount mismatch"
                );
            }

            if (fetchedCurrency == null
                    || !payment.getCurrency().equalsIgnoreCase(fetchedCurrency)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Payment currency mismatch"
                );
            }

            if (gatewayStatus == null
                    || !"captured".equalsIgnoreCase(gatewayStatus)) {
                payment.markFailed();

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Payment has not been captured"
                );
            }

            if (customerOrder.getStatus() != OrderStatus.PENDING_PAYMENT) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Order is not awaiting payment"
                );
            }

            payment.markSuccessful(gatewayPaymentId, signature);
            customerOrder.setStatus(OrderStatus.CONFIRMED);

            paymentRepository.save(payment);
            orderRepository.save(customerOrder);

            return successfulResponse(payment, customerOrder);

        } catch (RazorpayException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to verify payment with Razorpay",
                    exception
            );
        }
    }

    private CustomerOrder getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));
    }

    private void validateOrderOwner(
            CustomerOrder order,
            String customerEmail
    ) {
        if (order.getUser() == null
                || order.getUser().getEmail() == null
                || !order.getUser().getEmail().equalsIgnoreCase(customerEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access this order"
            );
        }
    }

    private boolean verifySignature(
            String orderId,
            String paymentId,
            String receivedSignature
    ) {
        try {
            String payload = orderId + "|" + paymentId;

            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    keySecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] expectedSignature = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

            byte[] receivedBytes = HexFormat.of().parseHex(receivedSignature);

            return MessageDigest.isEqual(expectedSignature, receivedBytes);

        } catch (Exception exception) {
            return false;
        }
    }

    private PaymentVerificationResponse successfulResponse(
            Payment payment,
            CustomerOrder order
    ) {
        return new PaymentVerificationResponse(
                true,
                order.getId(),
                payment.getGatewayPaymentId(),
                payment.getStatus().name(),
                order.getStatus().name(),
                "Payment verified successfully"
        );
    }
}