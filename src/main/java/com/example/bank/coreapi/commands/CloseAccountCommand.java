package com.example.bank.coreapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CloseAccountCommand(
    @TargetAggregateIdentifier 
    String accountId
) {}
