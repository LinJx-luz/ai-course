package com.aicourse.service;

import com.aicourse.entity.KgResourceSubmission;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface KgResourceSubmissionService extends IService<KgResourceSubmission> {

    List<KgResourceSubmission> getByStatus(Integer status);

    List<KgResourceSubmission> getAllWithKnowledgePointName();

    List<KgResourceSubmission> getApprovedByKnowledgePointId(Long knowledgePointId);

    boolean submitResource(Long userId, String userName, KgResourceSubmission submission);

    boolean reviewResource(Long reviewerId, String reviewerName, Long submissionId, Integer status, String comment);
}