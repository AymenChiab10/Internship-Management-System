package com.iit.internship.service.strategy;

import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.repository.InternshipStepRepository;

/** Status-specific lifecycle rules for internships. */
public interface InternshipStatusStrategy {

    InternshipStatus status();

    boolean canBeCreated();

    boolean canBeDeleted();

    default void validateUpdate(Long internshipId, InternshipStepRepository stepRepository) {
        // Most statuses have no extra validation at this point.
    }
}
