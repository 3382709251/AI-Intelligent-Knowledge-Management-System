package com.knowledgebase.ai.agent;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.knowledgebase.ai.client.DeepSeekClient;
import com.knowledgebase.ai.client.DeepSeekProperties;
import com.knowledgebase.ai.entity.KnowledgeRelationEntity;
import com.knowledgebase.ai.mapper.KnowledgeRelationMapper;
import com.knowledgebase.ai.model.ChatRequest;
import com.knowledgebase.ai.model.RelationResult;
import com.knowledgebase.ai.prompt.PromptTemplates;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RelationAgent {

    private final DeepSeekClient deepSeekClient;
    private final DeepSeekProperties properties;
    private final NoteMapper noteMapper;
    private final KnowledgeRelationMapper relationMapper;

    public List<RelationResult.Relation> detectRelations(Long userId, Long noteId, String title, String content) {
        List<String> existingTitles = noteMapper.selectList(
                new LambdaQueryWrapper<Note>()
                        .eq(Note::getUserId, userId)
                        .ne(Note::getId, noteId))
                .stream()
                .map(Note::getTitle)
                .collect(Collectors.toList());

        if (existingTitles.isEmpty()) {
            return List.of();
        }

        String systemPrompt = PromptTemplates.relationSystem(existingTitles);
        String userPrompt = PromptTemplates.relationUser(title, content);

        ChatRequest request = ChatRequest.of(
                properties.getModel(), systemPrompt, userPrompt,
                properties.getMaxTokens(), properties.getTemperatureClassify(), true);

        RelationResult result = deepSeekClient.chatCompletionWithRetry(request, RelationResult.class);
        return result != null ? result.getRelations() : List.of();
    }

    public void saveRelations(Long sourceNoteId, List<RelationResult.Relation> relations) {
        if (relations == null || relations.isEmpty()) return;

        for (RelationResult.Relation rel : relations) {
            // Try to find matching note by title
            List<Note> matches = noteMapper.selectList(
                    new LambdaQueryWrapper<Note>().eq(Note::getTitle, rel.getTitle()));
            if (!matches.isEmpty()) {
                KnowledgeRelationEntity entity = new KnowledgeRelationEntity();
                entity.setSourceNoteId(sourceNoteId);
                entity.setTargetNoteId(matches.get(0).getId());
                entity.setRelationType(rel.getType());
                relationMapper.insert(entity);
            }
        }
    }
}
