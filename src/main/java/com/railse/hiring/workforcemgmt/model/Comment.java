package com.railse.hiring.workforcemgmt.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private String author;
    private String text;
    private LocalDateTime timestamp;
}
