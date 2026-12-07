package com.study.ds.ex02_linkedlist;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * [실습 2] 이중 연결 리스트 직접 구현 (java.util.LinkedList 와 같은 구조)
 *
 * 구조: 노드가 앞(prev)과 뒤(next)를 서로 가리킨다
 *
 *   head                              tail
 *    ↓                                 ↓
 *   [a] ⇄ [b] ⇄ [c] ⇄ [d]
 *   prev=null                         next=null
 *
 * 핵심 포인트
 *  - 앞/뒤 추가·삭제는 연결만 바꾸면 되므로 O(1)  → ArrayList 보다 유리
 *  - 인덱스로 찾기는 처음부터 따라가야 하므로 O(n) → ArrayList 보다 불리
 *  - 연결을 바꿀 때마다 "양쪽 방향(prev, next)"과 "head, tail" 을 모두 맞춰야 한다. 버그가 가장 많이 나는 곳.
 *
 * 제네릭 포인트
 *  - Node<T> 처럼 내부 클래스도 제네릭으로 만든다. static 이므로 바깥 클래스의 T 와는 별개의 T 다.
 */
public class MyLinkedList<T> implements Iterable<T> {

    private static final class Node<T> {
        T value;
        Node<T> prev;
        Node<T> next;

        Node(Node<T> prev, T value, Node<T> next) {
            this.prev = prev;
            this.value = value;
            this.next = next;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    /**
     * TODO 2-1. 맨 앞에 추가
     *  1) 새 노드를 만든다: prev = null, next = 기존 head
     *  2) head 를 새 노드로 바꾼다
     *  3) 리스트가 비어 있었다면(기존 head == null) tail 도 새 노드
     *     아니라면 기존 head 의 prev 가 새 노드를 가리키게
     *  4) size 증가
     */
    public void addFirst(T value) {
        throw new UnsupportedOperationException("TODO 2-1 addFirst");
    }

    /**
     * TODO 2-2. 맨 뒤에 추가 (2-1 의 거울 버전)
     *  - 새 노드: prev = 기존 tail, next = null
     *  - 비어 있었다면 head 도 새 노드, 아니라면 기존 tail 의 next 가 새 노드
     */
    public void addLast(T value) {
        throw new UnsupportedOperationException("TODO 2-2 addLast");
    }

    /**
     * TODO 2-3. index 번째 노드 찾기 (범위 검사는 호출하는 쪽에서 이미 했다고 가정)
     *  - index 가 앞쪽 절반(index < size / 2)이면 head 부터 next 로 index 번 이동
     *  - 뒤쪽 절반이면 tail 부터 prev 로 (size - 1 - index) 번 이동
     *  - 포인트: 이중 연결이라 가까운 쪽에서 출발할 수 있다 → 최악 n/2 번. (그래도 O(n))
     */
    private Node<T> node(int index) {
        throw new UnsupportedOperationException("TODO 2-3 node(index)");
    }

    /**
     * TODO 2-4. 중간에 끼워 넣기 (index 위치에 있던 노드 "앞에" 넣는다)
     *  - index == size 면 addLast 와 같다 (아래에 처리되어 있음)
     *  1) succ = node(index)       ← 새 노드 뒤에 올 노드
     *     pred = succ.prev          ← 새 노드 앞에 올 노드 (맨 앞이면 null)
     *  2) 새 노드: prev = pred, next = succ
     *  3) succ.prev = 새 노드
     *  4) pred 가 null 이면 head = 새 노드, 아니면 pred.next = 새 노드
     *  5) size 증가
     *
     *     pred ⇄ succ   →   pred ⇄ [new] ⇄ succ
     */
    public void add(int index, T value) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("index: " + index + ", size: " + size);
        }
        if (index == size) {
            addLast(value);
            return;
        }
        // TODO 2-4. 위 1) ~ 5) 를 구현하고 아래 throw 를 지우세요
        throw new UnsupportedOperationException("TODO 2-4 add(index, value)");
    }

    /**
     * TODO 2-5. 노드 떼어내기 (remove, removeFirst, removeLast 가 모두 이것을 사용)
     *  1) prev = node.prev, next = node.next
     *  2) 앞쪽 연결: prev 가 null 이면(맨 앞 노드) head = next, 아니면 prev.next = next
     *  3) 뒤쪽 연결: next 가 null 이면(맨 뒤 노드) tail = prev, 아니면 next.prev = prev
     *  4) 떼어낸 노드의 prev, next, value 를 null 로 정리 (GC 도움)
     *  5) size 감소, 원래 값 반환
     *
     *     prev ⇄ [node] ⇄ next   →   prev ⇄ next
     *
     *  - 생각해 보기: 노드가 하나뿐일 때 2), 3) 을 거치면 head, tail 이 어떻게 될까?
     */
    private T unlink(Node<T> node) {
        throw new UnsupportedOperationException("TODO 2-5 unlink");
    }

    // ===== 아래는 완성된 코드 (위의 메서드를 사용) =====

    public void add(T value) {
        addLast(value);
    }

    public T get(int index) {
        checkIndex(index);
        return node(index).value;
    }

    public T remove(int index) {
        checkIndex(index);
        return unlink(node(index));
    }

    public T removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("리스트가 비어 있습니다");
        }
        return unlink(head);
    }

    public T removeLast() {
        if (tail == null) {
            throw new NoSuchElementException("리스트가 비어 있습니다");
        }
        return unlink(tail);
    }

    public T getFirst() {
        if (head == null) {
            throw new NoSuchElementException("리스트가 비어 있습니다");
        }
        return head.value;
    }

    public T getLast() {
        if (tail == null) {
            throw new NoSuchElementException("리스트가 비어 있습니다");
        }
        return tail.value;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index: " + index + ", size: " + size);
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T value = current.value;
                current = current.next;
                return value;
            }
        };
    }

    /** 앞에서 뒤로 (next 연결 확인용) */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<T> n = head; n != null; n = n.next) {
            sb.append(n.value);
            if (n.next != null) {
                sb.append(", ");
            }
        }
        return sb.append("]").toString();
    }

    /** 뒤에서 앞으로 (prev 연결 확인용) */
    public String toReverseString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<T> n = tail; n != null; n = n.prev) {
            sb.append(n.value);
            if (n.prev != null) {
                sb.append(", ");
            }
        }
        return sb.append("]").toString();
    }
}
