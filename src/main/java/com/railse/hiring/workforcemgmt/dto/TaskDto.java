// src/main/java/com/railse/hiring/workforcemgmt/dto/TaskDto.java
package com.railse.hiring.workforcemgmt.dto;


import com.railse.hiring.workforcemgmt.model.enums.TaskPriority;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDto {
    private Long id;
    private String title;
    private String status;
    private TaskPriority priority;
    private List<CommentDto> comments;
    private List<String> activityHistory;
}