package com.example.detox.account;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

interface Accounts extends JpaRepository<Account, Long> {
    Optional<Account> findByLoginId(String loginId);
}
