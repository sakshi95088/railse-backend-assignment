package com.railse.hiring.workforcemgmt.services;

import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.enums.TaskPriority;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public interface TaskManagementService  {
   List<TaskManagementDto> createTasks(TaskCreateRequest request);
   List<TaskManagementDto> updateTasks(UpdateTaskRequest request);
   String assignByReference(AssignByReferenceRequest request);
   List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request);
   TaskManagementDto findTaskById(Long id);

   List<TaskManagement> fetchTasksBySmartDateRange(LocalDate start, LocalDate end);

   void updatePriority(Long id, TaskPriority priority);

   Optional<TaskManagement> findById(Long id);

   void addActivity(Long id, String s);

   List<TaskManagement> findByPriority(TaskPriority level);


}


