package com.iit.internship.repository;

import com.iit.internship.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<Student> findWithUserById(Long id);

    @EntityGraph(attributePaths = "user")
    Optional<Student> findByUserId(Long userId);

    @EntityGraph(attributePaths = "user")
    Optional<Student> findByUserEmailIgnoreCase(String email);

    boolean existsByStudentCodeIgnoreCase(String studentCode);

    boolean existsByStudentCodeIgnoreCaseAndIdNot(String studentCode, Long id);

    @EntityGraph(attributePaths = "user")
    List<Student> findAllByOrderByLastNameAscFirstNameAsc();

    @EntityGraph(attributePaths = "user")
    @Query("""
            SELECT s FROM Student s
            WHERE (:keyword IS NULL OR :keyword = ''
                OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.program) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY s.lastName ASC, s.firstName ASC
            """)
    Page<Student> search(@Param("keyword") String keyword, Pageable pageable);
}

