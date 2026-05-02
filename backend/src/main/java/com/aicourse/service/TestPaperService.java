package com.aicourse.service;

import com.aicourse.entity.TestPaper;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface TestPaperService extends IService<TestPaper> {

    TestPaper createPaper(Long userId, Long categoryId, int choiceCount, int judgeCount, int essayCount);

    TestPaper getPaperWithAnswers(Long paperId);

    List<TestPaper> getUserPapers(Long userId);

    TestPaper getLatestPaper(Long userId, Long categoryId);

    void submitPaper(Long paperId, Map<Long, String> answers);

    void gradePaper(Long paperId);

    Map<String, Object> getPaperStatistics(Long paperId);
}
