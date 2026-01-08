package com.banking.controller;

import com.banking.dto.CustomerResponse;
import com.banking.dto.RefundTransactionResponse;
import com.banking.dto.RatingResponse;
import com.banking.entity.User;
import com.banking.entity.Account;
import com.banking.entity.RefundTransaction;
import com.banking.entity.Rating;
import com.banking.service.UserService;
import com.banking.service.AccountService;
import com.banking.service.RefundTransactionService;
import com.banking.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RefundTransactionService refundTransactionService;

    @Autowired
    private RatingService ratingService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        return ResponseEntity.ok("Welcome to Admin Dashboard");
    }

    @GetMapping("/customers")
    public ResponseEntity<?> getAllCustomers() {
        try {
            List<User> customers = userService.getAllCustomers();
            List<CustomerResponse> responses = customers.stream().map(customer -> {
                CustomerResponse response = new CustomerResponse();
                response.setId(customer.getId());
                response.setUsername(customer.getUsername());
                response.setEmail(customer.getEmail());
                response.setPhone(customer.getPhone());
                response.setAddress(customer.getAddress());
                response.setCity(customer.getCity());
                response.setState(customer.getState());
                response.setZipCode(customer.getZipCode());
                if (customer.getDateOfBirth() != null) {
                    response.setDateOfBirth(customer.getDateOfBirth().format(DATE_FORMATTER));
                }

                // Get account information
                Account account = accountService.getAccountByUser(customer);
                if (account != null) {
                    response.setAccountNumber(account.getAccountNumber());
                    response.setAccountType(account.getAccountType());
                }

                return response;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/refund-transactions")
    public ResponseEntity<?> getAllRefundTransactions() {
        try {
            List<RefundTransaction> transactions = refundTransactionService.getAllRefundTransactions();
            List<RefundTransactionResponse> responses = transactions.stream().map(t -> {
                RefundTransactionResponse response = new RefundTransactionResponse();
                response.setId(t.getId());
                response.setTransactionId(t.getTransactionId());
                response.setAccountNumber(t.getAccount().getAccountNumber());
                response.setTransactionType(t.getTransactionType());
                response.setStatus(t.getStatus());
                response.setAmount(t.getAmount().toString());
                response.setTransactionDate(t.getTransactionDate().format(DATE_TIME_FORMATTER));
                response.setDescription(t.getDescription());
                response.setReason(t.getReason());
                response.setOriginalTransactionId(t.getOriginalTransactionId());
                response.setCreatedAt(t.getCreatedAt().format(DATE_TIME_FORMATTER));
                return response;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/ratings")
    public ResponseEntity<?> getAllRatings() {
        try {
            List<Rating> ratings = ratingService.getAllRatings();
            List<RatingResponse> responses = ratings.stream().map(r -> {
                RatingResponse response = new RatingResponse();
                response.setId(r.getId());
                response.setUsername(r.getUser().getUsername());
                response.setRating(r.getRating());
                response.setReview(r.getReview());
                response.setCreatedAt(r.getCreatedAt().format(DATE_TIME_FORMATTER));
                return response;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}

