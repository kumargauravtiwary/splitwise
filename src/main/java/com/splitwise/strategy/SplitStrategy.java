package com.splitwise.strategy;

import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Split;

import java.util.List;

public interface SplitStrategy {
    List<Split> calculateSplits(ExpenseRequest request);
}
