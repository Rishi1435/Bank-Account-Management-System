package com.example.bank.coreapi.commands;

import jakarta.validation.constraints.DecimalMin;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.math.BigDecimal;

public record DepositMoneyCommand(
    @TargetAggregateIdentifier 
    String accountId,
    
    @DecimalMin(value = "0.01", message = "Deposit amount must be greater than zero") 
    BigDecimal amount
) {}
