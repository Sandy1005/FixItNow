package com.fixitnow.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fixitnow.dto.PaymentRequest;
import com.fixitnow.model.Booking;
import com.fixitnow.model.Payment;
import com.fixitnow.repository.BookingRepository;
import com.fixitnow.repository.PaymentRepository;
import com.fixitnow.security.UserPrincipal;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/payments")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<?> createPayment(@Valid @RequestBody PaymentRequest paymentRequest,
                                          @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            System.out.println("DEBUG: Creating payment for booking ID: " + paymentRequest.getBookingId());

            // Get booking
            Optional<Booking> bookingOpt = bookingRepository.findById(paymentRequest.getBookingId());
            if (!bookingOpt.isPresent()) {
                return ResponseEntity.badRequest().body("Booking not found");
            }
            Booking booking = bookingOpt.get();

            // Verify the booking belongs to the current user
            if (!booking.getCustomer().getId().equals(userPrincipal.getId())) {
                return ResponseEntity.status(403).body("Unauthorized to make payment for this booking");
            }

            // Check if payment already exists for this booking
            Optional<Payment> existingPayment = paymentRepository.findByBookingId(paymentRequest.getBookingId());
            if (existingPayment.isPresent() && existingPayment.get().getStatus() == Payment.PaymentStatus.COMPLETED) {
                return ResponseEntity.badRequest().body("Payment already completed for this booking");
            }

            // Create payment
            Payment payment = new Payment();
            payment.setBooking(booking);
            payment.setAmount(paymentRequest.getAmount());
            payment.setPaymentMethod(paymentRequest.getPaymentMethod());
            payment.setStatus(Payment.PaymentStatus.PENDING);
            payment.setPaymentGateway("FIX_IT_NOW_GATEWAY"); // Placeholder for actual payment gateway

            Payment savedPayment = paymentRepository.save(payment);
            System.out.println("DEBUG: Payment created successfully with ID: " + savedPayment.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("paymentId", savedPayment.getId());
            response.put("status", savedPayment.getStatus());
            response.put("message", "Payment initialized successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("ERROR creating payment: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error creating payment: " + e.getMessage());
        }
    }

    @PostMapping("/process/{paymentId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<?> processPayment(@PathVariable Long paymentId,
                                           @RequestBody Map<String, String> paymentDetails,
                                           @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            System.out.println("DEBUG: Processing payment ID: " + paymentId);

            Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
            if (!paymentOpt.isPresent()) {
                return ResponseEntity.badRequest().body("Payment not found");
            }

            Payment payment = paymentOpt.get();

            // Verify the payment belongs to the current user
            if (!payment.getBooking().getCustomer().getId().equals(userPrincipal.getId())) {
                return ResponseEntity.status(403).body("Unauthorized to process this payment");
            }

            if (payment.getStatus() == Payment.PaymentStatus.COMPLETED) {
                return ResponseEntity.badRequest().body("Payment already completed");
            }

            // Simulate payment processing
            // In a real application, this would integrate with a payment gateway (Stripe, Razorpay, etc.)
            System.out.println("DEBUG: Simulating payment for method: " + payment.getPaymentMethod());
            boolean paymentSuccess = simulatePaymentProcessing(payment.getPaymentMethod());
            System.out.println("DEBUG: Payment simulation result: " + (paymentSuccess ? "SUCCESS" : "FAILED"));

            if (paymentSuccess) {
                payment.setStatus(Payment.PaymentStatus.COMPLETED);
                payment.setTransactionId("TXN-" + UUID.randomUUID().toString());
                payment.setCompletedAt(LocalDateTime.now());
                
                // Store masked payment details
                String maskedDetails = maskPaymentDetails(payment.getPaymentMethod(), paymentDetails);
                payment.setPaymentDetails(maskedDetails);

                // Update booking status to CONFIRMED after successful payment
                Booking booking = payment.getBooking();
                if (booking.getStatus() == Booking.BookingStatus.PENDING) {
                    booking.setStatus(Booking.BookingStatus.CONFIRMED);
                    bookingRepository.save(booking);
                    System.out.println("DEBUG: Booking status updated to CONFIRMED");
                }

                paymentRepository.save(payment);
                System.out.println("DEBUG: Payment completed with transaction ID: " + payment.getTransactionId());

                Map<String, Object> response = new HashMap<>();
                response.put("paymentId", payment.getId());
                response.put("transactionId", payment.getTransactionId());
                response.put("status", payment.getStatus());
                response.put("message", "Payment completed successfully");
                response.put("bookingStatus", booking.getStatus());

                return ResponseEntity.ok(response);
            } else {
                payment.setStatus(Payment.PaymentStatus.FAILED);
                paymentRepository.save(payment);
                System.out.println("DEBUG: Payment marked as FAILED");

                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Payment processing failed. Please try again.");
                errorResponse.put("paymentId", payment.getId());
                errorResponse.put("status", "FAILED");
                
                return ResponseEntity.status(400).body(errorResponse);
            }

        } catch (Exception e) {
            System.out.println("ERROR processing payment: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error processing payment: " + e.getMessage());
        }
    }

    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('PROVIDER') or hasRole('ADMIN')")
    public ResponseEntity<?> getPaymentByBooking(@PathVariable Long bookingId,
                                                 @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Optional<Payment> paymentOpt = paymentRepository.findByBookingId(bookingId);
            if (!paymentOpt.isPresent()) {
                return ResponseEntity.status(404).body("Payment not found");
            }

            Payment payment = paymentOpt.get();

            // Verify authorization
            Long userId = userPrincipal.getId();
            Booking booking = payment.getBooking();
            if (!booking.getCustomer().getId().equals(userId) && 
                !booking.getProvider().getId().equals(userId) &&
                !userPrincipal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                return ResponseEntity.status(403).body("Unauthorized to view this payment");
            }

            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            System.out.println("ERROR fetching payment: " + e.getMessage());
            return ResponseEntity.badRequest().body("Error fetching payment: " + e.getMessage());
        }
    }

    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('PROVIDER') or hasRole('ADMIN')")
    public ResponseEntity<?> getPaymentById(@PathVariable Long paymentId,
                                           @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
            if (!paymentOpt.isPresent()) {
                return ResponseEntity.status(404).body("Payment not found");
            }

            Payment payment = paymentOpt.get();

            // Verify authorization
            Long userId = userPrincipal.getId();
            Booking booking = payment.getBooking();
            if (!booking.getCustomer().getId().equals(userId) && 
                !booking.getProvider().getId().equals(userId) &&
                !userPrincipal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                return ResponseEntity.status(403).body("Unauthorized to view this payment");
            }

            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            System.out.println("ERROR fetching payment: " + e.getMessage());
            return ResponseEntity.badRequest().body("Error fetching payment: " + e.getMessage());
        }
    }

    // Helper method to simulate payment processing
    private boolean simulatePaymentProcessing(Payment.PaymentMethod method) {
        // Simulate payment processing with high success rate
        // In a real application, this would call the actual payment gateway API
        // For testing: 99.5% success rate (almost always succeeds)
        return Math.random() < 0.995;
    }

    // Helper method to mask sensitive payment details
    private String maskPaymentDetails(Payment.PaymentMethod method, Map<String, String> details) {
        switch (method) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                String cardNumber = details.getOrDefault("cardNumber", "");
                if (cardNumber.length() > 4) {
                    return "Card ending in " + cardNumber.substring(cardNumber.length() - 4);
                }
                return "Card payment";
            case UPI:
                String upiId = details.getOrDefault("upiId", "");
                return "UPI: " + upiId;
            case NET_BANKING:
                String bankName = details.getOrDefault("bankName", "");
                return "Net Banking: " + bankName;
            case WALLET:
                return "Wallet payment";
            case CASH:
                return "Cash on service";
            default:
                return "Payment completed";
        }
    }
}
