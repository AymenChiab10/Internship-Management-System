package com.iit.internship.repository;

import com.iit.internship.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Company> findAllByOrderByNameAsc();

    @Query("""
            SELECT c FROM Company c
            WHERE (:keyword IS NULL OR :keyword = ''
                OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(c.sector) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(c.city) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY c.name ASC
            """)
    Page<Company> search(@Param("keyword") String keyword, Pageable pageable);
}

