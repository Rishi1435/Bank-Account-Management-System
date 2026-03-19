package com.example.bank.api;

import com.example.bank.api.dto.Requests;
import com.example.bank.command.BankAccount;
import com.example.bank.coreapi.commands.CloseAccountCommand;
import com.example.bank.coreapi.commands.CreateAccountCommand;
import com.example.bank.coreapi.commands.DepositMoneyCommand;
import com.example.bank.coreapi.commands.WithdrawMoneyCommand;
import com.example.bank.coreapi.events.AccountClosedEvent;
import com.example.bank.coreapi.events.AccountCreatedEvent;
import com.example.bank.coreapi.events.MoneyDepositedEvent;
import com.example.bank.coreapi.events.MoneyWithdrawnEvent;
import com.example.bank.query.entity.CurrentAccountView;
import com.example.bank.query.repository.CurrentAccountViewRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.DomainEventStream;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class BankAccountController {

    private final CommandGateway commandGateway;
    private final CurrentAccountViewRepository currentAccountViewRepository;
    private final EventStore eventStore;

    @PostMapping
    public ResponseEntity<String> createAccount(@Valid @RequestBody Requests.CreateAccountRequest request) {
        String accountId = UUID.randomUUID().toString();
        CreateAccountCommand command = new CreateAccountCommand(
                accountId,
                request.initialBalance(),
                request.ownerName()
        );
        commandGateway.sendAndWait(command);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(accountId)
                .toUri();

        return ResponseEntity.created(location).body(accountId);
    }

    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<Void> deposit(@PathVariable String accountId, @Valid @RequestBody Requests.DepositRequest request) {
        verifyAccountExists(accountId);
        commandGateway.sendAndWait(new DepositMoneyCommand(accountId, request.amount()));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<Void> withdraw(@PathVariable String accountId, @Valid @RequestBody Requests.WithdrawRequest request) {
        verifyAccountExists(accountId);
        commandGateway.sendAndWait(new WithdrawMoneyCommand(accountId, request.amount()));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{accountId}/close")
    public ResponseEntity<Void> close(@PathVariable String accountId) {
        verifyAccountExists(accountId);
        commandGateway.sendAndWait(new CloseAccountCommand(accountId));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<CurrentAccountView> getAccount(@PathVariable String accountId) {
        return currentAccountViewRepository.findById(accountId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{accountId}/events")
    public ResponseEntity<List<Map<String, Object>>> getAccountEvents(@PathVariable String accountId) {
        verifyEventsExist(accountId);
        DomainEventStream eventStream = eventStore.readEvents(accountId);
        List<Map<String, Object>> events = eventStream.asStream()
                .map(msg -> Map.of(
                        "type", msg.getPayloadType().getSimpleName(),
                        "payload", msg.getPayload()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{accountId}/balance-at/{timestamp}")
    public ResponseEntity<Map<String, Object>> getBalanceAt(
            @PathVariable String accountId,
            @PathVariable String timestamp) {

        verifyEventsExist(accountId);
        Instant targetInstant = Instant.parse(timestamp);
        DomainEventStream eventStream = eventStore.readEvents(accountId);

        BankAccount account = new BankAccount();

        eventStream.asStream()
                .filter(msg -> msg.getTimestamp().isBefore(targetInstant) || msg.getTimestamp().equals(targetInstant))
                .forEach(msg -> {
                    Object payload = msg.getPayload();
                    if (payload instanceof AccountCreatedEvent e) {
                        account.on(e);
                    } else if (payload instanceof MoneyDepositedEvent e) {
                        account.on(e);
                    } else if (payload instanceof MoneyWithdrawnEvent e) {
                        account.on(e);
                    } else if (payload instanceof AccountClosedEvent e) {
                        account.on(e);
                    }
                });

        return ResponseEntity.ok(Map.of(
                "accountId", accountId,
                "balanceAsOf", timestamp,
                "balance", account.getBalance() // To access this we need to add a getter to BankAccount. Wait. Let's fix that.
        ));
    }
    
    // We can just use reflections to get the balance or add a getter in BankAccount or rebuild just the balance here.
    // Rebuilding just the balance here is safer than modifying aggregate for a query. But since BankAccount is our aggregate we can add getters to it. Let's rebuild here locally to avoid modifying BankAccount just for this.
    // Oh I already used BankAccount. Let's just create a local state builder since it's simpler. I will overwrite this file next to add a getter to BankAccount or fix this locally.

    private void verifyAccountExists(String accountId) {
        if (!currentAccountViewRepository.existsById(accountId)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
        }
    }
    
    private void verifyEventsExist(String accountId) {
        try {
            eventStore.readEvents(accountId).peek();
        } catch (org.axonframework.eventsourcing.eventstore.EventStoreException e) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Account events not found");
        }
    }
}
