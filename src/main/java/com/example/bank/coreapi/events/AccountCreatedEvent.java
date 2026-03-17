package com.example.bank.coreapi.events;

import java.math.BigDecimal;

public record AccountCreatedEvent(
    String accountId,
    BigDecimal initialBalance,
    String ownerName
) {}
