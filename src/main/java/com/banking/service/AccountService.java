package com.banking.service;

import com.banking.entity.Account;
import com.banking.entity.AccountHolder;
import com.banking.entity.User;
import com.banking.repository.AccountRepository;
import com.banking.repository.AccountHolderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AccountHolderRepository accountHolderRepository;

    @Transactional
    public Account createAccount(String accountType) {
        Account account = new Account();
        account.setAccountType(accountType);
        return accountRepository.save(account);
    }

    @Transactional
    public AccountHolder addAccountHolder(Account account, User user, Boolean isPrimary) {
        AccountHolder accountHolder = new AccountHolder(account, user, isPrimary);
        return accountHolderRepository.save(accountHolder);
    }

    public List<AccountHolder> getAccountHoldersByUser(User user) {
        return accountHolderRepository.findByUser(user);
    }

    public List<AccountHolder> getAccountHoldersByAccount(Account account) {
        return accountHolderRepository.findByAccount(account);
    }

    public Account getAccountByUser(User user) {
        List<AccountHolder> holders = accountHolderRepository.findByUser(user);
        if (!holders.isEmpty()) {
            return holders.get(0).getAccount();
        }
        return null;
    }

    public List<User> getJointHolders(User primaryUser) {
        List<AccountHolder> holders = accountHolderRepository.findByUser(primaryUser);
        if (holders.isEmpty()) {
            return List.of();
        }
        
        Account account = holders.get(0).getAccount();
        List<AccountHolder> allHolders = accountHolderRepository.findByAccount(account);
        
        return allHolders.stream()
                .filter(ah -> !ah.getUser().getId().equals(primaryUser.getId()))
                .map(AccountHolder::getUser)
                .collect(Collectors.toList());
    }
}

