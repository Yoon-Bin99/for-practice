package com.study.ds.ex04_queue;

import java.util.NoSuchElementException;

/**
 * [실습 4] 원형 배열 큐 (FIFO: 먼저 넣은 것이 먼저 나온다) — java.util.ArrayDeque 와 같은 아이디어
 *
 * 문제: 배열 앞에서 꺼내면 빈 칸이 생기는데, 매번 전체를 앞으로 당기면 O(n) 이다.
 * 해결: 당기지 않고 "시작 위치(front)"만 옮긴다. 끝에 닿으면 % 로 0번 칸으로 돌아간다(원형).
 *
 *   용량 4, offer 1,2,3 → poll, poll → offer 4, 5
 *
 *   index:  0    1    2    3
 *          [5]  [_]  [3]  [4]
 *                ↑    ↑
 *              rear  front        꺼내는 순서: 3 → 4 → 5
 *
 * 핵심 포인트
 *  - 다음 칸 = (현재 + 1) % 배열 길이   ← 끝(3) 다음이 0 이 된다
 *  - front, rear 만 움직이므로 offer, poll 모두 O(1)
 *  - 비었는지/꽉 찼는지는 front == rear 로는 구분이 안 된다 (둘 다 같아짐) → size 로 판단한다
 */
public class MyArrayQueue<T> {

    private static final int DEFAULT_CAPACITY = 4;

    private T[] elements;
    private int front;   // 다음에 꺼낼 위치
    private int rear;    // 다음에 넣을 위치
    private int size;

    @SuppressWarnings("unchecked")
    public MyArrayQueue() {
        this.elements = (T[]) new Object[DEFAULT_CAPACITY];
    }

    /**
     * TODO 4-1. 넣기
     *  1) 꽉 찼으면(size == elements.length) grow()
     *  2) elements[rear] = value
     *  3) rear 를 다음 칸으로: (rear + 1) % elements.length
     *  4) size 증가
     */
    public void offer(T value) {
        throw new UnsupportedOperationException("TODO 4-1 offer");
    }

    /**
     * TODO 4-2. 꺼내기
     *  1) 비어 있으면 NoSuchElementException("큐가 비어 있습니다")
     *  2) elements[front] 값을 꺼내 두고 그 칸은 null 로 비운다
     *  3) front 를 다음 칸으로: (front + 1) % elements.length
     *  4) size 감소, 꺼낸 값 반환
     */
    public T poll() {
        throw new UnsupportedOperationException("TODO 4-2 poll");
    }

    /**
     * TODO 4-3. 용량 2배로 늘리기
     *  - 주의: Arrays.copyOf 로 그대로 복사하면 안 된다!
     *    원형으로 돌아간 상태 [5, 6, 3, 4] (front=2) 를 그대로 늘리면 [5, 6, 3, 4, _, _, _, _] 가 되어 순서가 깨진다.
     *  1) 길이 2배 새 배열을 만들고  (생성자처럼 (T[]) new Object[...] 사용)
     *  2) front 부터 size 개를 "꺼내는 순서대로" 새 배열 0번부터 채운다
     *     → 새배열[i] = elements[(front + i) % elements.length]
     *  3) elements 교체, front = 0, rear = size
     *
     *     [5, 6, 3, 4] front=2   →   [3, 4, 5, 6, _, _, _, _] front=0 rear=4
     */
    private void grow() {
        throw new UnsupportedOperationException("TODO 4-3 grow");
    }

    // ===== 아래는 완성된 코드 =====

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("큐가 비어 있습니다");
        }
        return elements[front];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return elements.length;
    }

    /** 내부 배열 모습 그대로 (원형으로 돌아간 모습을 눈으로 확인용) */
    public String rawArray() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < elements.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(elements[i] == null ? "_" : elements[i]);
        }
        return sb.append("] front=").append(front).append(" rear=").append(rear).toString();
    }
}
