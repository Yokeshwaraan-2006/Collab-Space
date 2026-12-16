package com.collabspace.repository;

import com.collabspace.model.SalaryQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SalaryQueryRepository extends JpaRepository<SalaryQuery, Long> {
    List<SalaryQuery> findByEmployeeNameIgnoreCaseOrderByCreatedAtDesc(String employeeName);
}
