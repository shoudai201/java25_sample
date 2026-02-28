package com.example;

// ★ Module Import Declarations (JEP 494 / JEP 511)
// この1行で java.base モジュールが export する全パッケージの型が使えるようになる!
//
// Java 23 以前はこれを個別に書く必要があった:
//   import java.util.List;
//   import java.util.Map;
//   import java.util.ArrayList;
//   import java.util.stream.Stream;
//   import java.util.stream.Collectors;
//   import java.util.function.Function;
//   import java.util.Optional;
//   ... (数十行)
import module java.base;

/**
 * "import module java.base;" を実際に使うクラス
 *
 * Java 24: --enable-preview 必須 (2nd Preview)
 * Java 25: フラグ不要 (Finalized as JEP 511)
 *
 * このファイルは java24 / java25 両モジュールで全く同じコードを使用。
 * 違いはビルド設定の --enable-preview フラグの有無のみ。
 */
public class ModuleImportExample {

    public static void demonstrate() {
        // import module java.base; により、以下の型が import 宣言なしで使える:
        // List, Map, HashMap, Stream, Collectors, Optional, Function, ...

        // java.util.List (import 不要!)
        List<String> languages = List.of("Java", "Kotlin", "Scala", "Groovy");

        // java.util.Map (import 不要!)
        Map<String, Integer> versions = Map.of(
                "Java",   25,
                "Kotlin",  2,
                "Scala",   3
        );

        // java.util.stream.Stream, java.util.Optional (import 不要!)
        Optional<String> latest = languages.stream()
                .filter(l -> l.startsWith("J"))
                .findFirst();

        // java.util.ArrayList (import 不要!)
        var mutableList = new ArrayList<>(languages);
        mutableList.add("Clojure");

        System.out.println("  言語一覧: " + languages);
        System.out.println("  バージョン: " + versions);
        System.out.println("  J で始まる最初の言語: " + latest.orElse("なし"));
        System.out.println("  変更可能リスト: " + mutableList);

        // java.util.stream.Collectors (import 不要!)
        String joined = languages.stream()
                .collect(Collectors.joining(", "));
        System.out.println("  カンマ区切り: " + joined);
    }
}
