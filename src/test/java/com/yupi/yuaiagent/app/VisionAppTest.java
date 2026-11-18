package com.yupi.yuaiagent.app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.MimeTypeUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
class VisionAppTest {

    @Autowired
    private VisionApp visionApp;

    @Test
    void explainImage() {
        String answer = visionApp.explainImage(
                "图里有什么？请指出一个可核对的颜色或数量。",
                new ClassPathResource("images/sample.jpg"),
                MimeTypeUtils.IMAGE_PNG
        );

        assertNotNull(answer);
        assertFalse(answer.isBlank());
        System.out.println(answer);
    }
}