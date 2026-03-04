package com.example;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Sequenced Collections デモ (JEP 431)
 *
 * Java 21: FINALIZED → --enable-preview 不要!
 * Java 25: 継続サポート (変化なし)
 *
 * Java 21 で追加された新しいインターフェース群:
 *   SequencedCollection  - 順序を持つコレクションの統一インターフェース
 *   SequencedSet         - 順序を持つ Set
 *   SequencedMap         - 順序を持つ Map
 *
 * 追加されたメソッド:
 *   getFirst() / getLast()          - 最初/最後の要素を取得
 *   addFirst() / addLast()          - 最初/最後に要素を追加
 *   removeFirst() / removeLast()    - 最初/最後の要素を削除して返す
 *   reversed()                      - 逆順のビューを返す
 *
 * Java 21 以前の問題:
 *   - List では list.get(0) と list.get(list.size() - 1) が必要だった
 *   - Deque の peekFirst/peekLast と List の get(0) など API が不統一
 */
public class SequencedCollectionsDemo {

    public static void run() {

        // --- ① SequencedCollection (List) ---
        System.out.println("  [List] SequencedCollection の統一 API:");
        var list = new ArrayList<>(List.of("A", "B", "C", "D", "E"));

        System.out.println("    元のリスト: " + list);
        System.out.println("    getFirst(): " + list.getFirst() + "  getLast(): " + list.getLast());

        list.addFirst("Z");  // 先頭に追加
        list.addLast("F");   // 末尾に追加
        System.out.println("    addFirst(Z)/addLast(F) 後: " + list);

        String removed = list.removeFirst();
        System.out.println("    removeFirst() → \"" + removed + "\", 残り: " + list);

        System.out.println("    reversed(): " + list.reversed());

        // --- ② SequencedMap (LinkedHashMap) ---
        System.out.println("  [LinkedHashMap] SequencedMap の統一 API:");
        var map = new LinkedHashMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);

        System.out.println("    firstEntry(): " + map.firstEntry());
        System.out.println("    lastEntry():  " + map.lastEntry());
        System.out.println("    sequencedKeySet():    " + map.sequencedKeySet());
        System.out.println("    sequencedValues():    " + map.sequencedValues());
        System.out.println("    reversed() firstEntry: " + map.reversed().firstEntry());

        // --- ③ SequencedSet (LinkedHashSet) ---
        System.out.println("  [LinkedHashSet] SequencedSet の統一 API:");
        var set = new LinkedHashSet<>(List.of("X", "Y", "Z"));

        System.out.println("    元のセット: " + set);
        System.out.println("    getFirst(): " + set.getFirst() + "  getLast(): " + set.getLast());
        System.out.println("    reversed(): " + set.reversed());

        set.addFirst("W");
        System.out.println("    addFirst(W) 後: " + set);
    }
}
