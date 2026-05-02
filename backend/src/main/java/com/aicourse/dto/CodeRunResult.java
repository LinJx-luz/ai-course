package com.aicourse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeRunResult {
    private Boolean success;
    private String output;
    private String error;
    private Long executionTime;

    public static CodeRunResult success(String output, Long executionTime) {
        return new CodeRunResult(true, output, null, executionTime);
    }

    public static CodeRunResult error(String error) {
        return new CodeRunResult(false, null, error, 0L);
    }
}
