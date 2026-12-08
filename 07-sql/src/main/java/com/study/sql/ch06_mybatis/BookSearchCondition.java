package com.study.sql.ch06_mybatis;

/**
 * 도서 검색 조건. 값이 null 인 조건은 "검색에 쓰지 않는다"는 뜻이다.
 * (화면의 검색창을 비워 두면 그 조건으로는 거르지 않는 것과 같음)
 */
public class BookSearchCondition {

    private String title;        // 제목에 이 글자가 들어간 책 (부분 일치)
    private Long categoryId;     // 이 카테고리의 책
    private Integer minPrice;    // 이 가격 이상
    private Integer maxPrice;    // 이 가격 이하

    public static BookSearchCondition empty() {
        return new BookSearchCondition();
    }

    public BookSearchCondition title(String title) {
        this.title = title;
        return this;
    }

    public BookSearchCondition categoryId(Long categoryId) {
        this.categoryId = categoryId;
        return this;
    }

    public BookSearchCondition minPrice(Integer minPrice) {
        this.minPrice = minPrice;
        return this;
    }

    public BookSearchCondition maxPrice(Integer maxPrice) {
        this.maxPrice = maxPrice;
        return this;
    }

    // MyBatis 는 getter 로 값을 읽는다. (XML 에서 #{title} → getTitle())
    public String getTitle() {
        return title;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public Integer getMinPrice() {
        return minPrice;
    }

    public Integer getMaxPrice() {
        return maxPrice;
    }

    @Override
    public String toString() {
        return "title=" + title + ", categoryId=" + categoryId + ", minPrice=" + minPrice + ", maxPrice=" + maxPrice;
    }
}
