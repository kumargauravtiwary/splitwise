package com.splitwise.repository;

import com.splitwise.model.Expense;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryExpenseRepository implements ExpenseRepository {

    private final Map<String, Expense> byId = new LinkedHashMap<>();

    @Override
    public Expense save(Expense expense) {
        byId.put(expense.getId(), expense);
        return expense;
    }

    @Override
    public Optional<Expense> findById(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public List<Expense> findAll() {
        return new ArrayList<>(byId.values());
    }

    @Override
    public List<Expense> findByGroupId(String groupId) {
        return byId.values().stream()
                .filter(expense -> expense.getGroupId().filter(groupId::equals).isPresent())
                .toList();
    }
}
