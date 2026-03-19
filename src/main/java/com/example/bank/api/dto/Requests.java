package com.example.bank.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class Requests {

    public record CreateAccountRequest(
            @NotNull @DecimalMin("0.0") BigDecimal initialBalance,
            @NotBlank String ownerName
    ) {}

    public record DepositRequest(
            @NotNull @DecimalMin("0.01") BigDecimal amount
    ) {}

    public record WithdrawRequest(
            @NotNull @DecimalMin("0.01") BigDecimal amount
    ) {}
}
