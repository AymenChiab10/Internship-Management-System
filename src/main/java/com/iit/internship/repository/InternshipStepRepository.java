package com.iit.internship.repository;

import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.enums.StepStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

public interface InternshipStepRepository extends JpaRepository<InternshipStep, Long> {

    @EntityGraph(attributePaths = {"validatedBy", "internship"})
    List<InternshipStep> findByInternshipIdOrderByOrderIndexAsc(Long internshipId);

    @EntityGraph(attributePaths = {"internship", "validatedBy"})
    Optional<InternshipStep> findWithDetailsById(Long id);

    boolean existsByInternshipIdAndOrderIndex(Long internshipId, Integer orderIndex);

    long countByInternshipId(Long internshipId);

    long countByInternshipIdAndStatus(Long internshipId, StepStatus status);

    long countByStatus(StepStatus status);

    @EntityGraph(attributePaths = {"internship"})
    List<InternshipStep> findByInternshipIdInAndStatusInOrderByDueDateAsc(Collection<Long> internshipIds,
                                                                           Collection<StepStatus> statuses);
}

