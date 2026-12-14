package com.study.store;

import com.study.store.sales.mapper.SalesMapper;
import com.study.store.sales.vo.DailySalesVO;
import com.study.store.sales.vo.GoodsSalesVO;
import com.study.store.sales.vo.SalesSearchVO;
import com.study.store.sales.vo.StoreRankVO;
import com.study.store.support.PracticeTest;
import com.study.store.support.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 기대값은 정답 SQL 이 아니라, 원본 행(tb_sale)을 그대로 읽어 Java 로 직접 합산해서 만든다.
 */
@DisplayName("7장. 통계 쿼리와 안전한 정렬")
class Ch07SalesTest extends PracticeTest {

    @Autowired
    SalesMapper salesMapper;

    record Sale(String ymd, String storeCd, String goodsCd, long qty, long amt) {
    }

    private List<Sale> sales(String from, String to) {
        return jdbc.query("SELECT * FROM tb_sale WHERE sale_ymd BETWEEN ? AND ?",
                (rs, i) -> new Sale(rs.getString("SALE_YMD"), rs.getString("STORE_CD"), rs.getString("GOODS_CD"),
                        rs.getLong("SALE_QTY"), rs.getLong("SALE_AMT")),
                from, to);
    }

    private static SalesSearchVO search(String from, String to, String storeCd, String sortKey) {
        SalesSearchVO vo = new SalesSearchVO();
        vo.setFromYmd(from);
        vo.setToYmd(to);
        vo.setStoreCd(storeCd);
        vo.setSortKey(sortKey);
        return vo;
    }

    // ---------------------------------------------------------------- 7-1

    private List<String> expectedDaily(String from, String to, String storeCd) {
        Map<String, long[]> map = new TreeMap<>();
        for (Sale s : sales(from, to)) {
            if (storeCd != null && !storeCd.equals(s.storeCd())) {
                continue;
            }
            long[] sum = map.computeIfAbsent(s.ymd(), k -> new long[2]);
            sum[0] += s.qty();
            sum[1] += s.amt();
        }
        List<String> result = new ArrayList<>();
        map.forEach((ymd, sum) -> result.add(ymd + " qty=" + sum[0] + " amt=" + sum[1]));
        return result;
    }

    private List<String> actualDaily(SalesSearchVO vo) {
        return salesMapper.selectDailySales(vo).stream()
                .map((DailySalesVO d) -> d.getSaleYmd() + " qty=" + d.getTotalQty() + " amt=" + d.getTotalAmt())
                .toList();
    }

    @Test
    @DisplayName("[7-1] 일자별 매출: 전체 점포, 일자 순")
    void dailyAll() {
        Todo.require("7-1");
        assertThat(actualDaily(search("20261201", "20261207", null, null)))
                .containsExactlyElementsOf(expectedDaily("20261201", "20261207", null));
    }

    @Test
    @DisplayName("[7-1] 일자별 매출: 점포 지정, 기간 일부")
    void dailyByStoreAndPeriod() {
        Todo.require("7-1");
        assertThat(actualDaily(search("20261201", "20261207", "S0001", null)))
                .as("S0001 만").containsExactlyElementsOf(expectedDaily("20261201", "20261207", "S0001"));
        assertThat(actualDaily(search("20261203", "20261204", null, null)))
                .as("12/03 ~ 12/04 (양 끝 포함)").hasSize(2)
                .containsExactlyElementsOf(expectedDaily("20261203", "20261204", null));
    }

    // ---------------------------------------------------------------- 7-2

    private List<String> expectedRanking(String from, String to) {
        Map<String, String> active = new LinkedHashMap<>();
        jdbc.query("SELECT store_cd, store_nm FROM tb_store WHERE use_yn = 'Y'",
                rs -> { active.put(rs.getString(1), rs.getString(2)); });
        Map<String, Long> total = new TreeMap<>();
        active.keySet().forEach(cd -> total.put(cd, 0L));
        for (Sale s : sales(from, to)) {
            total.computeIfPresent(s.storeCd(), (k, v) -> v + s.amt());
        }
        List<Map.Entry<String, Long>> sorted = new ArrayList<>(total.entrySet());
        sorted.sort(Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue).reversed()
                .thenComparing(Map.Entry::getKey));
        List<String> result = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            long amt = sorted.get(i).getValue();
            int rank = 1 + (int) sorted.stream().filter(e -> e.getValue() > amt).count();
            result.add(rank + " " + sorted.get(i).getKey() + " " + active.get(sorted.get(i).getKey()) + " " + amt);
        }
        return result;
    }

    private List<String> actualRanking(String from, String to) {
        return salesMapper.selectStoreRanking(search(from, to, null, null)).stream()
                .map((StoreRankVO r) -> r.getRnk() + " " + r.getStoreCd() + " " + r.getStoreNm() + " " + r.getTotalAmt())
                .toList();
    }

    @Test
    @DisplayName("[7-2] 점포 순위: 매출 없는 영업 중 점포도 0원으로, 동점은 같은 순위")
    void ranking() {
        Todo.require("7-2");
        List<StoreRankVO> list = salesMapper.selectStoreRanking(search("20261201", "20261207", null, null));

        assertThat(list).as("영업 중 점포 13곳 모두 (매출 없는 점포가 빠지면 LEFT JOIN·ON 절 확인)").hasSize(13);
        assertThat(list).extracting(StoreRankVO::getStoreCd).as("폐점한 S0007 은 제외").doesNotContain("S0007");
        assertThat(list.get(0).getStoreCd()).isEqualTo("S0010");
        assertThat(list.get(0).getRnk()).isEqualTo(1);
        StoreRankVO noSales = list.stream().filter(r -> r.getStoreCd().equals("S0004")).findFirst().orElseThrow();
        assertThat(noSales.getTotalAmt()).as("매출 없는 점포는 NULL 이 아니라 0 (NVL)").isEqualTo(0L);
        assertThat(noSales.getRnk()).as("0원 점포 6곳은 모두 8위 (RANK)").isEqualTo(8);

        assertThat(actualRanking("20261201", "20261207")).containsExactlyElementsOf(expectedRanking("20261201", "20261207"));
    }

    @Test
    @DisplayName("[7-2] 점포 순위: 기간을 하루로 좁혀도 같은 규칙")
    void rankingOneDay() {
        Todo.require("7-2");
        assertThat(actualRanking("20261203", "20261203")).containsExactlyElementsOf(expectedRanking("20261203", "20261203"));
    }

    // ---------------------------------------------------------------- 7-3

    private List<String> expectedGoods(String sortKey) {
        Map<String, String> names = new TreeMap<>();
        jdbc.query("SELECT goods_cd, goods_nm FROM tb_goods", rs -> { names.put(rs.getString(1), rs.getString(2)); });
        Map<String, long[]> sum = new TreeMap<>();
        for (Sale s : sales("20261201", "20261207")) {
            long[] v = sum.computeIfAbsent(s.goodsCd(), k -> new long[2]);
            v[0] += s.qty();
            v[1] += s.amt();
        }
        Comparator<Map.Entry<String, long[]>> byCode = Map.Entry.comparingByKey();
        Comparator<Map.Entry<String, long[]>> order = switch (sortKey == null ? "" : sortKey) {
            case "qty" -> Comparator.<Map.Entry<String, long[]>>comparingLong(e -> e.getValue()[0]).reversed().thenComparing(byCode);
            case "name" -> Comparator.<Map.Entry<String, long[]>, String>comparing(e -> names.get(e.getKey())).thenComparing(byCode);
            default -> Comparator.<Map.Entry<String, long[]>>comparingLong(e -> e.getValue()[1]).reversed().thenComparing(byCode);
        };
        return sum.entrySet().stream().sorted(order)
                .map(e -> e.getKey() + " " + names.get(e.getKey()) + " qty=" + e.getValue()[0] + " amt=" + e.getValue()[1])
                .toList();
    }

    private List<String> actualGoods(String sortKey) {
        return salesMapper.selectGoodsSales(search("20261201", "20261207", null, sortKey)).stream()
                .map((GoodsSalesVO g) -> g.getGoodsCd() + " " + g.getGoodsNm() + " qty=" + g.getTotalQty() + " amt=" + g.getTotalAmt())
                .toList();
    }

    @Test
    @DisplayName("[7-3] 상품별 매출: 기본(금액 내림차순), qty, name 정렬")
    void goodsSort() {
        Todo.require("7-3");
        assertThat(actualGoods(null)).as("sortKey 없음 → 금액 내림차순").containsExactlyElementsOf(expectedGoods(null));
        assertThat(actualGoods("qty")).as("qty → 수량 내림차순").containsExactlyElementsOf(expectedGoods("qty"));
        assertThat(actualGoods("name")).as("name → 상품명 오름차순").containsExactlyElementsOf(expectedGoods("name"));
    }

    @Test
    @DisplayName("[7-3] 정렬값에 SQL 을 넣어도 기본 정렬로 처리되고 테이블은 무사하다")
    void sortInjection() {
        Todo.require("7-3");
        int before = jdbc.queryForObject("SELECT COUNT(*) FROM tb_sale", Integer.class);

        assertThat(actualGoods("goods_nm; DROP TABLE tb_sale"))
                .as("허용하지 않은 값은 기본 정렬 (${} 로 그대로 붙이면 안 됨)")
                .containsExactlyElementsOf(expectedGoods(null));
        assertThat(actualGoods("total_qty DESC")).containsExactlyElementsOf(expectedGoods(null));

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tb_sale", Integer.class)).isEqualTo(before);
    }

    @Test
    @DisplayName("[7-1, 7-2] 매출 API: 기간이 거꾸로면 400")
    void salesApi() throws Exception {
        Todo.require("7-1", "7-2");
        call(get("/api/sales/daily").param("fromYmd", "20261201").param("toYmd", "20261202").param("storeCd", "S0005"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
        call(get("/api/sales/ranking").param("fromYmd", "20261201").param("toYmd", "20261207"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].storeCd").value("S0010"));
        call(get("/api/sales/daily").param("fromYmd", "20261207").param("toYmd", "20261201"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("E400"));
    }
}
