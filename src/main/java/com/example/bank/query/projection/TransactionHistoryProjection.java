package com.example.bank.query.projection;

import com.example.bank.coreapi.events.AccountCreatedEvent;
import com.example.bank.coreapi.events.MoneyDepositedEvent;
import com.example.bank.coreapi.events.MoneyWithdrawnEvent;
import com.example.bank.query.entity.TransactionHistory;
import com.example.bank.query.repository.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@ProcessingGroup("transaction-history")
public class TransactionHistoryProjection {

    private final TransactionHistoryRepository repository;

    @EventHandler
    public void on(AccountCreatedEvent event, @Timestamp Instant timestamp) {
        TransactionHistory tx = new TransactionHistory(
                null,
                event.accountId(),
                "CREATION",
                event.initialBalance(),
                timestamp
        );
        repository.save(tx);
    }

    @EventHandler
    public void on(MoneyDepositedEvent event, @Timestamp Instant timestamp) {
        TransactionHistory tx = new TransactionHistory(
                null,
                event.accountId(),
                "DEPOSIT",
                event.amount(),
                timestamp
        );
        repository.save(tx);
    }

    @EventHandler
    public void on(MoneyWithdrawnEvent event, @Timestamp Instant timestamp) {
        TransactionHistory tx = new TransactionHistory(
                null,
                event.accountId(),
                "WITHDRAWAL",
                event.amount(),
                timestamp
        );
        repository.save(tx);
    }
}
