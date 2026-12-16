
package com.collabspace.repository;

import com.collabspace.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findAllByNameIgnoreCase(String name);

    @Modifying
    @Query("""
        UPDATE Employee e
        SET e.workload = :workload
        WHERE LOWER(TRIM(e.name)) = LOWER(TRIM(:name))
    """)
    int updateWorkload(
            @Param("name") String name,
            @Param("workload") int workload
    );
}
