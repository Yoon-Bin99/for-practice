package com.study.store;

import com.study.store.store.mapper.StoreMapper;
import com.study.store.store.vo.StoreVO;
import com.study.store.support.PracticeTest;
import com.study.store.support.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("1장. 기본 조회와 매핑")
class Ch01MappingTest extends PracticeTest {

    @Autowired
    StoreMapper storeMapper;

    @Test
    @DisplayName("[1-1] 점포 한 건: 컬럼이 camelCase 필드로 매핑된다")
    void selectStore() {
        Todo.require("1-1");
        StoreVO store = storeMapper.selectStore("S0001");

        assertThat(store).as("S0001 이 조회되지 않음").isNotNull();
        assertThat(store.getStoreCd()).isEqualTo("S0001");
        assertThat(store.getStoreNm()).as("storeNm (store_nm 컬럼을 조회했는지)").isEqualTo("유성온천점");
        assertThat(store.getStoreTypeCd()).as("storeTypeCd").isEqualTo("FRANCHISE");
        assertThat(store.getRegionCd()).as("regionCd").isEqualTo("DAEJEON");
        assertThat(store.getOwnerNm()).as("ownerNm").isEqualTo("김경영");
        assertThat(store.getTelNo()).as("telNo").isEqualTo("042-111-0001");
        assertThat(store.getOpenYmd()).as("openYmd").isEqualTo("20190301");
        assertThat(store.getUseYn()).as("useYn").isEqualTo("Y");
        assertThat(store.getRegId()).as("regId (부모 클래스 BaseVO 의 필드도 매핑된다)").isEqualTo("SYSTEM");
        assertThat(store.getRegDt()).as("regDt (DATE → LocalDateTime)").isNotNull();
    }

    @Test
    @DisplayName("[1-1] 폐점(use_yn = 'N')·없는 점포는 null, 직영점의 경영주는 null 그대로")
    void selectStoreNullCases() {
        Todo.require("1-1");
        assertThat(storeMapper.selectStore("S0007")).as("폐점한 S0007 은 조회되면 안 됨 (use_yn 조건)").isNull();
        assertThat(storeMapper.selectStore("S9999")).as("없는 점포는 null").isNull();

        StoreVO direct = storeMapper.selectStore("S0003");
        assertThat(direct).isNotNull();
        assertThat(direct.getOwnerNm()).as("직영점 S0003 은 경영주가 NULL").isNull();
    }

    @Test
    @DisplayName("[1-2] 공통코드 조인: 점포유형명·지역명")
    void selectStoreDetail() {
        Todo.require("1-2");
        StoreVO direct = storeMapper.selectStoreDetail("S0003");
        assertThat(direct).isNotNull();
        assertThat(direct.getStoreTypeNm()).as("S0003 storeTypeNm (STORE_TYPE 코드명)").isEqualTo("직영");
        assertThat(direct.getRegionNm()).as("S0003 regionNm (REGION 코드명)").isEqualTo("대전");

        StoreVO seoul = storeMapper.selectStoreDetail("S0006");
        assertThat(seoul.getStoreTypeNm()).isEqualTo("가맹");
        assertThat(seoul.getRegionNm()).isEqualTo("서울");
        assertThat(seoul.getStoreNm()).isEqualTo("역삼점");

        assertThat(storeMapper.selectStoreDetail("S0013")).as("폐점한 S0013 은 null").isNull();
    }

    @Test
    @DisplayName("[1-2] 공통코드에 없는 지역코드여도 점포는 나온다 (LEFT JOIN, 조건은 ON 절)")
    void selectStoreDetailLeftJoin() {
        Todo.require("1-2");
        jdbc.update("INSERT INTO tb_store (store_cd, store_nm, store_type_cd, region_cd, open_ymd, reg_id) "
                + "VALUES ('S0901', '제주공항점', 'DIRECT', 'JEJU', '20261201', 'test')");

        StoreVO store = storeMapper.selectStoreDetail("S0901");
        assertThat(store).as("지역코드 JEJU 가 공통코드에 없어서 점포가 사라짐 → INNER JOIN 이 되지 않았는지 확인").isNotNull();
        assertThat(store.getRegionNm()).as("코드명이 없으면 null").isNull();
        assertThat(store.getStoreTypeNm()).isEqualTo("직영");
    }
}
