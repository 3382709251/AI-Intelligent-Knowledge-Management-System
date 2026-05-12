package com.knowledgebase.modules.note.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgebase.modules.note.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface NoteMapper extends BaseMapper<Note> {

    @Select("SELECT n.* FROM note n " +
            "LEFT JOIN note_tag nt ON n.id = nt.note_id " +
            "WHERE n.deleted = 0 AND n.user_id = #{userId} " +
            "AND (#{keyword} IS NULL OR n.title LIKE CONCAT('%', #{keyword}, '%') OR n.content LIKE CONCAT('%', #{keyword}, '%')) " +
            "AND (#{categoryId} IS NULL OR n.category_id = #{categoryId}) " +
            "AND (#{tagId} IS NULL OR nt.tag_id = #{tagId}) " +
            "GROUP BY n.id " +
            "ORDER BY n.update_time DESC")
    List<Note> searchNotes(@Param("userId") Long userId,
                           @Param("keyword") String keyword,
                           @Param("categoryId") Long categoryId,
                           @Param("tagId") Long tagId);

    @Select("SELECT n.* FROM note n " +
            "WHERE n.deleted = 0 AND n.user_id = #{userId} " +
            "AND MATCH(n.title, n.content) AGAINST(#{query} IN BOOLEAN MODE) " +
            "ORDER BY n.update_time DESC LIMIT #{limit}")
    List<Note> fulltextSearch(@Param("userId") Long userId,
                              @Param("query") String query,
                              @Param("limit") int limit);

    @Select("SELECT YEAR(create_time) AS year, MONTH(create_time) AS month, COUNT(*) AS count " +
            "FROM note WHERE deleted = 0 AND user_id = #{userId} " +
            "GROUP BY YEAR(create_time), MONTH(create_time) ORDER BY year DESC, month DESC")
    List<Map<String, Object>> countByMonth(@Param("userId") Long userId);

    @Select("SELECT * FROM note WHERE deleted = 0 AND user_id = #{userId} " +
            "AND YEAR(create_time) = #{year} AND MONTH(create_time) = #{month} " +
            "ORDER BY create_time DESC")
    List<Note> findByMonth(@Param("userId") Long userId, @Param("year") int year, @Param("month") int month);

    @Select("SELECT DISTINCT DATE(create_time) AS date FROM note " +
            "WHERE deleted = 0 AND user_id = #{userId} ORDER BY date DESC")
    List<String> getActiveDates(@Param("userId") Long userId);
}
