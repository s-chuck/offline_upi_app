package com.offlineUPI.backend.repository;

import com.offlineUPI.backend.model.entity.Account;
//import lombok.Getter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

//import lombok.*;
import java.util.Optional;
import java.util.UUID;

@Repository

public interface AccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByAccountNumber(String accountNumber);
//    Optional<Account> findByName(String name);
    boolean existsByAccountNumber(String accountNumber);
}
