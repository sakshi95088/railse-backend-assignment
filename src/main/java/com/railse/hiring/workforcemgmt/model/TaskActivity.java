package com.railse.hiring.workforcemgmt.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskActivity {
    private Long id;
    private Long taskId;
    private String description;
    private LocalDateTime createdAt;
}