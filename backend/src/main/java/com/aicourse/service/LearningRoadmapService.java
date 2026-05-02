package com.aicourse.service;

import com.aicourse.entity.LearningRoadmap;
import com.aicourse.entity.RoadmapTopic;
import com.aicourse.entity.RoadmapItem;
import java.util.List;

public interface LearningRoadmapService {

    List<LearningRoadmap> getActiveRoadmaps();

    List<LearningRoadmap> getAllRoadmapsWithTopics();

    LearningRoadmap getRoadmapById(Long id);

    boolean saveRoadmap(LearningRoadmap roadmap);

    boolean updateRoadmap(LearningRoadmap roadmap);

    boolean deleteRoadmap(Long id);

    List<RoadmapTopic> getTopicsByRoadmapId(Long roadmapId);

    boolean saveTopic(RoadmapTopic topic);

    boolean updateTopic(RoadmapTopic topic);

    boolean deleteTopic(Long id);

    List<RoadmapItem> getItemsByTopicId(Long topicId);

    boolean saveItem(RoadmapItem item);

    boolean updateItem(RoadmapItem item);

    boolean deleteItem(Long id);
}