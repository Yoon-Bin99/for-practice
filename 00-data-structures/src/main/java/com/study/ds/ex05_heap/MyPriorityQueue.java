package com.study.ds.ex05_heap;

import java.util.Arrays;
import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * [실습 5] 이진 힙으로 만든 우선순위 큐 (java.util.PriorityQueue 와 같은 구조)
 *
 * 힙 규칙: 부모는 항상 자식보다 우선순위가 높다(최소 힙이면 더 작다). 형제끼리 순서는 상관없다.
 *
 * 트리를 "배열"로 저장한다 (노드 번호 = 배열 인덱스)
 *
 *              [0] 10
 *            /        \
 *        [1] 20       [2] 40
 *        /    \        /
 *    [3] 50 [4] 30 [5] 60          배열: [10, 20, 40, 50, 30, 60]
 *
 *   부모 = (i - 1) / 2,  왼쪽 자식 = 2i + 1,  오른쪽 자식 = 2i + 2   (아래 완성된 코드에 있음)
 *
 * 핵심 포인트
 *  - 가장 우선순위 높은 값은 항상 [0] → peek 은 O(1)
 *  - 넣기/꺼내기는 트리 높이만큼만 자리를 바꾸면 되므로 O(log n)
 *  - 전체가 정렬된 상태가 아니다! 배열을 그대로 출력하면 정렬돼 보이지 않는 게 정상이다.
 *
 * 제네릭 포인트
 *  - 비교 방법을 Comparator<? super T> 로 받는다. (Task 를 비교하는 Comparator 뿐 아니라
 *    Task 의 부모 타입을 비교하는 Comparator 도 받을 수 있게 → 01-java-basics 의 PECS 와 같은 이유)
 *  - minHeap() 의 <E extends Comparable<? super E>> 는 "자기 자신과 비교할 수 있는 타입만" 받겠다는 뜻.
 */
public class MyPriorityQueue<T> {

    private static final int DEFAULT_CAPACITY = 8;

    private T[] heap;
    private int size;
    private final Comparator<? super T> comparator;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue(Comparator<? super T> comparator) {
        this.heap = (T[]) new Object[DEFAULT_CAPACITY];
        this.comparator = comparator;
    }

    /** Comparable 을 구현한 타입(Integer, String 등)은 Comparator 없이 "작은 값 우선"으로 만든다. */
    public static <E extends Comparable<? super E>> MyPriorityQueue<E> minHeap() {
        return new MyPriorityQueue<>(Comparator.naturalOrder());
    }

    /**
     * TODO 5-1. 넣기
     *  1) 꽉 찼으면 heap = Arrays.copyOf(heap, heap.length * 2)
     *  2) 맨 끝(heap[size])에 넣고
     *  3) siftUp(size) 로 제자리를 찾아 올라가게 한 뒤
     *  4) size 증가
     */
    public void offer(T value) {
        throw new UnsupportedOperationException("TODO 5-1 offer");
    }

    /**
     * TODO 5-2. 꺼내기 (가장 우선순위 높은 값)
     *  1) 비어 있으면 NoSuchElementException("큐가 비어 있습니다")
     *  2) top = heap[0] 를 꺼내 두고
     *  3) 맨 끝 원소를 [0] 으로 옮긴다: size 감소 → heap[0] = heap[size] → heap[size] = null
     *  4) 남은 원소가 있으면 siftDown(0) 로 제자리를 찾아 내려가게 한다
     *  5) top 반환
     *  - 생각해 보기: 왜 [0] 을 지우고 전부 당기지 않고, "맨 끝 원소"를 [0] 으로 올릴까?
     */
    public T poll() {
        throw new UnsupportedOperationException("TODO 5-2 poll");
    }

    /**
     * TODO 5-3. 위로 올라가며 자리 찾기 (offer 후)
     *  - index 가 0 보다 큰 동안 반복
     *    · parent = parent(index)
     *    · compare(heap[index], heap[parent]) >= 0 이면 (부모가 이미 우선) 멈춘다
     *    · 아니면 swap(index, parent) 후 index = parent
     *
     *  예) [10, 20, 40, 50, 30] 에 5 를 넣으면
     *      [10, 20, 40, 50, 30, 5] → 5 와 부모 40 교환 → 5 와 부모 10 교환 → [5, 20, 10, 50, 30, 40]
     */
    private void siftUp(int index) {
        throw new UnsupportedOperationException("TODO 5-3 siftUp");
    }

    /**
     * TODO 5-4. 아래로 내려가며 자리 찾기 (poll 후)
     *  - 왼쪽 자식이 있는 동안(left(index) < size) 반복
     *    · child = 왼쪽 자식
     *    · 오른쪽 자식이 있고(right < size) 오른쪽이 더 우선이면 child = 오른쪽
     *      → 두 자식 중 "더 우선인 쪽"과 비교해야 교환 후에도 힙 규칙이 유지된다
     *    · compare(heap[index], heap[child]) <= 0 이면 멈춘다
     *    · 아니면 swap(index, child) 후 index = child
     */
    private void siftDown(int index) {
        throw new UnsupportedOperationException("TODO 5-4 siftDown");
    }

    // ===== 아래는 완성된 코드 =====

    private static int parent(int i) {
        return (i - 1) / 2;
    }

    private static int left(int i) {
        return 2 * i + 1;
    }

    private static int right(int i) {
        return 2 * i + 2;
    }

    /** 음수면 a 가 더 우선, 0 이면 같음, 양수면 b 가 더 우선 */
    private int compare(T a, T b) {
        return comparator.compare(a, b);
    }

    private void swap(int i, int j) {
        T tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("큐가 비어 있습니다");
        }
        return heap[0];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    /** 모든 부모가 자식보다 우선순위가 높거나 같은지 (힙 규칙 검사용) */
    public boolean isValidHeap() {
        for (int i = 1; i < size; i++) {
            if (compare(heap[parent(i)], heap[i]) > 0) {
                return false;
            }
        }
        return true;
    }
}
