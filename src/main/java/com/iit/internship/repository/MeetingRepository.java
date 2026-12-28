package com.iit.internship.repository;

import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.enums.MeetingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.Collection;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    @EntityGraph(attributePaths = {"teacher", "internship"})
    List<Meeting> findByInternshipIdOrderByScheduledAtDesc(Long internshipId);

    @EntityGraph(attributePaths = {"teacher", "internship"})
    Optional<Meeting> findWithDetailsById(Long id);

    long countByStatus(MeetingStatus status);

    long countByInternshipId(Long internshipId);

    @EntityGraph(attributePaths = {"internship", "teacher"})
    List<Meeting> findByInternshipIdInAndScheduledAtBetweenOrderByScheduledAtAsc(Collection<Long> internshipIds,
                                                                                  LocalDateTime from,
                                                                                  LocalDateTime to);
}

