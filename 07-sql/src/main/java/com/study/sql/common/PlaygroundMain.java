package com.study.sql.common;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 자유 연습장: resources/playground.sql 에 적은 SQL 을 차례로 실행하고 결과를 보여 준다.
 * 문제를 풀기 전에 테이블 데이터를 살펴보거나, 함수를 시험해 볼 때 사용하세요.
 */
public class PlaygroundMain {

    public static void main(String[] args) throws SQLException {
        String script = SqlScripts.readResource("playground.sql");
        try (Connection conn = PracticeDb.open(true); Statement st = conn.createStatement()) {
            for (String sql : SqlScripts.split(script)) {
                System.out.println("\n▶ " + SqlScripts.stripComments(sql).replaceAll("\\s+", " "));
                try {
                    if (st.execute(sql)) {
                        try (ResultSet rs = st.getResultSet()) {
                            System.out.print(ResultTable.from(rs).preview("  ", 50));
                        }
                    } else {
                        System.out.println("  " + st.getUpdateCount() + "건 처리");
                    }
                } catch (SQLException e) {
                    System.out.println("  에러: " + SqlScripts.oneLineError(e.getMessage()));
                }
            }
        }
    }
}
