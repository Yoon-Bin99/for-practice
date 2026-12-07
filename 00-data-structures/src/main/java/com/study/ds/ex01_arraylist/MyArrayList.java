package com.study.ds.ex01_arraylist;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * [실습 1] ArrayList 직접 구현 (관련 문서: CS 01.자료구조, JAVA·JVM 02.컬렉션)
 *
 * 구조: 배열 하나 + "실제로 들어 있는 개수(size)"
 *
 *   elements: [a][b][c][ ][ ]     ← 배열 길이(용량) = 5
 *   size    : 3                   ← 실제 원소 수
 *
 * 핵심 포인트
 *  - 배열은 크기가 고정이라, 꽉 차면 "더 큰 배열을 새로 만들어 복사"한다. (grow)
 *  - 중간에 넣거나 빼면 뒤 원소들을 한 칸씩 밀거나 당겨야 해서 O(n)이다.
 *  - 인덱스로 바로 접근(get)은 O(1)이다. → ArrayList 의 가장 큰 장점
 *
 * 제네릭 포인트
 *  - new T[4] 는 컴파일 에러다. 실행 시점에는 T 가 무엇인지 지워지기(타입 소거) 때문이다.
 *  - 그래서 Object 배열을 만들고 T[] 로 형변환한다. (실제 java.util.ArrayList 도 내부는 Object[])
 */
public class MyArrayList<T> implements Iterable<T> {

    private static final int DEFAULT_CAPACITY = 4;   // 확장(grow)을 금방 확인하려고 작게 잡음

    private T[] elements;
    private int size;

    @SuppressWarnings("unchecked")
    public MyArrayList() {
        this.elements = (T[]) new Object[DEFAULT_CAPACITY];
    }

    /**
     * TODO 1-1. 맨 뒤에 추가
     *  1) 배열이 꽉 찼으면(size == elements.length) grow() 호출
     *  2) elements[size] 에 value 를 넣고 size 를 1 늘린다
     *  - 포인트: 대부분은 O(1), 꽉 찼을 때만 복사 비용 O(n) → 평균적으로 O(1) (분할 상환)
     */
    public void add(T value) {
        throw new UnsupportedOperationException("TODO 1-1 add");
    }

    /**
     * TODO 1-2. 인덱스로 조회
     *  - checkIndex(index) 로 범위를 먼저 검사한다. (아래 완성된 코드에 있음)
     *  - 포인트: 배열은 "시작 주소 + index × 칸 크기"로 바로 찾아가므로 O(1)
     *  - 생각해 보기: 범위 검사를 index < elements.length 로 하면 어떤 버그가 생길까?
     */
    public T get(int index) {
        throw new UnsupportedOperationException("TODO 1-2 get");
    }

    /**
     * TODO 1-3. 중간에 끼워 넣기
     *  1) index 범위 검사: 0 ~ size 까지 허용 (size 는 "맨 뒤에 추가"라서 허용)
     *     → 범위 밖이면 IndexOutOfBoundsException
     *  2) 꽉 찼으면 grow()
     *  3) index 부터 끝까지 원소를 한 칸씩 "뒤로" 민다
     *     - 방향 주의: 뒤에서부터 앞으로 옮겨야 덮어쓰지 않는다 (i = size → index+1)
     *  4) elements[index] = value, size 증가
     */
    public void add(int index, T value) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("index: " + index + ", size: " + size);
        }
        // TODO 1-3. 위 2) ~ 4) 를 구현하고 아래 throw 를 지우세요
        throw new UnsupportedOperationException("TODO 1-3 add(index, value)");
    }

    /**
     * TODO 1-4. 인덱스로 삭제
     *  1) 지울 값을 꺼내 두고
     *  2) index+1 부터 끝까지 원소를 한 칸씩 "앞으로" 당긴다
     *  3) 마지막 칸을 null 로 비우고 size 감소
     *     - 포인트: null 로 안 비우면 배열이 계속 참조를 쥐고 있어서 GC 가 못 치운다 (메모리 누수)
     *  4) 지운 값을 반환
     */
    public T remove(int index) {
        checkIndex(index);
        T removed = elements[index];

        // TODO 1-4. 2) ~ 3) 을 구현하세요 (지금은 값만 반환하고 실제로 지우지 않음)

        return removed;
    }

    /**
     * TODO 1-5. 값으로 위치 찾기 (없으면 -1)
     *  - 비교는 == 가 아니라 Objects.equals(a, b) 로!
     *    · == 는 "같은 객체인지"를 비교한다 → Integer 1000 처럼 캐시(-128~127) 밖의 값은 false 가 나온다
     *    · Objects.equals 는 null 도 안전하게 처리한다 (a.equals(b) 는 a 가 null 이면 NPE)
     */
    public int indexOf(T value) {
        throw new UnsupportedOperationException("TODO 1-5 indexOf");
    }

    /**
     * TODO 1-6. 용량 2배로 늘리기
     *  - 길이가 2배인 새 배열을 만들고 기존 원소를 복사한 뒤 elements 를 바꿔 끼운다
     *  - 힌트: Arrays.copyOf(원본, 새 길이) 가 "새 배열 생성 + 복사"를 한 번에 해 준다
     *  - 생각해 보기: 왜 +1 이 아니라 2배일까? (1개씩 늘리면 add 할 때마다 전체 복사가 일어난다)
     */
    private void grow() {
        throw new UnsupportedOperationException("TODO 1-6 grow");
    }

    /**
     * TODO 1-7. 반복자 (for-each 지원)
     *  - Iterable 을 구현하면 for (T v : list) 문법을 쓸 수 있다. 컴파일러가 iterator() 호출로 바꿔 준다.
     *  - 익명 클래스로 Iterator<T> 를 만들어 반환한다.
     *    · cursor 필드: 다음에 줄 위치
     *    · hasNext(): cursor < size
     *    · next(): 더 없으면 NoSuchElementException, 있으면 elements[cursor++]
     */
    @Override
    public Iterator<T> iterator() {
        throw new UnsupportedOperationException("TODO 1-7 iterator");
    }

    // ===== 아래는 완성된 코드 =====

    public T set(int index, T value) {
        checkIndex(index);
        T old = elements[index];
        elements[index] = value;
        return old;
    }

    public boolean contains(T value) {
        return indexOf(value) >= 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** 내부 배열의 길이 (확장 확인용) */
    public int capacity() {
        return elements.length;
    }

    public void clear() {
        Arrays.fill(elements, 0, size, null);
        size = 0;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index: " + index + ", size: " + size);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(elements[i]);
        }
        return sb.append("]").toString();
    }
}
