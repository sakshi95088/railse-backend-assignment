// src/main/java/com/railse/hiring/workforcemgmt/dto/CommentDto.java
package com.railse.hiring.workforcemgmt.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentDto {
    private Long id;
    private String author;
    private String content;
    private LocalDateTime createdAt;
}