package com.knowledgebase.ai.controller;

import com.knowledgebase.ai.agent.*;
import com.knowledgebase.ai.entity.AiSummary;
import com.knowledgebase.ai.mapper.KnowledgeRelationMapper;
import com.knowledgebase.common.response.Result;
import com.knowledgebase.common.util.SecurityUtils;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final ClassificationAgent classificationAgent;
    private final TaggingAgent taggingAgent;
    private final SummaryAgent summaryAgent;
    private final RelationAgent relationAgent;
    private final QaAgent qaAgent;
    private final AiOrchestrator orchestrator;
    private final NoteMapper noteMapper;
    private final KnowledgeRelationMapper relationMapper;

    @PostMapping("/classify/{noteId}")
    public Result<?> classify(@PathVariable Long noteId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Note note = noteMapper.selectById(noteId);
        if (note == null) return Result.error(404, "笔记不存在");
        return Result.success(classificationAgent.classify(userId, note.getTitle(), note.getContent()));
    }

    @PostMapping("/tag/{noteId}")
    public Result<?> tag(@PathVariable Long noteId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Note note = noteMapper.selectById(noteId);
        if (note == null) return Result.error(404, "笔记不存在");
        return Result.success(taggingAgent.generateTags(note.getTitle(), note.getContent()));
    }

    @PostMapping("/summarize/{noteId}")
    public Result<?> summarize(@PathVariable Long noteId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Note note = noteMapper.selectById(noteId);
        if (note == null) return Result.error(404, "笔记不存在");
        var result = summaryAgent.summarize(note.getTitle(), note.getContent());
        summaryAgent.saveSummary(noteId, result);
        return Result.success(result);
    }

    @GetMapping("/summary/{noteId}")
    public Result<AiSummary> getSummary(@PathVariable Long noteId) {
        return Result.success(summaryAgent.getSummary(noteId));
    }

    @PostMapping("/relations/{noteId}")
    public Result<?> generateRelations(@PathVariable Long noteId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Note note = noteMapper.selectById(noteId);
        if (note == null) return Result.error(404, "笔记不存在");
        var relations = relationAgent.detectRelations(userId, noteId, note.getTitle(), note.getContent());
        relationAgent.saveRelations(noteId, relations);
        return Result.success(relations);
    }

    @GetMapping("/relations/{noteId}")
    public Result<List<Map<String, Object>>> getRelations(@PathVariable Long noteId) {
        return Result.success(relationMapper.findBySourceNoteId(noteId));
    }

    @PostMapping("/chat")
    public Result<?> chat(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtils.getCurrentUserId();
        String message = (String) body.get("message");
        var history = body.get("history") != null
                ? ((List<Map<String, String>>) body.get("history")).stream()
                    .map(m -> com.knowledgebase.ai.model.ChatRequest.Message.builder()
                            .role(m.get("role"))
                            .content(m.get("content"))
                            .build())
                    .toList()
                : null;
        return Result.success(qaAgent.answer(userId, message, history));
    }

    @PostMapping("/analyze/{noteId}")
    public Result<String> analyze(@PathVariable Long noteId) {
        Long userId = SecurityUtils.getCurrentUserId();
        orchestrator.analyzeNoteAsync(userId, noteId);
        return Result.success("AI analysis started");
    }
}
