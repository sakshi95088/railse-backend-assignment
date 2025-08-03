package com.railse.hiring.workforcemgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class Activity {
    private String message;
    private LocalDateTime timestamp;
}
