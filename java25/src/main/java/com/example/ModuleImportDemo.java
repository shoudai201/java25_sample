package com.example;

/**
 * Module Import Declarations デモ (JEP 494)
 *
 * Java 24: 2nd PREVIEW → --enable-preview 必須
 * Java 25: JEP 511 として FINALIZED → フラグ不要!
 *
 * 変更内容:
 *   Before (Java 23 以前): 使う型を全て個別に import する必要があった
 *   After  (Java 24+):     "import module <モジュール名>;" 一行でモジュール全体を import できる
 *
 * 例:
 *   // 従来
 *   import java.util.List;
 *   import java.util.Map;
 *   import java.util.HashMap;
 *   import java.util.stream.Stream;
 *   import java.util.stream.Collectors;
 *   // ... 何十行も
 *
 *   // JEP 494/511 以降
 *   import module java.base;  // これ1行で java.base の全型が使える!
 *
 * 実際のコードは ModuleImportExample.java 参照
 *   (そちらに "import module java.base;" の実際の使用例あり)
 */
public class ModuleImportDemo {

    public static void run() {
        System.out.println("  import module 構文のデモ (ModuleImportExample を参照):");
        System.out.println("  Java 24: --enable-preview が必要");
        System.out.println("  Java 25: フラグ不要 (Finalized)");
        System.out.println();
        ModuleImportExample.demonstrate();
    }
}
