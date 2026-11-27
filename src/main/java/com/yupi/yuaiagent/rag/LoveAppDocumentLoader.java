package com.yupi.yuaiagent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import org.springframework.ai.document.Document;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 通过MarkDownDocumentReaderConfig文档加载器来指定读取文档的细节，比如说是否读取代码块、引用块等。
 * 特别需要注意的是，还制定了额外的原信息配置，提取文档的文件名作为文档的元信息，可以便于后续知识库实现更精确的检索
 */

@Component
@Slf4j
public class LoveAppDocumentLoader {

    private final ResourcePatternResolver resourcePatternResolver;

    LoveAppDocumentLoader(ResourcePatternResolver resourcePatternResolver){
        this.resourcePatternResolver=resourcePatternResolver;
    }
    public List<Document> loadDocument(){
        List<Document> allDocuments = new ArrayList<>();
        try {
            Resource[] resources = resourcePatternResolver.getResources("classpath:document/*.md");
            for (Resource resource : resources){
                String fileName = resource.getFilename();
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeBlockquote(false)
                        .withIncludeCodeBlock(false)
                        .withAdditionalMetadata("filename",fileName)
                        .build();

                // 1. 创建读取器，传入文件资源和解析配置
                MarkdownDocumentReader reader = new MarkdownDocumentReader(resource,config);
                allDocuments.addAll(reader.get());
            }
        } catch (IOException e) {
            log.error("Markdown文档加载失败",e);
        }

        return allDocuments;
    }

}
