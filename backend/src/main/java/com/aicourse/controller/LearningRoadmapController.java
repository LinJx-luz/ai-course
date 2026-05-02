package com.aicourse.controller;

import com.aicourse.entity.LearningRoadmap;
import com.aicourse.entity.RoadmapTopic;
import com.aicourse.entity.RoadmapItem;
import com.aicourse.service.LearningRoadmapService;
import com.aicourse.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/kg/roadmap")
public class LearningRoadmapController {

    @Autowired
    private LearningRoadmapService roadmapService;

    @GetMapping("/public")
    public Result<List<LearningRoadmap>> getPublicRoadmaps() {
        List<LearningRoadmap> roadmaps = roadmapService.getActiveRoadmaps();
        for (LearningRoadmap roadmap : roadmaps) {
            List<RoadmapTopic> topics = roadmapService.getTopicsByRoadmapId(roadmap.getId());
            for (RoadmapTopic topic : topics) {
                topic.setItems(roadmapService.getItemsByTopicId(topic.getId()));
            }
            roadmap.setTopics(topics);
        }
        return Result.success(roadmaps);
    }

    @GetMapping("/all")
    public Result<List<LearningRoadmap>> getAllRoadmaps() {
        return Result.success(roadmapService.getAllRoadmapsWithTopics());
    }

    @GetMapping("/{id}")
    public Result<LearningRoadmap> getRoadmapById(@PathVariable Long id) {
        return Result.success(roadmapService.getRoadmapById(id));
    }

    @PostMapping
    public Result<Void> saveRoadmap(@RequestBody LearningRoadmap roadmap) {
        boolean success = roadmapService.saveRoadmap(roadmap);
        if (success) {
            return Result.success("保存成功", null);
        }
        return Result.error("保存失败");
    }

    @PutMapping
    public Result<Void> updateRoadmap(@RequestBody LearningRoadmap roadmap) {
        boolean success = roadmapService.updateRoadmap(roadmap);
        if (success) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRoadmap(@PathVariable Long id) {
        boolean success = roadmapService.deleteRoadmap(id);
        if (success) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }

    @GetMapping("/{id}/topics")
    public Result<List<RoadmapTopic>> getTopics(@PathVariable Long id) {
        return Result.success(roadmapService.getTopicsByRoadmapId(id));
    }

    @PostMapping("/topic")
    public Result<Void> saveTopic(@RequestBody RoadmapTopic topic) {
        boolean success = roadmapService.saveTopic(topic);
        if (success) {
            return Result.success("保存成功", null);
        }
        return Result.error("保存失败");
    }

    @PutMapping("/topic")
    public Result<Void> updateTopic(@RequestBody RoadmapTopic topic) {
        boolean success = roadmapService.updateTopic(topic);
        if (success) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/topic/{id}")
    public Result<Void> deleteTopic(@PathVariable Long id) {
        boolean success = roadmapService.deleteTopic(id);
        if (success) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }

    @GetMapping("/topic/{id}/items")
    public Result<List<RoadmapItem>> getItems(@PathVariable Long id) {
        return Result.success(roadmapService.getItemsByTopicId(id));
    }

    @PostMapping("/item")
    public Result<Void> saveItem(@RequestBody RoadmapItem item) {
        boolean success = roadmapService.saveItem(item);
        if (success) {
            return Result.success("保存成功", null);
        }
        return Result.error("保存失败");
    }

    @PutMapping("/item")
    public Result<Void> updateItem(@RequestBody RoadmapItem item) {
        boolean success = roadmapService.updateItem(item);
        if (success) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/item/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        boolean success = roadmapService.deleteItem(id);
        if (success) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}