package com.study.sql.ch06_mybatis;

/**
 * 도서 부분 수정 요청. null 인 값은 "수정하지 않는다"는 뜻이다.
 */
public class BookUpdate {

    private final Long bookId;
    private final Integer price;
    private final Integer stock;

    public BookUpdate(Long bookId, Integer price, Integer stock) {
        this.bookId = bookId;
        this.price = price;
        this.stock = stock;
    }

    public Long getBookId() {
        return bookId;
    }

    public Integer getPrice() {
        return price;
    }

    public Integer getStock() {
        return stock;
    }

    @Override
    public String toString() {
        return "bookId=" + bookId + ", price=" + price + ", stock=" + stock;
    }
}
