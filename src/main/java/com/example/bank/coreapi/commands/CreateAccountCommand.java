package com.example.bank.coreapi.commands;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.math.BigDecimal;

public record CreateAccountCommand(
    @TargetAggregateIdentifier 
    String accountId,
    
    @Min(value = 0, message = "Initial balance must be zero or positive") 
    BigDecimal initialBalance,
    
    @NotBlank(message = "Owner name is required") 
    String ownerName
) {}
