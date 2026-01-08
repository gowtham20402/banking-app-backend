package com.banking.config;

import com.banking.entity.User;
import com.banking.entity.Account;
import com.banking.entity.RefundTransaction;
import com.banking.repository.UserRepository;
import com.banking.repository.AccountRepository;
import com.banking.repository.RefundTransactionRepository;
import com.banking.service.AccountService;
import com.banking.service.RefundTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RefundTransactionRepository refundTransactionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RefundTransactionService refundTransactionService;

    @Override
    public void run(String... args) throws Exception {
        // Create admin user if not exists
        if (!userRepository.findByUsername("admin").isPresent()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@banking.com");
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println("Admin user created: username=admin, password=admin123");
        }

        // Create sample refund transactions
        createSampleRefundTransactions();
    }

    private void createSampleRefundTransactions() {
        // Get all accounts
        List<Account> accounts = accountRepository.findAll();
        
        if (accounts.isEmpty()) {
            System.out.println("No accounts found. Skipping sample refund transaction creation.");
            return;
        }

        // Check if sample transactions already exist
        if (refundTransactionRepository.count() > 0) {
            System.out.println("Refund transactions already exist. Skipping sample data creation.");
            return;
        }

        System.out.println("Creating sample refund transactions...");

        // Create sample refund transactions for each account
        int accountIndex = 0;
        for (Account account : accounts) {
            long baseTime = System.currentTimeMillis();
            int index = accountIndex * 10; // Ensure unique IDs across accounts
            
            // Create a REVERSAL transaction
            RefundTransaction reversal = new RefundTransaction();
            reversal.setAccount(account);
            reversal.setTransactionType("REVERSAL");
            reversal.setStatus("COMPLETED");
            reversal.setAmount(new BigDecimal("150.00"));
            reversal.setTransactionDate(LocalDateTime.now().minusDays(5));
            reversal.setDescription("Transaction reversal due to merchant cancellation");
            reversal.setReason("Merchant requested cancellation");
            reversal.setOriginalTransactionId("TXN" + (baseTime + index + 1));
            reversal.setTransactionId("REV" + (baseTime + index + 1));
            refundTransactionRepository.save(reversal);

            // Create a REFUND transaction
            RefundTransaction refund = new RefundTransaction();
            refund.setAccount(account);
            refund.setTransactionType("REFUND");
            refund.setStatus("COMPLETED");
            refund.setAmount(new BigDecimal("250.50"));
            refund.setTransactionDate(LocalDateTime.now().minusDays(3));
            refund.setDescription("Refund for returned product");
            refund.setReason("Customer returned product within return policy");
            refund.setOriginalTransactionId("TXN" + (baseTime + index + 2));
            refund.setTransactionId("REF" + (baseTime + index + 2));
            refundTransactionRepository.save(refund);

            // Create a PENDING refund transaction
            RefundTransaction pendingRefund = new RefundTransaction();
            pendingRefund.setAccount(account);
            pendingRefund.setTransactionType("REFUND");
            pendingRefund.setStatus("PENDING");
            pendingRefund.setAmount(new BigDecimal("75.25"));
            pendingRefund.setTransactionDate(LocalDateTime.now().minusDays(1));
            pendingRefund.setDescription("Refund request under review");
            pendingRefund.setReason("Processing refund request");
            pendingRefund.setOriginalTransactionId("TXN" + (baseTime + index + 3));
            pendingRefund.setTransactionId("REF" + (baseTime + index + 3));
            refundTransactionRepository.save(pendingRefund);

            // Create a FAILED reversal transaction
            RefundTransaction failedReversal = new RefundTransaction();
            failedReversal.setAccount(account);
            failedReversal.setTransactionType("REVERSAL");
            failedReversal.setStatus("FAILED");
            failedReversal.setAmount(new BigDecimal("300.00"));
            failedReversal.setTransactionDate(LocalDateTime.now().minusDays(7));
            failedReversal.setDescription("Reversal attempt failed");
            failedReversal.setReason("Original transaction not found");
            failedReversal.setOriginalTransactionId("TXN" + (baseTime + index + 4));
            failedReversal.setTransactionId("REV" + (baseTime + index + 4));
            refundTransactionRepository.save(failedReversal);
            
            accountIndex++;
        }

        System.out.println("Sample refund transactions created successfully!");
    }
}

