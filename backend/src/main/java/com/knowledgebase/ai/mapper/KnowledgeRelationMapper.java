package com.knowledgebase.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgebase.ai.entity.KnowledgeRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface KnowledgeRelationMapper extends BaseMapper<KnowledgeRelationEntity> {

    @Select("SELECT COUNT(*) FROM knowledge_relation kr " +
            "INNER JOIN note n ON kr.source_note_id = n.id " +
            "WHERE kr.deleted = 0 AND n.deleted = 0 AND n.user_id = #{userId}")
    Long countByUserId(@Param("userId") Long userId);

    @Select("SELECT kr.relation_type AS relationType, kr.target_note_id AS targetNoteId, " +
            "n.title AS targetTitle FROM knowledge_relation kr " +
            "INNER JOIN note n ON kr.target_note_id = n.id " +
            "WHERE kr.source_note_id = #{noteId} AND kr.deleted = 0 AND n.deleted = 0")
    List<Map<String, Object>> findBySourceNoteId(@Param("noteId") Long noteId);
}
