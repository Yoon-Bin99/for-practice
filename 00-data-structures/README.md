# 00-data-structures · 자료구조 직접 구현 실습

자바 컬렉션(`ArrayList`, `LinkedList`, `Stack`, `ArrayDeque`, `PriorityQueue`)이 안에서 어떻게 동작하는지 **제네릭으로 직접 만들어 보는** 실습입니다.
순수 자바(21)만 사용합니다. 외부 라이브러리가 없으니 IntelliJ에서 바로 실행됩니다.

## 진행 방법

1. 각 패키지의 클래스에서 `TODO` 주석을 읽고 비어 있는 부분을 구현합니다. 빈칸에는 컴파일이 되도록 `throw new UnsupportedOperationException("TODO ...")`가 들어 있으니 지우고 작성하세요.
2. 같은 패키지의 `ExNNMain`을 실행합니다.
3. 콘솔에 `✅`가 나오면 성공, `❌`는 결과가 다름, `⏳`는 아직 구현하지 않은 TODO입니다.

> `MyArrayList.remove`(1-4)는 메서드 **중간에 빈칸**이 있습니다. 예외 없이 실행되지만 실제로 지우지 않아서, 채우기 전까지 `❌`가 나옵니다.

## 실습 목록

| 패키지 | 주제 | TODO | 핵심 포인트 |
|---|---|---|---|
| `ex01_arraylist` | `MyArrayList<T>` | 1-1 ~ 1-7 | `(T[]) new Object[]`(타입 소거), 2배 확장, 밀기·당기기 O(n), `Objects.equals`(Integer 캐시 함정), `Iterable` |
| `ex02_linkedlist` | `MyLinkedList<T>` (이중 연결) | 2-1 ~ 2-5 | 앞뒤 추가·삭제 O(1), 가까운 쪽에서 탐색, `prev`·`next`·`head`·`tail` 동시에 맞추기 |
| `ex03_stack` | `MyStack<T>`, 괄호 검사 | 3-1 ~ 3-4 | 상속 대신 조합, top 을 맨 뒤에 두는 이유, LIFO 활용 |
| `ex04_queue` | `MyArrayQueue<T>` (원형 배열) | 4-1 ~ 4-3 | `% 길이`로 돌아가기, 비었는지/꽉 찼는지는 `size`로, 돌아간 상태에서 확장 |
| `ex05_heap` | `MyPriorityQueue<T>` (이진 힙) | 5-1 ~ 5-4 | 트리를 배열로, `siftUp`·`siftDown` O(log n), `Comparator<? super T>` |

## 권장 순서

`ex01 → ex02 → ex03 → ex04 → ex05`

- `ex03_stack`은 `ex01`의 `MyArrayList`를 사용합니다. **ex01을 먼저 끝내야** 동작합니다.
- 이 모듈을 끝내면 `01-java-basics`의 `MyHashMap`(배열 + 연결 리스트)과 PECS 실습이 훨씬 수월합니다.

## 끝낸 뒤 정리해 보기

직접 구현한 코드를 보면서 시간 복잡도를 채워 보세요.

| 연산 | MyArrayList | MyLinkedList | MyArrayQueue | MyPriorityQueue |
|---|---|---|---|---|
| 맨 뒤 추가 | | | | (offer) |
| 맨 앞 삭제 | | | (poll) | (poll) |
| 인덱스로 조회 | | | - | - |
| 중간 삽입 | | | - | - |
| 값으로 찾기 | | | - | - |

## 더 해 보기

- `MyLinkedList`로 `MyStack`을 다시 만들어 보세요. top 을 어느 쪽에 두는 게 좋을까요?
- `MyArrayQueue`에 맨 앞에도 넣을 수 있는 `offerFirst`를 추가해 덱(Deque)으로 만들어 보세요. (`front = (front - 1 + 길이) % 길이`)
- `MyPriorityQueue`로 "숫자 n개 중 가장 큰 k개"를 O(n log k)에 구해 보세요. (크기 k 인 최소 힙 유지)
- 이진 탐색 트리(BST) `MyTreeMap<K extends Comparable<K>, V>`를 만들어 보세요. 정렬된 순서로 넣으면 왜 느려질까요?
