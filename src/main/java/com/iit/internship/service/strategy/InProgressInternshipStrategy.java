package com.iit.internship.service.strategy;

import com.iit.internship.entity.enums.InternshipStatus;
import org.springframework.stereotype.Component;

@Component
public class InProgressInternshipStrategy implements InternshipStatusStrategy {

    @Override
    public InternshipStatus status() {
        return InternshipStatus.IN_PROGRESS;
    }

    @Override
    public boolean canBeCreated() {
        return true;
    }

    @Override
    public boolean canBeDeleted() {
        return false;
    }
}
