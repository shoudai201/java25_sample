package com.example;

import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.Stream;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Stream Gatherers デモ (JEP 485)
 *
 * Java 24 で FINALIZED - Java 25 でも同じコードで動作。
 * Stream に中間操作を自由に追加できる拡張 API。
 *
 * 比較: Java 23 以前は Collectors でしか似た操作ができなかった。
 */
public class StreamGatherersDemo {

    public static void run() {

        // --- windowFixed: 要素を固定サイズのウィンドウに分割 ---
        System.out.println("  [windowFixed] 3つずつのグループに分割:");
        List.of(1, 2, 3, 4, 5, 6, 7)
                .stream()
                .gather(Gatherers.windowFixed(3))
                .forEach(w -> System.out.println("    " + w));

        // --- windowSliding: スライディングウィンドウ ---
        System.out.println("  [windowSliding] サイズ3のスライディングウィンドウ:");
        List.of(1, 2, 3, 4, 5)
                .stream()
                .gather(Gatherers.windowSliding(3))
                .forEach(w -> System.out.println("    " + w));

        // --- scan: 累積中間値を逐次出力 (running total) ---
        System.out.println("  [scan] 累積和 (running total):");
        List.of(1, 2, 3, 4, 5)
                .stream()
                .gather(Gatherers.scan(() -> 0, Integer::sum))
                .forEach(v -> System.out.print("    " + v));
        System.out.println();

        // --- fold: 最終的な集計値のみ出力 ---
        System.out.println("  [fold] 合計値 (最終結果のみ):");
        List.of(1, 2, 3, 4, 5)
                .stream()
                .gather(Gatherers.fold(() -> 0, Integer::sum))
                .forEach(v -> System.out.println("    " + v));

        // --- カスタム Gatherer: N件ごとに処理 ---
        System.out.println("  [カスタム] 偶数のみ取り出して大文字に変換:");
        List.of("apple", "banana", "cherry", "date", "elderberry")
                .stream()
                .gather(Gatherers.windowFixed(2))  // 2つずつペア化
                .map(pair -> pair.get(0).toUpperCase()) // 最初の要素を大文字に
                .forEach(s -> System.out.println("    " + s));
    }
}
