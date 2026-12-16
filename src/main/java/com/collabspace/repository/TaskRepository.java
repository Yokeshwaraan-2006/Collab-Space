
package com.collabspace.repository;

import com.collabspace.model.TaskItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<TaskItem, Long> {

    List<TaskItem> findByAssigneeIgnoreCase(String assignee);
}
