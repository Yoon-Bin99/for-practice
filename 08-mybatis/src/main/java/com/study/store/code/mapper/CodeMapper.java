package com.study.store.code.mapper;

import com.study.store.code.vo.CodeVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * [예제] 완성된 Mapper. 실습 전에 이 파일과 CodeMapper.xml 을 먼저 읽어 보세요.
 * - 인터페이스의 패키지 + 이름(com.study.store.code.mapper.CodeMapper) = XML 의 namespace
 * - 메서드 이름 = XML 의 id
 * - 구현 클래스는 MyBatis 가 실행 중에 만들어 준다. (그래서 @Mapper 인터페이스만 있으면 된다)
 */
@Mapper
public interface CodeMapper {

    List<CodeVO> selectCodeList(String groupCd);
}
