package com.knowledgebase.modules.archive.controller;

import com.knowledgebase.common.response.Result;
import com.knowledgebase.common.util.SecurityUtils;
import com.knowledgebase.modules.archive.service.ArchiveService;
import com.knowledgebase.modules.archive.vo.ArchiveMonthVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/archive")
@RequiredArgsConstructor
public class ArchiveController {

    private final ArchiveService archiveService;

    @GetMapping
    public Result<List<ArchiveMonthVO>> list() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(archiveService.getArchive(userId));
    }

    @GetMapping("/notes")
    public Result<ArchiveMonthVO> monthNotes(@RequestParam int year, @RequestParam int month) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(archiveService.getMonthNotes(userId, year, month));
    }
}
