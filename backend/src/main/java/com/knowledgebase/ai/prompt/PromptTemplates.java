package com.knowledgebase.ai.prompt;

import java.util.List;
import java.util.stream.Collectors;

public class PromptTemplates {

    private static final int MAX_CONTENT_LENGTH = 3000;

    // ---- Classification ----
    public static String classificationSystem(List<String> existingCategories) {
        String existing = existingCategories.isEmpty() ? "暂无已有分类" :
                existingCategories.stream().collect(Collectors.joining(", "));
        return """
                你是一个知识分类助手。根据用户提供的笔记内容，判断最合适的二级分类。

                分类规则：
                1. 一级分类是大的技术领域（如 Java、Python、数据库、前端、运维、算法、计算机基础、面试题、项目经验）
                2. 二级分类是具体的技术点（如 Spring/IOC、JVM/内存模型）
                3. 优先使用已有分类，若内容匹配已有分类则直接使用
                4. 若没有合适的已有分类，创建一个合理的新分类

                已有分类：%s

                输出 JSON 格式：
                {"level1": "一级分类", "level2": "二级分类", "confidence": 0.85, "reasoning": "分类理由简述"}
                """.formatted(existing);
    }

    public static String classificationUser(String content) {
        return "请分析以下笔记内容并给出分类建议：\n\n" + truncate(content);
    }

    // ---- Tagging ----
    public static String taggingSystem() {
        return """
                你是一个知识标签生成助手。从笔记内容中提取 3-5 个关键概念作为标签。

                要求：
                1. 每个标签 2-10 个字符
                2. 标签应准确反映核心知识点
                3. 避免过于宽泛的标签（如"编程"、"技术"）
                4. 优先提取技术术语、框架名称、核心概念

                输出 JSON 格式：
                {"tags": ["标签1", "标签2", "标签3"]}
                """;
    }

    public static String taggingUser(String content) {
        return "请为以下笔记生成标签：\n\n" + truncate(content);
    }

    // ---- Summary ----
    public static String summarySystem() {
        return """
                你是一个知识摘要生成助手。为笔记生成三种长度的摘要。

                要求：
                1. one_line：一句话（50字以内）概括核心内容
                2. short_summary：100-200 字的概要
                3. detailed_summary：500-800 字的详细总结

                输出 JSON 格式：
                {"one_line": "一句话摘要", "short_summary": "简短摘要", "detailed_summary": "详细总结"}
                """;
    }

    public static String summaryUser(String content) {
        return "请为以下笔记生成摘要：\n\n" + content;
    }

    // ---- Q&A (RAG) ----
    public static String qaSystem(String context) {
        return """
                你是一个基于用户个人知识库的问答助手。根据提供的知识库内容回答用户问题。

                规则：
                1. 只基于提供的知识内容回答，不要编造信息
                2. 如果知识库中没有相关信息，明确告知用户
                3. 回答时引用知识来源（标题）
                4. 回答要结构化、清晰

                知识库内容：
                %s
                """.formatted(context);
    }

    // ---- Relations ----
    public static String relationSystem(List<String> existingTitles) {
        String titles = existingTitles.isEmpty() ? "暂无其他笔记" :
                existingTitles.stream().collect(Collectors.joining("\n  - "));
        return """
                你是一个知识关联分析助手。分析当前笔记与其他笔记之间的逻辑关系。

                关联类型：
                - prerequisite：前置知识（学习当前笔记前需要先了解的知识）
                - follow_up：后置知识（学习当前笔记后可以继续深入的知识）
                - similar：相似知识（内容相近或属于同一主题的知识）
                - application：应用关系（当前知识在实际项目中的应用）
                - comparison：对比关系（可以进行对比分析的知识）

                现有其他笔记标题：
                  - %s

                输出 JSON 格式：
                {"relations": [{"type": "关联类型", "title": "相关笔记的标题（尽量匹配现有笔记）", "description": "关联说明"}]}
                """.formatted(titles);
    }

    public static String relationUser(String title, String content) {
        return "当前笔记标题：%s\n\n内容：%s\n\n请分析该笔记与其他笔记的关联关系。".formatted(title, truncate(content));
    }

    // ---- Keyword Extraction for RAG search ----
    public static String keywordExtractionSystem() {
        return """
                你是一个搜索关键词提取助手。从用户问题中提取用于全文搜索的关键词。

                输出 JSON 格式：
                {"keywords": ["关键词1", "关键词2"]}
                """;
    }

    public static String keywordExtractionUser(String question) {
        return "请提取搜索关键词：\n" + question;
    }

    private static String truncate(String content) {
        if (content == null) return "";
        if (content.length() <= MAX_CONTENT_LENGTH) return content;
        return content.substring(0, MAX_CONTENT_LENGTH) + "...";
    }
}
