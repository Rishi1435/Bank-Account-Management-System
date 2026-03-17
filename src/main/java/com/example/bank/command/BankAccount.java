package com.example.bank.command;

import com.example.bank.coreapi.commands.CloseAccountCommand;
import com.example.bank.coreapi.commands.CreateAccountCommand;
import com.example.bank.coreapi.commands.DepositMoneyCommand;
import com.example.bank.coreapi.commands.WithdrawMoneyCommand;
import com.example.bank.coreapi.enums.AccountStatus;
import com.example.bank.coreapi.events.AccountClosedEvent;
import com.example.bank.coreapi.events.AccountCreatedEvent;
import com.example.bank.coreapi.events.MoneyDepositedEvent;
import com.example.bank.coreapi.events.MoneyWithdrawnEvent;
import com.example.bank.coreapi.exceptions.InsufficientFundsException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

@Aggregate(snapshotTriggerDefinition = "bankAccountSnapshotTriggerDefinition")
public class BankAccount {

    @AggregateIdentifier
    private String accountId;
    private BigDecimal balance;
    private AccountStatus status;

    public BankAccount() {
        // Required by Axon
    }

    public BigDecimal getBalance() {
        return this.balance;
    }

    @CommandHandler
    public BankAccount(CreateAccountCommand command) {
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.accountId(),
                command.initialBalance(),
                command.ownerName()
        ));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.accountId();
        this.balance = event.initialBalance();
        this.status = AccountStatus.ACTIVE;
    }

    @CommandHandler
    public void handle(DepositMoneyCommand command) {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot deposit into a closed account");
        }
        AggregateLifecycle.apply(new MoneyDepositedEvent(
                command.accountId(),
                command.amount()
        ));
    }

    @EventSourcingHandler
    public void on(MoneyDepositedEvent event) {
        this.balance = this.balance.add(event.amount());
    }

    @CommandHandler
    public void handle(WithdrawMoneyCommand command) {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot withdraw from a closed account");
        }
        if (this.balance.compareTo(command.amount()) < 0) {
            throw new InsufficientFundsException("Insufficient funds for withdrawal");
        }
        AggregateLifecycle.apply(new MoneyWithdrawnEvent(
                command.accountId(),
                command.amount()
        ));
    }

    @EventSourcingHandler
    public void on(MoneyWithdrawnEvent event) {
        this.balance = this.balance.subtract(event.amount());
    }

    @CommandHandler
    public void handle(CloseAccountCommand command) {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account is already closed");
        }
        if (this.balance.compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Account balance must be zero to close");
        }
        AggregateLifecycle.apply(new AccountClosedEvent(command.accountId()));
    }

    @EventSourcingHandler
    public void on(AccountClosedEvent event) {
        this.status = AccountStatus.CLOSED;
    }
}
