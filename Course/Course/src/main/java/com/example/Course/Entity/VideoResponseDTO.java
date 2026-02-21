package com.example.Course.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VideoResponseDTO {

    private Long videoId;
    private String title;
    private Integer sequenceNumber;
    private boolean unlocked;
    private boolean completed;
}