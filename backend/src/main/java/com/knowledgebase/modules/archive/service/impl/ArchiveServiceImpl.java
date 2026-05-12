package com.knowledgebase.modules.archive.service.impl;

import com.knowledgebase.modules.archive.service.ArchiveService;
import com.knowledgebase.modules.archive.vo.ArchiveMonthVO;
import com.knowledgebase.modules.category.entity.Category;
import com.knowledgebase.modules.category.mapper.CategoryMapper;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArchiveServiceImpl implements ArchiveService {

    private final NoteMapper noteMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public List<ArchiveMonthVO> getArchive(Long userId) {
        List<Map<String, Object>> rows = noteMapper.countByMonth(userId);
        List<ArchiveMonthVO> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            result.add(ArchiveMonthVO.builder()
                    .year(((Number) row.get("year")).intValue())
                    .month(((Number) row.get("month")).intValue())
                    .count(((Number) row.get("count")).intValue())
                    .build());
        }
        return result;
    }

    @Override
    public ArchiveMonthVO getMonthNotes(Long userId, int year, int month) {
        List<Note> notes = noteMapper.findByMonth(userId, year, month);
        Map<Long, String> catMap = categoryMapper.selectBatchIds(
                notes.stream().map(Note::getCategoryId)
                        .filter(id -> id != null)
                        .distinct()
                        .collect(Collectors.toList()))
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getCategoryName));

        List<ArchiveMonthVO.ArchiveNoteVO> noteVOs = notes.stream()
                .map(n -> ArchiveMonthVO.ArchiveNoteVO.builder()
                        .id(n.getId())
                        .title(n.getTitle())
                        .categoryName(catMap.get(n.getCategoryId()))
                        .createTime(n.getCreateTime())
                        .build())
                .collect(Collectors.toList());

        return ArchiveMonthVO.builder()
                .year(year)
                .month(month)
                .count(notes.size())
                .notes(noteVOs)
                .build();
    }
}
