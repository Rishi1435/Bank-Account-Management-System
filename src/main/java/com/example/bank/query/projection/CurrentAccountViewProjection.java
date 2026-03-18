package com.example.bank.query.projection;

import com.example.bank.coreapi.enums.AccountStatus;
import com.example.bank.coreapi.events.AccountClosedEvent;
import com.example.bank.coreapi.events.AccountCreatedEvent;
import com.example.bank.coreapi.events.MoneyDepositedEvent;
import com.example.bank.coreapi.events.MoneyWithdrawnEvent;
import com.example.bank.query.entity.CurrentAccountView;
import com.example.bank.query.repository.CurrentAccountViewRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ProcessingGroup("account-views")
public class CurrentAccountViewProjection {

    private final CurrentAccountViewRepository repository;

    @EventHandler
    public void on(AccountCreatedEvent event) {
        CurrentAccountView view = new CurrentAccountView(
                event.accountId(),
                event.ownerName(),
                event.initialBalance(),
                AccountStatus.ACTIVE
        );
        repository.save(view);
    }

    @EventHandler
    public void on(MoneyDepositedEvent event) {
        repository.findById(event.accountId()).ifPresent(view -> {
            view.setBalance(view.getBalance().add(event.amount()));
            repository.save(view);
        });
    }

    @EventHandler
    public void on(MoneyWithdrawnEvent event) {
        repository.findById(event.accountId()).ifPresent(view -> {
            view.setBalance(view.getBalance().subtract(event.amount()));
            repository.save(view);
        });
    }

    @EventHandler
    public void on(AccountClosedEvent event) {
        repository.findById(event.accountId()).ifPresent(view -> {
            view.setStatus(AccountStatus.CLOSED);
            repository.save(view);
        });
    }
}
