package com.offlineUPI.backend.runner;


import com.offlineUPI.backend.model.entity.Account;
import com.offlineUPI.backend.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.Optional;

@Component
//So spring should konw ki hn this class exists and be able to manage it.
@RequiredArgsConstructor // To create the constructor automatically
@Slf4j //Professional logger bcs System.out.println() is bad for production.
public class DataLoader implements CommandLineRunner {

    private final AccountRepository accountRepository;
//    public DataLoader(AccountRepository accountRepository){
//        this.accountRepository = accountRepository;
//    } use this if not using @RequiredArgsConstructor.

    @Override
    //It is pure java tells spring that this method already exists in parent class and im overriding it.
    //so inside the CommandLineRunner this run method is already present if we want to change it's implementation we do overide.
    //String... : It tells the arguments maybe one or many
    public void run(String... args) throws Exception{
        log.info("DataLoader started");
        //Creating dummy data to put in the db
        Account alice = Account.builder()
                .accountNumber("alice@upi")
                .accountHolderName("Alice Smith")
                .balance(new BigDecimal("10000.00"))
                .build();

        Account bob = Account.builder()
                .accountNumber("Bob@upi")
                .accountHolderName("Bob Marley")
                .balance(new BigDecimal("100.00"))
                .build();
        //Saving all the dummy data
        accountRepository.save(alice);
        accountRepository.save(bob);
        log.info("Saved Alice and Bob in the database");

        //Checking the date if it exist
        UUID aliceId = alice.getId();
        Optional<Account> foundAlice = accountRepository.findById(aliceId);
        if(foundAlice.isPresent()){
            log.info("Found Alice in the db" );
        }
        UUID bobId = bob.getId();
        Optional<Account> foundBob = accountRepository.findById(bobId);
        if(foundBob.isPresent()){
            log.info("Found Bob in the db");
        }
        Optional<Account> foundCharlie = accountRepository.findByAccountNumber("charlie@upi");
        if(foundCharlie.isEmpty()){
            log.info("Charlie is no one who the fuck is charlie");
        }

        //Checking how many rows are in the db.
        long count = accountRepository.count();
        log.info("The number of people in db are: " + count);

        //Updating the values
        Account updateAlice = accountRepository.findByAccountNumber("alice@upi").orElseThrow();
        updateAlice.setBalance(new BigDecimal("7899.00"));
        accountRepository.save(updateAlice);

        Account balance = accountRepository.findByAccountNumber("alice@upi").orElseThrow();
        log.info(balance.getBalance().toString());
    }
}