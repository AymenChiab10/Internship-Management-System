package com.iit.internship.service.strategy;

import com.iit.internship.entity.enums.InternshipStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class InternshipStatusStrategyRegistry {

    private final Map<InternshipStatus, InternshipStatusStrategy> strategies;

    public InternshipStatusStrategyRegistry(List<InternshipStatusStrategy> strategies) {
        EnumMap<InternshipStatus, InternshipStatusStrategy> byStatus = new EnumMap<>(InternshipStatus.class);
        for (InternshipStatusStrategy strategy : strategies) {
            InternshipStatusStrategy previous = byStatus.put(strategy.status(), strategy);
            if (previous != null) {
                throw new IllegalStateException("Plusieurs strategies sont definies pour " + strategy.status());
            }
        }
        this.strategies = Map.copyOf(byStatus);
    }

    public InternshipStatusStrategy forStatus(InternshipStatus status) {
        InternshipStatusStrategy strategy = strategies.get(status);
        if (strategy == null) {
            throw new IllegalStateException("Aucune strategie definie pour le statut " + status);
        }
        return strategy;
    }

    public static InternshipStatusStrategyRegistry defaults() {
        return new InternshipStatusStrategyRegistry(List.of(
                new PlannedInternshipStrategy(),
                new InProgressInternshipStrategy(),
                new CompletedInternshipStrategy(),
                new CancelledInternshipStrategy()
        ));
    }
}
