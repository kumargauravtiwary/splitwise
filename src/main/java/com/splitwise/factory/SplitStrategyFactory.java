package com.splitwise.factory;

import com.splitwise.model.SplitType;
import com.splitwise.strategy.EqualSplitStrategy;
import com.splitwise.strategy.ExactSplitStrategy;
import com.splitwise.strategy.PercentageSplitStrategy;
import com.splitwise.strategy.ShareSplitStrategy;
import com.splitwise.strategy.SplitStrategy;

import java.util.EnumMap;
import java.util.Map;

public final class SplitStrategyFactory {

    private final Map<SplitType, SplitStrategy> strategies = new EnumMap<>(SplitType.class);

    public SplitStrategyFactory() {
        strategies.put(SplitType.EQUAL, new EqualSplitStrategy());
        strategies.put(SplitType.EXACT, new ExactSplitStrategy());
        strategies.put(SplitType.PERCENTAGE, new PercentageSplitStrategy());
        strategies.put(SplitType.SHARE, new ShareSplitStrategy());
    }

    public SplitStrategy get(SplitType type) {
        SplitStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported split type: " + type);
        }
        return strategy;
    }
}
