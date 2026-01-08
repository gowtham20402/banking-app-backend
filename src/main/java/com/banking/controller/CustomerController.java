package com.banking.controller;

import com.banking.dto.UpdateContactRequest;
import com.banking.dto.UserProfileResponse;
import com.banking.dto.JointHolderResponse;
import com.banking.dto.RefundTransactionResponse;
import com.banking.dto.RatingRequest;
import com.banking.dto.RatingResponse;
import com.banking.dto.DocumentUploadResponse;
import com.banking.entity.User;
import com.banking.entity.Account;
import com.banking.entity.RefundTransaction;
import com.banking.entity.Document;
import com.banking.entity.Rating;
import com.banking.service.UserService;
import com.banking.service.AccountService;
import com.banking.service.RefundTransactionService;
import com.banking.service.DocumentService;
import com.banking.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:4200")
public class CustomerController {

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RefundTransactionService refundTransactionService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private RatingService ratingService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        return ResponseEntity.ok("Welcome to Customer Dashboard");
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        UserProfileResponse response = new UserProfileResponse();
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());
        response.setCity(user.getCity());
        response.setState(user.getState());
        response.setZipCode(user.getZipCode());
        if (user.getDateOfBirth() != null) {
            response.setDateOfBirth(user.getDateOfBirth().format(DATE_FORMATTER));
        }

        // Get account information
        Account account = accountService.getAccountByUser(user);
        if (account != null) {
            response.setAccountNumber(account.getAccountNumber());
            response.setAccountType(account.getAccountType());
        }

        return ResponseEntity.ok(response);
    }

    @PutMapping("/update-contact")
    public ResponseEntity<?> updateContactDetails(
            @RequestBody UpdateContactRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User updatedUser = userService.updateContactDetails(
                username,
                request.getEmail(),
                request.getPhone(),
                request.getAddress(),
                request.getCity(),
                request.getState(),
                request.getZipCode()
            );

            UserProfileResponse response = new UserProfileResponse();
            response.setUsername(updatedUser.getUsername());
            response.setEmail(updatedUser.getEmail());
            response.setPhone(updatedUser.getPhone());
            response.setAddress(updatedUser.getAddress());
            response.setCity(updatedUser.getCity());
            response.setState(updatedUser.getState());
            response.setZipCode(updatedUser.getZipCode());
            if (updatedUser.getDateOfBirth() != null) {
                response.setDateOfBirth(updatedUser.getDateOfBirth().format(DATE_FORMATTER));
            }

            // Get account information
            Account account = accountService.getAccountByUser(updatedUser);
            if (account != null) {
                response.setAccountNumber(account.getAccountNumber());
                response.setAccountType(account.getAccountType());
            }

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/joint-holders")
    public ResponseEntity<?> getJointHolders(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

            List<User> jointHolders = accountService.getJointHolders(user);
            List<JointHolderResponse> responses = jointHolders.stream().map(jh -> {
                JointHolderResponse response = new JointHolderResponse();
                response.setUsername(jh.getUsername());
                response.setEmail(jh.getEmail());
                response.setPhone(jh.getPhone());
                response.setAddress(jh.getAddress());
                response.setCity(jh.getCity());
                response.setState(jh.getState());
                response.setZipCode(jh.getZipCode());
                if (jh.getDateOfBirth() != null) {
                    response.setDateOfBirth(jh.getDateOfBirth().format(DATE_FORMATTER));
                }
                return response;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/refund-transactions")
    public ResponseEntity<?> getRefundTransactions(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

            List<RefundTransaction> transactions = refundTransactionService.getRefundTransactionsByUser(user);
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
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/upload-document")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("File is empty");
            }

            Document document = documentService.uploadDocument(user, file, "LOAN_DOCUMENT", description);
            
            DocumentUploadResponse response = new DocumentUploadResponse();
            response.setId(document.getId());
            response.setFileName(document.getFileName());
            response.setDocumentType(document.getDocumentType());
            response.setFileSize(document.getFileSize());
            response.setUploadedAt(document.getUploadedAt().format(DATE_TIME_FORMATTER));
            response.setMessage("Document uploaded successfully!");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/rate")
    public ResponseEntity<?> submitRating(
            @RequestBody RatingRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

            if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
                return ResponseEntity.badRequest().body("Rating must be between 1 and 5");
            }

            Rating rating = ratingService.createOrUpdateRating(user, request.getRating(), request.getReview());
            
            RatingResponse response = new RatingResponse();
            response.setId(rating.getId());
            response.setUsername(user.getUsername());
            response.setRating(rating.getRating());
            response.setReview(rating.getReview());
            response.setCreatedAt(rating.getCreatedAt().format(DATE_TIME_FORMATTER));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}

