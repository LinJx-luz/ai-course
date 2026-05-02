package com.aicourse.service.impl;

import com.aicourse.service.ImageGenerationService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
public class MockImageGenerationService implements ImageGenerationService {

    private static final List<String> MOCK_IMAGES = Arrays.asList(
            "https://picsum.photos/512/512?random=1",
            "https://picsum.photos/512/512?random=2",
            "https://picsum.photos/512/512?random=3",
            "https://picsum.photos/512/512?random=4",
            "https://picsum.photos/512/512?random=5",
            "https://picsum.photos/512/512?random=6",
            "https://picsum.photos/512/512?random=7",
            "https://picsum.photos/512/512?random=8",
            "https://picsum.photos/512/512?random=9",
            "https://picsum.photos/512/512?random=10"
    );

    private final Random random = new Random();

    @Override
    public String generateImage(String prompt) {
        return generateImage(prompt, 512, 512);
    }

    @Override
    public String generateImage(String prompt, Integer width, Integer height) {
        int index = random.nextInt(MOCK_IMAGES.size());
        return MOCK_IMAGES.get(index);
    }
}
