package com.iit.internship.service.strategy;

import com.iit.internship.entity.enums.InternshipStatus;
import org.springframework.stereotype.Component;

@Component
public class PlannedInternshipStrategy implements InternshipStatusStrategy {

    @Override
    public InternshipStatus status() {
        return InternshipStatus.PLANNED;
    }

    @Override
    public boolean canBeCreated() {
        return true;
    }

    @Override
    public boolean canBeDeleted() {
        return true;
    }
}
