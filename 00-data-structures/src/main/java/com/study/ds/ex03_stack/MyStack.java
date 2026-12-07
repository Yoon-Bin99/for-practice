package com.study.ds.ex03_stack;

import com.study.ds.ex01_arraylist.MyArrayList;

import java.util.NoSuchElementException;

/**
 * [실습 3-A] 스택 (LIFO: 나중에 넣은 것이 먼저 나온다)
 *
 *   push(1), push(2), push(3)
 *
 *   |  3  |  ← top (pop, peek 은 여기서)
 *   |  2  |
 *   |  1  |
 *   └─────┘
 *
 * 핵심 포인트
 *  - 실습 1 의 MyArrayList 를 "안에 가지고(조합)" 만든다. 그래서 실습 1 을 먼저 끝내야 동작한다.
 *  - top 은 리스트의 "맨 뒤"로 둔다.
 *    · 맨 뒤에서 넣고 빼면 원소를 밀고 당길 필요가 없어 O(1)
 *    · 맨 앞을 top 으로 두면 매번 전체를 밀고 당겨야 해서 O(n)
 *
 * 생각해 보기
 *  - 왜 MyArrayList 를 상속(extends)하지 않고 필드로 가지고 있을까?
 *    (상속하면 add(index, value), remove(index) 처럼 스택 규칙을 깨는 메서드까지 밖에 열린다.
 *     java.util.Stack 이 Vector 를 상속해서 생긴 문제이기도 하다)
 */
public class MyStack<T> {

    private final MyArrayList<T> list = new MyArrayList<>();

    /**
     * TODO 3-1. 넣기
     *  - list 의 맨 뒤에 추가
     */
    public void push(T value) {
        throw new UnsupportedOperationException("TODO 3-1 push");
    }

    /**
     * TODO 3-2. 꺼내기
     *  - 비어 있으면 NoSuchElementException("스택이 비어 있습니다")
     *  - list 의 마지막 원소(인덱스 size - 1)를 remove 해서 반환
     */
    public T pop() {
        throw new UnsupportedOperationException("TODO 3-2 pop");
    }

    /**
     * TODO 3-3. 맨 위 보기 (꺼내지 않음)
     *  - 비어 있으면 NoSuchElementException
     *  - list 의 마지막 원소를 get 해서 반환
     */
    public T peek() {
        throw new UnsupportedOperationException("TODO 3-3 peek");
    }

    // ===== 아래는 완성된 코드 =====

    public boolean isEmpty() {
        return list.isEmpty();
    }

    public int size() {
        return list.size();
    }
}
