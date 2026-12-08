package com.study.sql.ch06_mybatis;

/**
 * 조회 결과 한 행을 담는 객체.
 * MyBatis 가 빈 생성자로 객체를 만든 뒤 setter 로 값을 채운다. (그래서 기본 생성자가 필요)
 */
public class BookRow {

    private Long bookId;
    private String title;
    private Integer price;
    private Integer stock;

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
