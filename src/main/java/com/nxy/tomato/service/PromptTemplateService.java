package com.nxy.tomato.service;

import com.nxy.tomato.entity.Material;
import com.nxy.tomato.entity.Topic;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 写作 Prompt 模板服务
 * 支持热插拔：修改 application.yml 中的 blog.writing-prompt-template 即可更换写作风格
 */
@Slf4j
@Service
public class PromptTemplateService {

    @Value("${blog.writing-prompt-template:}")
    private String promptTemplate;

    /**
     * 生成写作 Prompt
     *
     * @param topic    选题信息
     * @param materials 素材列表
     * @return 完整的写作 prompt
     */
    public String generateWritingPrompt(Topic topic, List<Material> materials) {
        // 构建素材文本
        String materialsText;
        if (materials == null || materials.isEmpty()) {
            materialsText = "（暂无素材，请根据选题自行搜索补充）";
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < materials.size(); i++) {
                Material m = materials.get(i);
                sb.append("### 素材 ").append(i + 1).append(": ").append(m.getTitle()).append("\n");
                sb.append(m.getContent()).append("\n");
                if (m.getUrl() != null) {
                    sb.append("来源: ").append(m.getUrl()).append("\n");
                }
                sb.append("\n");
            }
            materialsText = sb.toString().trim();
        }

        // 替换模板变量
        String prompt = promptTemplate;
        prompt = prompt.replace("{{topicTitle}}", topic.getTitle() != null ? topic.getTitle() : "");
        prompt = prompt.replace("{{topicCategory}}", topic.getCategory() != null ? topic.getCategory() : "");
        prompt = prompt.replace("{{topicSourceUrl}}", topic.getSourceUrl() != null ? topic.getSourceUrl() : "");
        prompt = prompt.replace("{{topicSummary}}", topic.getSummary() != null ? topic.getSummary() : "");
        prompt = prompt.replace("{{materials}}", materialsText);

        return prompt;
    }

    /**
     * 获取原始模板（用于查看/编辑）
     */
    public String getRawTemplate() {
        return promptTemplate;
    }
}
