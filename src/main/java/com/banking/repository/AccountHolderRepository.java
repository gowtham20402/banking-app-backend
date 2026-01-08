package com.banking.repository;

import com.banking.entity.AccountHolder;
import com.banking.entity.Account;
import com.banking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountHolderRepository extends JpaRepository<AccountHolder, Long> {
    List<AccountHolder> findByAccount(Account account);
    List<AccountHolder> findByUser(User user);
    Optional<AccountHolder> findByAccountAndUser(Account account, User user);
}

