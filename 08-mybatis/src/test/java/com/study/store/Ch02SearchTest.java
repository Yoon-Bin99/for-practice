package com.study.store;

import com.study.store.store.mapper.StoreMapper;
import com.study.store.store.vo.StoreSearchVO;
import com.study.store.store.vo.StoreVO;
import com.study.store.support.PracticeTest;
import com.study.store.support.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("2장. 동적 검색과 페이징")
class Ch02SearchTest extends PracticeTest {

    @Autowired
    StoreMapper storeMapper;

    /** 영업 중 점포 13곳 (S0007, S0013 폐점) */
    static final List<String> ACTIVE = List.of("S0001", "S0002", "S0003", "S0004", "S0005", "S0006", "S0008",
            "S0009", "S0010", "S0011", "S0012", "S0014", "S0015");

    private static StoreSearchVO search(Consumer<StoreSearchVO> setter) {
        StoreSearchVO vo = new StoreSearchVO();
        vo.setSize(100);
        setter.accept(vo);
        return vo;
    }

    private List<String> codes(StoreSearchVO vo) {
        return storeMapper.selectStoreList(vo).stream().map(StoreVO::getStoreCd).toList();
    }

    @Test
    @DisplayName("[2-2] 조건 없음: 영업 중 점포만, 점포코드 순, 공통코드 이름 포함")
    void listWithoutCondition() {
        Todo.require("2-1", "2-2");
        List<StoreVO> list = storeMapper.selectStoreList(search(vo -> { }));

        assertThat(list).extracting(StoreVO::getStoreCd).as("useYn 이 없으면 영업 중(Y)만, store_cd 순").containsExactlyElementsOf(ACTIVE);
        StoreVO first = list.get(0);
        assertThat(first.getStoreTypeNm()).as("목록에도 점포유형명").isEqualTo("가맹");
        assertThat(first.getRegionNm()).as("목록에도 지역명").isEqualTo("대전");
    }

    @Test
    @DisplayName("[2-2] 페이징: 10건씩 자르면 2페이지는 3건")
    void paging() {
        Todo.require("2-1", "2-2");
        StoreSearchVO page1 = search(vo -> { vo.setPage(1); vo.setSize(10); });
        StoreSearchVO page2 = search(vo -> { vo.setPage(2); vo.setSize(10); });

        assertThat(codes(page1)).as("1페이지").containsExactlyElementsOf(ACTIVE.subList(0, 10));
        assertThat(codes(page2)).as("2페이지 (OFFSET 10)").containsExactly("S0012", "S0014", "S0015");
    }

    @Test
    @DisplayName("[2-1] 검색 조건: 점포명 부분 검색, 유형·지역, 폐점 조회")
    void searchConditions() {
        Todo.require("2-1", "2-2");
        assertThat(codes(search(vo -> vo.setStoreNm("유성"))))
                .as("점포명에 '유성' 포함 (LIKE '%' || #{storeNm} || '%')").containsExactly("S0001", "S0012");

        assertThat(codes(search(vo -> { vo.setRegionCd("DAEJEON"); vo.setStoreTypeCd("FRANCHISE"); })))
                .as("대전 + 가맹 (여러 조건이 AND 로 붙는지)").containsExactly("S0001", "S0002", "S0004", "S0012");

        assertThat(codes(search(vo -> vo.setUseYn("N"))))
                .as("useYn = 'N' 이면 폐점만 (<choose>)").containsExactly("S0007", "S0013");

        assertThat(codes(search(vo -> { vo.setRegionCd("BUSAN"); vo.setUseYn("N"); })))
                .as("부산 폐점은 없음").isEmpty();
    }

    @Test
    @DisplayName("[2-1] 빈 문자열은 조건 없음과 같다 (null 과 '' 를 둘 다 거르기)")
    void emptyStringIsNoCondition() {
        Todo.require("2-1", "2-2");
        StoreSearchVO vo = search(v -> { v.setStoreNm(""); v.setRegionCd(""); v.setStoreTypeCd(""); v.setUseYn(""); });
        assertThat(codes(vo)).as("빈 문자열 조건이 SQL 에 붙으면 결과가 달라짐").containsExactlyElementsOf(ACTIVE);
    }

    @Test
    @DisplayName("[2-3] 건수: 목록과 같은 조건 조각을 쓴다")
    void count() {
        Todo.require("2-1", "2-3");
        assertThat(storeMapper.selectStoreCount(search(vo -> { }))).as("영업 중 전체").isEqualTo(13);
        assertThat(storeMapper.selectStoreCount(search(vo -> vo.setStoreNm("유성")))).isEqualTo(2);
        assertThat(storeMapper.selectStoreCount(search(vo -> vo.setRegionCd("DAEJEON")))).isEqualTo(5);
        assertThat(storeMapper.selectStoreCount(search(vo -> vo.setUseYn("N")))).isEqualTo(2);
        assertThat(storeMapper.selectStoreCount(search(vo -> { vo.setPage(2); vo.setSize(5); })))
                .as("건수는 페이지와 상관없이 전체").isEqualTo(13);
    }

    @Test
    @DisplayName("[2-3] 목록 건수와 count 결과가 어떤 조건에서도 같다")
    void countMatchesList() {
        Todo.require("2-1", "2-2", "2-3");
        List<StoreSearchVO> cases = List.of(
                search(vo -> { }),
                search(vo -> vo.setStoreNm("점")),
                search(vo -> vo.setStoreTypeCd("DIRECT")),
                search(vo -> { vo.setRegionCd("SEOUL"); vo.setUseYn("N"); }),
                search(vo -> { vo.setRegionCd("BUSAN"); vo.setStoreTypeCd("FRANCHISE"); vo.setStoreNm("대"); }));
        for (StoreSearchVO vo : cases) {
            assertThat(storeMapper.selectStoreCount(vo)).as("조건 %s", vo).isEqualTo(storeMapper.selectStoreList(vo).size());
        }
    }
}
