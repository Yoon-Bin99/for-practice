package com.study.sql.common;

import org.h2.tools.Server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 실습 DB 를 H2 웹 콘솔로 열어 준다. (브라우저에서 테이블을 보고 SQL 을 바로 실행해 볼 수 있음)
 *
 * 실행하면 브라우저가 자동으로 열린다. 열리지 않으면 콘솔에 나온 주소로 들어가세요.
 * 끝내려면 웹 콘솔 왼쪽 위의 연결 끊기(Disconnect)를 누르거나 프로그램을 종료하세요.
 * 여기서 데이터를 바꿔도 문제 채점에는 영향이 없습니다. (채점은 매번 새 DB 로 함)
 */
public class ConsoleMain {

    public static void main(String[] args) throws SQLException {
        String url = PracticeDb.createNamed("practice", true);
        System.out.println("실습 DB 를 웹 콘솔로 엽니다. JDBC URL: " + url);
        try (Connection conn = DriverManager.getConnection(url)) {
            Server.startWebServer(conn);
        }
    }
}
