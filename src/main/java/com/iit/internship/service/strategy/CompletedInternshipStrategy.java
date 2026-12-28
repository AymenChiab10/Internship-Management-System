package com.iit.internship.service.strategy;

import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.StepStatus;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.repository.InternshipStepRepository;
import org.springframework.stereotype.Component;

@Component
public class CompletedInternshipStrategy implements InternshipStatusStrategy {

    @Override
    public InternshipStatus status() {
        return InternshipStatus.COMPLETED;
    }

    @Override
    public boolean canBeCreated() {
        return false;
    }

    @Override
    public boolean canBeDeleted() {
        return false;
    }

    @Override
    public void validateUpdate(Long internshipId, InternshipStepRepository stepRepository) {
        long totalSteps = stepRepository.countByInternshipId(internshipId);
        if (totalSteps == 0) {
            throw new BusinessRuleException("Un stage ne peut pas etre cloture sans etape de progression.");
        }

        long validatedSteps = stepRepository.countByInternshipIdAndStatus(internshipId, StepStatus.VALIDATED);
        if (validatedSteps < totalSteps) {
            throw new BusinessRuleException(
                    "Impossible de cloturer le stage : toutes les etapes doivent etre validees ("
                            + validatedSteps + "/" + totalSteps + ")."
            );
        }
    }
}
