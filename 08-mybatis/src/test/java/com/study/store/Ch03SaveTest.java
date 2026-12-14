package com.study.store;

import com.study.store.store.mapper.StoreMapper;
import com.study.store.store.vo.StoreVO;
import com.study.store.support.PracticeTest;
import com.study.store.support.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("3장. 등록 · 수정 · 삭제")
class Ch03SaveTest extends PracticeTest {

    @Autowired
    StoreMapper storeMapper;

    private Map<String, Object> row(String storeCd) {
        return jdbc.queryForMap("SELECT * FROM tb_store WHERE store_cd = ?", storeCd);
    }

    @Test
    @DisplayName("[3-1] 등록: null 값(경영주·전화)도 들어가고, 사용여부·등록자·등록일시가 채워진다")
    void insertStore() {
        Todo.require("3-1");
        StoreVO vo = new StoreVO();
        vo.setStoreCd("S0101");
        vo.setStoreNm("세종정부청사점");
        vo.setStoreTypeCd("DIRECT");
        vo.setRegionCd("DAEJEON");
        vo.setOpenYmd("20261214");
        vo.setRegId("tester");
        // ownerNm, telNo 는 null

        int inserted = storeMapper.insertStore(vo);

        assertThat(inserted).as("INSERT 된 행 수").isEqualTo(1);
        Map<String, Object> row = row("S0101");
        assertThat(row.get("STORE_NM")).isEqualTo("세종정부청사점");
        assertThat(row.get("OWNER_NM")).as("ownerNm 이 null 이면 NULL 로").isNull();
        assertThat(row.get("TEL_NO")).isNull();
        assertThat(row.get("USE_YN")).as("use_yn 은 'Y'").isEqualTo("Y");
        assertThat(row.get("REG_ID")).as("reg_id 는 #{regId}").isEqualTo("tester");
        assertThat(row.get("REG_DT")).as("reg_dt 는 SYSDATE").isNotNull();
    }

    @Test
    @DisplayName("[3-2] 수정: 보낸 항목만 바뀌고 나머지는 그대로")
    void updateOnlyGivenFields() {
        Todo.require("3-2");
        StoreVO vo = new StoreVO();
        vo.setStoreCd("S0001");
        vo.setTelNo("042-999-9999");
        vo.setUpdId("editor");

        int updated = storeMapper.updateStore(vo);

        assertThat(updated).as("바뀐 행 수").isEqualTo(1);
        Map<String, Object> row = row("S0001");
        assertThat(row.get("TEL_NO")).isEqualTo("042-999-9999");
        assertThat(row.get("STORE_NM")).as("보내지 않은 store_nm 이 NULL 로 지워지면 안 됨 (<if>)").isEqualTo("유성온천점");
        assertThat(row.get("OWNER_NM")).as("owner_nm 도 그대로").isEqualTo("김경영");
        assertThat(row.get("REGION_CD")).isEqualTo("DAEJEON");
        assertThat(row.get("UPD_ID")).isEqualTo("editor");
        assertThat(row.get("UPD_DT")).as("upd_dt 는 SYSDATE").isNotNull();
    }

    @Test
    @DisplayName("[3-2] 수정: 여러 항목을 한 번에, 폐점한 점포는 0건")
    void updateSeveralAndClosed() {
        Todo.require("3-2");
        StoreVO vo = new StoreVO();
        vo.setStoreCd("S0002");
        vo.setStoreNm("둔산타임월드점");
        vo.setOwnerNm("이변경");
        vo.setUpdId("editor");
        assertThat(storeMapper.updateStore(vo)).isEqualTo(1);
        Map<String, Object> row = row("S0002");
        assertThat(row.get("STORE_NM")).isEqualTo("둔산타임월드점");
        assertThat(row.get("OWNER_NM")).isEqualTo("이변경");
        assertThat(row.get("TEL_NO")).isEqualTo("042-111-0002");

        StoreVO closed = new StoreVO();
        closed.setStoreCd("S0007");
        closed.setStoreNm("바뀌면 안 됨");
        closed.setUpdId("editor");
        assertThat(storeMapper.updateStore(closed)).as("폐점 S0007 은 수정 대상 아님 (use_yn = 'Y' 조건)").isZero();
        assertThat(row("S0007").get("STORE_NM")).isEqualTo("신촌점");
    }

    @Test
    @DisplayName("[3-3] 여러 건 소프트 삭제: 이미 폐점한 점포는 세지 않는다")
    void deleteStores() {
        Todo.require("3-3");
        int deleted = storeMapper.deleteStores(List.of("S0001", "S0002", "S0007"), "admin");

        assertThat(deleted).as("S0007 은 이미 폐점이라 2건").isEqualTo(2);
        assertThat(row("S0001").get("USE_YN")).as("DELETE 가 아니라 use_yn = 'N'").isEqualTo("N");
        assertThat(row("S0002").get("USE_YN")).isEqualTo("N");
        assertThat(row("S0001").get("UPD_ID")).isEqualTo("admin");
        assertThat(row("S0001").get("UPD_DT")).isNotNull();
        assertThat(row("S0007").get("UPD_ID")).as("이미 폐점한 행은 건드리지 않음").isNull();
        assertThat(row("S0003").get("USE_YN")).as("목록에 없는 점포는 그대로").isEqualTo("Y");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tb_store", Integer.class)).as("행은 지워지지 않음").isEqualTo(15);
    }

    @Test
    @DisplayName("[3-3] 한 건만 넘겨도 동작한다")
    void deleteSingle() {
        Todo.require("3-3");
        assertThat(storeMapper.deleteStores(List.of("S0015"), "admin")).isEqualTo(1);
        assertThat(row("S0015").get("USE_YN")).isEqualTo("N");
    }
}
