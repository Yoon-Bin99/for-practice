package com.study.sql.ch06_mybatis;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 매퍼 인터페이스. 실제 SQL 은 resources/mapper/BookMapper.xml 에 있다.
 * 메서드 이름 = XML 의 id, 이 인터페이스의 패키지+이름 = XML 의 namespace 로 연결된다.
 * (실무의 DAO / Mapper 계층이 이 모양입니다)
 */
public interface BookMapper {

    /** 6-1: 검색 조건 중 값이 있는 것만 WHERE 에 넣는다. */
    List<BookRow> search(BookSearchCondition condition);

    /** 6-2: 여러 ID 로 한 번에 조회 (IN 절). 빈 목록이면 빈 결과. */
    List<BookRow> findByIds(@Param("ids") List<Long> ids);

    /** 6-3: 정렬 옵션에 따라 ORDER BY 를 바꾼다. */
    List<BookRow> findAllSorted(@Param("sort") String sort);

    /** 6-4: null 이 아닌 값만 수정한다. 수정된 행 수를 돌려준다. */
    int updateBook(BookUpdate update);
}
