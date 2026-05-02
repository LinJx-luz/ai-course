package com.aicourse.service;

import com.aicourse.dto.CodeRunResult;

public interface CodeRunService {
    CodeRunResult runCode(String language, String code);
}
