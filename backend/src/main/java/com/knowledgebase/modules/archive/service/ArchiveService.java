package com.knowledgebase.modules.archive.service;

import com.knowledgebase.modules.archive.vo.ArchiveMonthVO;

import java.util.List;

public interface ArchiveService {
    List<ArchiveMonthVO> getArchive(Long userId);
    ArchiveMonthVO getMonthNotes(Long userId, int year, int month);
}
