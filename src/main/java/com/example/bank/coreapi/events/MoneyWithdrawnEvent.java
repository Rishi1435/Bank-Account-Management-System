package com.example.bank.coreapi.events;

import java.math.BigDecimal;

public record MoneyWithdrawnEvent(
    String accountId,
    BigDecimal amount
) {}
