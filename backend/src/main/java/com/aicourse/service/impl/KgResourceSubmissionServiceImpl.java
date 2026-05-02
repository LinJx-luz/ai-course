package com.aicourse.service.impl;

import com.aicourse.entity.KgResourceSubmission;
import com.aicourse.mapper.KgResourceSubmissionMapper;
import com.aicourse.service.KgResourceSubmissionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KgResourceSubmissionServiceImpl extends ServiceImpl<KgResourceSubmissionMapper, KgResourceSubmission> implements KgResourceSubmissionService {

    @Autowired
    private KgResourceSubmissionMapper submissionMapper;

    @Override
    public List<KgResourceSubmission> getByStatus(Integer status) {
        return submissionMapper.getByStatus(status);
    }

    @Override
    public List<KgResourceSubmission> getAllWithKnowledgePointName() {
        return submissionMapper.getAllWithKnowledgePointName();
    }

    @Override
    public List<KgResourceSubmission> getApprovedByKnowledgePointId(Long knowledgePointId) {
        return submissionMapper.getApprovedByKnowledgePointId(knowledgePointId);
    }

    @Override
    public boolean submitResource(Long userId, String userName, KgResourceSubmission submission) {
        submission.setUserId(userId);
        submission.setUserName(userName);
        submission.setStatus(0);
        submission.setCreateTime(LocalDateTime.now());
        submission.setUpdateTime(LocalDateTime.now());
        return save(submission);
    }

    @Override
    public boolean reviewResource(Long reviewerId, String reviewerName, Long submissionId, Integer status, String comment) {
        KgResourceSubmission submission = getById(submissionId);
        if (submission == null) {
            return false;
        }
        submission.setReviewerId(reviewerId);
        submission.setReviewerName(reviewerName);
        submission.setStatus(status);
        submission.setReviewComment(comment);
        submission.setUpdateTime(LocalDateTime.now());
        return updateById(submission);
    }
}