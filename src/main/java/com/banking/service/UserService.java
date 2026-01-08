package com.banking.service;

import com.banking.entity.User;
import com.banking.entity.Account;
import com.banking.entity.AccountHolder;
import com.banking.dto.JointHolderRequest;
import com.banking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountService accountService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public User registerCustomer(String username, String password, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setRole("CUSTOMER");
        return userRepository.save(user);
    }

    @Transactional
    public User registerCustomerWithDetails(String username, String password, String email,
                                             String phone, String address, String city,
                                             String state, String zipCode, String dateOfBirth,
                                             String accountType, List<JointHolderRequest> jointHolders) {
        // Validate and create primary user
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User primaryUser = new User();
        primaryUser.setUsername(username);
        primaryUser.setPassword(passwordEncoder.encode(password));
        primaryUser.setEmail(email);
        primaryUser.setPhone(phone);
        primaryUser.setAddress(address);
        primaryUser.setCity(city);
        primaryUser.setState(state);
        primaryUser.setZipCode(zipCode);
        if (dateOfBirth != null && !dateOfBirth.isEmpty()) {
            primaryUser.setDateOfBirth(LocalDate.parse(dateOfBirth, DATE_FORMATTER));
        }
        primaryUser.setRole("CUSTOMER");
        primaryUser = userRepository.save(primaryUser);

        // Create account
        Account account = accountService.createAccount(accountType);
        
        // Add primary user as account holder
        accountService.addAccountHolder(account, primaryUser, true);

        // Handle joint holders if account type is JOINT
        if ("JOINT".equals(accountType) && jointHolders != null && !jointHolders.isEmpty()) {
            if (jointHolders.size() > 2) {
                throw new RuntimeException("Maximum 2 joint holders allowed");
            }
            
            for (JointHolderRequest jointHolderReq : jointHolders) {
                // Validate joint holder
                if (userRepository.existsByUsername(jointHolderReq.getUsername())) {
                    throw new RuntimeException("Joint holder username already exists: " + jointHolderReq.getUsername());
                }
                if (userRepository.existsByEmail(jointHolderReq.getEmail())) {
                    throw new RuntimeException("Joint holder email already exists: " + jointHolderReq.getEmail());
                }

                // Create joint holder user
                User jointUser = new User();
                jointUser.setUsername(jointHolderReq.getUsername());
                jointUser.setPassword(passwordEncoder.encode(jointHolderReq.getPassword()));
                jointUser.setEmail(jointHolderReq.getEmail());
                jointUser.setPhone(jointHolderReq.getPhone());
                jointUser.setAddress(jointHolderReq.getAddress());
                jointUser.setCity(jointHolderReq.getCity());
                jointUser.setState(jointHolderReq.getState());
                jointUser.setZipCode(jointHolderReq.getZipCode());
                if (jointHolderReq.getDateOfBirth() != null && !jointHolderReq.getDateOfBirth().isEmpty()) {
                    jointUser.setDateOfBirth(LocalDate.parse(jointHolderReq.getDateOfBirth(), DATE_FORMATTER));
                }
                jointUser.setRole("CUSTOMER");
                jointUser = userRepository.save(jointUser);

                // Add joint holder to account
                accountService.addAccountHolder(account, jointUser, false);
            }
        }

        return primaryUser;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User updateContactDetails(String username, String email, String phone, 
                                     String address, String city, String state, String zipCode) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if email is being changed and if it already exists for another user
        if (email != null && !email.equals(user.getEmail())) {
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent() && !existingUser.get().getId().equals(user.getId())) {
                throw new RuntimeException("Email already exists");
            }
        }

        if (email != null) {
            user.setEmail(email);
        }
        if (phone != null) {
            user.setPhone(phone);
        }
        if (address != null) {
            user.setAddress(address);
        }
        if (city != null) {
            user.setCity(city);
        }
        if (state != null) {
            user.setState(state);
        }
        if (zipCode != null) {
            user.setZipCode(zipCode);
        }

        return userRepository.save(user);
    }

    public List<User> getAllCustomers() {
        return userRepository.findAll().stream()
                .filter(user -> "CUSTOMER".equals(user.getRole()))
                .collect(java.util.stream.Collectors.toList());
    }
}

