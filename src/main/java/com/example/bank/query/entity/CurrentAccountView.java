package com.example.bank.query.entity;

import com.example.bank.coreapi.enums.AccountStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "current_account_view")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentAccountView {

    @Id
    private String accountId;
    private String ownerName;
    private BigDecimal balance;
    private AccountStatus status;
}
