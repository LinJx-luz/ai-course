package com.aicourse.dto;

import lombok.Data;

@Data
public class CodeRunRequest {
    private String language;
    private String code;
}
