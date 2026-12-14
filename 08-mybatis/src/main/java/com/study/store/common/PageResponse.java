package com.study.store.common;

import lombok.Getter;

import java.util.List;

/**
 * 목록 화면용 페이징 응답. 목록(content)과 전체 건수(totalCount)를 함께 내려준다.
 * 화면 그리드는 totalCount 로 페이지 번호를 그린다.
 */
@Getter
public class PageResponse<T> {

    private final List<T> content;
    private final long totalCount;
    private final int page;
    private final int size;
    private final int totalPages;

    public PageResponse(List<T> content, long totalCount, int page, int size) {
        this.content = content;
        this.totalCount = totalCount;
        this.page = page;
        this.size = size;
        this.totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalCount / size);
    }
}
