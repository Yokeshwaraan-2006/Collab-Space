
package com.collabspace.controller;

import com.collabspace.model.Employee;
import com.collabspace.repository.*;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final EmployeeRepository employees;
    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final SalaryQueryRepository queries;

    public DashboardController(
            EmployeeRepository e,
            ProjectRepository p,
            TaskRepository t,
            SalaryQueryRepository q) {

        employees = e;
        projects = p;
        tasks = t;
        queries = q;
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {

        return Map.of(
            "employees", employees.count(),
            "projects", projects.count(),
            "tasks", tasks.count(),
            "openQueries", queries.count()
        );
    }

    @GetMapping("/workload")
    public Map<String, Object> workload() {

        List<Employee> employeeList = employees.findAll();

        int total = employeeList.size();

        int overloaded = 0;
        int balanced = 0;
        int available = 0;

        int totalWorkload = 0;

        List<Map<String, Object>> employeeData =
                new ArrayList<>();

        for (Employee employee : employeeList) {

            int workload = Math.max(
                0,
                Math.min(100, employee.getWorkload())
            );

            totalWorkload += workload;

            if (workload > 80) {
                overloaded++;
            } else if (workload >= 40) {
                balanced++;
            } else {
                available++;
            }

            Map<String, Object> item = new HashMap<>();

            item.put("id", employee.getId());
            item.put("name", employee.getName());
            item.put("department", employee.getDepartment());
            item.put("workload", workload);
            item.put("status", employee.getStatus());

            employeeData.add(item);
        }

        int averageWorkload = total == 0
                ? 0
                : Math.round((float) totalWorkload / total);

        Map<String, Object> result = new HashMap<>();

        result.put("totalEmployees", total);
        result.put("averageWorkload", averageWorkload);
        result.put("overloaded", overloaded);
        result.put("balanced", balanced);
        result.put("available", available);
        result.put("employees", employeeData);

        return result;
    }
}
