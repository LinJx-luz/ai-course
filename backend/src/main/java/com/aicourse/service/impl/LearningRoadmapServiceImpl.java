package com.aicourse.service.impl;

import com.aicourse.entity.LearningRoadmap;
import com.aicourse.entity.RoadmapTopic;
import com.aicourse.entity.RoadmapItem;
import com.aicourse.mapper.LearningRoadmapMapper;
import com.aicourse.mapper.RoadmapTopicMapper;
import com.aicourse.mapper.RoadmapItemMapper;
import com.aicourse.service.LearningRoadmapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LearningRoadmapServiceImpl implements LearningRoadmapService {

    @Autowired
    private LearningRoadmapMapper roadmapMapper;

    @Autowired
    private RoadmapTopicMapper topicMapper;

    @Autowired
    private RoadmapItemMapper itemMapper;

    @Override
    public List<LearningRoadmap> getActiveRoadmaps() {
        return roadmapMapper.getActiveRoadmaps();
    }

    @Override
    public List<LearningRoadmap> getAllRoadmapsWithTopics() {
        List<LearningRoadmap> roadmaps = roadmapMapper.getAllRoadmaps();
        for (LearningRoadmap roadmap : roadmaps) {
            List<RoadmapTopic> topics = topicMapper.getByRoadmapId(roadmap.getId());
            for (RoadmapTopic topic : topics) {
                topic.setItems(itemMapper.getByTopicId(topic.getId()));
            }
            roadmap.setTopics(topics);
        }
        return roadmaps;
    }

    @Override
    public LearningRoadmap getRoadmapById(Long id) {
        LearningRoadmap roadmap = roadmapMapper.selectById(id);
        if (roadmap != null) {
            List<RoadmapTopic> topics = topicMapper.getByRoadmapId(id);
            for (RoadmapTopic topic : topics) {
                topic.setItems(itemMapper.getByTopicId(topic.getId()));
            }
            roadmap.setTopics(topics);
        }
        return roadmap;
    }

    @Override
    @Transactional
    public boolean saveRoadmap(LearningRoadmap roadmap) {
        roadmap.setCreateTime(LocalDateTime.now());
        roadmap.setUpdateTime(LocalDateTime.now());
        return roadmapMapper.insertRoadmap(roadmap) > 0;
    }

    @Override
    @Transactional
    public boolean updateRoadmap(LearningRoadmap roadmap) {
        roadmap.setUpdateTime(LocalDateTime.now());
        return roadmapMapper.updateRoadmap(roadmap) > 0;
    }

    @Override
    @Transactional
    public boolean deleteRoadmap(Long id) {
        List<RoadmapTopic> topics = topicMapper.getByRoadmapId(id);
        for (RoadmapTopic topic : topics) {
            itemMapper.deleteByTopicId(topic.getId());
        }
        topicMapper.deleteByRoadmapId(id);
        return roadmapMapper.deleteRoadmap(id) > 0;
    }

    @Override
    public List<RoadmapTopic> getTopicsByRoadmapId(Long roadmapId) {
        return topicMapper.getByRoadmapId(roadmapId);
    }

    @Override
    @Transactional
    public boolean saveTopic(RoadmapTopic topic) {
        topic.setCreateTime(LocalDateTime.now());
        topic.setUpdateTime(LocalDateTime.now());
        return topicMapper.insertTopic(topic) > 0;
    }

    @Override
    @Transactional
    public boolean updateTopic(RoadmapTopic topic) {
        topic.setUpdateTime(LocalDateTime.now());
        return topicMapper.updateTopic(topic) > 0;
    }

    @Override
    @Transactional
    public boolean deleteTopic(Long id) {
        itemMapper.deleteByTopicId(id);
        return topicMapper.deleteTopic(id) > 0;
    }

    @Override
    public List<RoadmapItem> getItemsByTopicId(Long topicId) {
        return itemMapper.getByTopicId(topicId);
    }

    @Override
    @Transactional
    public boolean saveItem(RoadmapItem item) {
        item.setCreateTime(LocalDateTime.now());
        item.setUpdateTime(LocalDateTime.now());
        return itemMapper.insertItem(item) > 0;
    }

    @Override
    @Transactional
    public boolean updateItem(RoadmapItem item) {
        item.setUpdateTime(LocalDateTime.now());
        return itemMapper.updateItem(item) > 0;
    }

    @Override
    @Transactional
    public boolean deleteItem(Long id) {
        return itemMapper.deleteItem(id) > 0;
    }
}