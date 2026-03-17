package com.example.bank.coreapi.events;

import java.math.BigDecimal;

public record MoneyDepositedEvent(
    String accountId,
    BigDecimal amount
) {}
