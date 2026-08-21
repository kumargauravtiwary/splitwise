package com.splitwise.repository;

import com.splitwise.model.Expense;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository {
    Expense save(Expense expense);

    Optional<Expense> findById(String id);

    List<Expense> findAll();

    List<Expense> findByGroupId(String groupId);
}
