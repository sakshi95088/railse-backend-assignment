package com.railse.hiring.workforcemgmt.service.impl;

import com.railse.hiring.workforcemgmt.common.exception.ResourceNotFoundException;
import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.mapper.ITaskManagementMapper;
//import com.railse.hiring.workforcemgmt.model.TaskActivity;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.enums.TaskPriority;
import com.railse.hiring.workforcemgmt.model.enums.TaskStatus;
//import com.railse.hiring.workforcemgmt.repository.TaskActivityRepository;
import com.railse.hiring.workforcemgmt.repository.TaskRepository;
import com.railse.hiring.workforcemgmt.services.TaskManagementService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import com.railse.hiring.workforcemgmt.dto.Activity;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final ITaskManagementMapper taskMapper;
//    private final TaskActivityRepository taskActivityRepository;
private final Map<Long, TaskManagement> taskStore = new ConcurrentHashMap<>();


    @Autowired
    public TaskManagementServiceImpl(TaskRepository taskRepository, ITaskManagementMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }


    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest createRequest) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : createRequest.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");
            createdTasks.add(taskRepository.save(newTask));
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public List<TaskManagementDto> updateTasks(UpdateTaskRequest updateRequest) {
        List<TaskManagement> updatedTasks = new ArrayList<>();
        for (UpdateTaskRequest.RequestItem item : updateRequest.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));

            if (item.getTaskStatus() != null) {
                task.setStatus(item.getTaskStatus());
            }
            if (item.getDescription() != null) {
                task.setDescription(item.getDescription());
            }
            updatedTasks.add(taskRepository.save(task));
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override
    public String assignByReference(AssignByReferenceRequest request) {

        List<TaskManagement> tasks = taskRepository.findByReferenceIdAndReferenceType(
                request.getReferenceId(), request.getReferenceType()
        );
        // Mark existing tasks as CANCELLED
        for (TaskManagement task : tasks) {
            task.setStatus(TaskStatus.CANCELLED);
            taskRepository.save(task);
        }
        // Assign new task(s) to the new assignee
        for (TaskManagement oldTask : tasks) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(oldTask.getReferenceId());
            newTask.setReferenceType(oldTask.getReferenceType());
            newTask.setTask(oldTask.getTask());
            newTask.setAssigneeId(request.getAssigneeId());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setPriority(oldTask.getPriority());
            newTask.setTaskDeadlineTime(oldTask.getTaskDeadlineTime());
            newTask.setDescription("Reassigned task.");
            taskRepository.save(newTask);
        }
        return "Tasks reassigned and old tasks cancelled.";
    }

@Override
public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
    List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(request.getAssigneeIds());

    long startMillis;
    long endMillis;

    Object startDate = request.getStartDate();
    Object endDate = request.getEndDate();

    if (startDate instanceof LocalDate && endDate instanceof LocalDate) {
        startMillis = ((LocalDate) startDate).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        endMillis = ((LocalDate) endDate).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    } else if (startDate instanceof Long && endDate instanceof Long) {
        startMillis = (Long) startDate;
        endMillis = (Long) endDate;
    } else {
        throw new IllegalArgumentException("Unsupported date type in TaskFetchByDateRequest");
    }

    List<TaskManagement> filteredTasks = tasks.stream()
            .filter(task -> task.getStatus() != TaskStatus.CANCELLED)
            .filter(task -> {
                LocalDateTime deadline = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(task.getTaskDeadlineTime()),
                        ZoneId.systemDefault()
                );
                LocalDateTime start = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(startMillis),
                        ZoneId.systemDefault()
                );
                LocalDateTime end = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(endMillis),
                        ZoneId.systemDefault()
                );
                return !deadline.isBefore(start) && !deadline.isAfter(end);
            })
            .collect(Collectors.toList());

    return taskMapper.modelListToDtoList(filteredTasks);
}


//    @Override
//    public void logActivity(Long taskId, String description) {
//        TaskActivity activity = new TaskActivity();
//        activity.setTaskId(taskId);
//        activity.setDescription(description);
//        activity.setCreatedAt(LocalDateTime.now());
//        taskActivityRepository.save(activity);
//    }

//   private TaskDto toTaskDto(TaskManagement task) {
//       List<TaskActivity> activities = taskActivityRepository.findByTaskIdOrderByCreatedAtAsc(task.getId());
//       List<String> activityHistory = activities.stream()
//               .map(TaskActivity::getDescription)
//               .collect(Collectors.toList());
//       // TODO: Map comments if available, else keep as empty list
//       return new TaskDto(
//               task.getId(),
//               task.getTitle(), // Add the title here
//               task.getStatus().name(),
//               task.getPriority(),
//               Collections.emptyList(), // comments mapping here
//               activityHistory
//       );
//   }

    @Override
    public List<TaskManagement> fetchTasksBySmartDateRange(LocalDate start, LocalDate end) {
        return taskStore.values().stream()
                .filter(task ->
                        (task.getStartDate() != null &&
                                task.getStartDate().compareTo(start) >= 0 &&
                                task.getStartDate().compareTo(end) <= 0)
                                ||
                                (task.getStartDate() != null &&
                                        task.getStartDate().isBefore(start) &&
                                        task.getStatus() == TaskStatus.ACTIVE)
                )
                .collect(Collectors.toList());
    }

    @Override
    public void updatePriority(Long taskId, TaskPriority priority) {
        TaskManagement task = findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        task.setPriority(priority);
        addActivity(taskId, "Priority changed to " + priority);
    }

    @Override
    public Optional<TaskManagement> findById(Long id) {
        return Optional.ofNullable(taskStore.get(id));
    }

    @Override
    public void addActivity(Long taskId, String message) {
        TaskManagement task = findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        task.getActivityHistory().add(new Activity(message, LocalDateTime.now()));
    }




    @Override
    public List<TaskManagement> findByPriority(TaskPriority level) {
        return taskStore.values().stream()
                .filter(task -> level.equals(task.getPriority()))
                .collect(Collectors.toList());
    }


}
