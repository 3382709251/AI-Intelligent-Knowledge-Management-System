package com.knowledgebase.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    private int code;
    private String message;
    private List<T> data;
    private long total;
    private int page;
    private int size;

    public static <T> PageResult<T> success(List<T> data, long total, int page, int size) {
        return new PageResult<>(200, "success", data, total, page, size);
    }
}
