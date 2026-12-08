package com.study.sql.common;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 실습용 H2 인메모리 DB.
 *
 * - MODE=Oracle                 : NVL, DECODE, TO_CHAR, ROWNUM, DUAL 등 Oracle 문법 사용
 * - DEFAULT_NULL_ORDERING=HIGH  : NULL 을 가장 큰 값처럼 정렬 (Oracle 과 같음: ASC 면 맨 뒤, DESC 면 맨 앞)
 *
 * 문제마다 새 DB 를 만들기 때문에, 앞 문제에서 데이터를 바꿔도 다음 문제에 영향이 없다.
 */
public final class PracticeDb {

    public static final String OPTIONS = ";MODE=Oracle;DEFAULT_NULL_ORDERING=HIGH;OPTIMIZE_REUSE_RESULTS=FALSE";

    private PracticeDb() {
    }

    /** 이름 없는 인메모리 DB: 이 연결을 닫으면 사라진다. */
    public static Connection open(boolean withAccessLog) throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:h2:mem:" + OPTIONS);
        load(conn, withAccessLog);
        return conn;
    }

    /** 이름 있는 인메모리 DB: 프로그램이 끝날 때까지 유지된다 (MyBatis, 웹 콘솔에서 같은 DB 를 쓰려고). */
    public static String createNamed(String name, boolean withAccessLog) throws SQLException {
        String url = "jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1" + OPTIONS;
        try (Connection conn = DriverManager.getConnection(url)) {
            load(conn, withAccessLog);
        }
        return url;
    }

    private static void load(Connection conn, boolean withAccessLog) throws SQLException {
        runScript(conn, "db/schema.sql");
        runScript(conn, "db/data.sql");
        if (withAccessLog) {
            runScript(conn, "db/access-log.sql");
        }
    }

    private static void runScript(Connection conn, String resource) throws SQLException {
        try (Statement st = conn.createStatement()) {
            for (String sql : SqlScripts.split(SqlScripts.readResource(resource))) {
                st.execute(sql);
            }
        }
    }
}
