package com.example.bank.query.repository;

import com.example.bank.query.entity.CurrentAccountView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CurrentAccountViewRepository extends JpaRepository<CurrentAccountView, String> {
}
