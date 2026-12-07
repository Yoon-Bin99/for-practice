package com.study.ds.ex03_stack;

/**
 * [실습 3-B] 스택 활용: 괄호 짝 검사 (코딩 테스트 단골 문제)
 *
 *   "{[()()]}"  → true
 *   "([)]"      → false  ( ( 를 닫기 전에 ] 가 나옴 )
 *
 * 왜 스택인가?
 *  - "가장 최근에 연 괄호"가 "가장 먼저 닫혀야" 한다 → 나중에 들어간 게 먼저 나오는 LIFO 와 같다.
 */
public final class BracketChecker {

    private BracketChecker() {
    }

    /**
     * TODO 3-4. 괄호가 올바르게 짝지어졌는지 검사
     *  1) MyStack<Character> 를 만든다  (char 는 기본형이라 제네릭에 못 넣는다 → 래퍼 타입 Character)
     *  2) 문자를 하나씩 보면서
     *     - 여는 괄호 ( [ { 면 push
     *     - 닫는 괄호 ) ] } 면
     *         · 스택이 비어 있으면 false (짝이 될 여는 괄호가 없음)
     *         · pop 한 여는 괄호와 짝이 안 맞으면 false (matches 사용)
     *     - 괄호가 아닌 문자는 무시
     *  3) 끝까지 봤을 때 스택이 비어 있어야 true (안 닫힌 괄호가 남으면 false)
     */
    public static boolean isBalanced(String text) {
        throw new UnsupportedOperationException("TODO 3-4 isBalanced");
    }

    // ===== 아래는 완성된 코드 =====

    private static boolean matches(char open, char close) {
        return (open == '(' && close == ')')
                || (open == '[' && close == ']')
                || (open == '{' && close == '}');
    }
}
