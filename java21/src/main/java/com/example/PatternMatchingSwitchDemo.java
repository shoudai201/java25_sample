package com.example;

/**
 * Pattern Matching for switch デモ (JEP 441)
 *
 * Java 21: FINALIZED → --enable-preview 不要!
 * Java 25: 継続サポート (変化なし)
 *
 * Java 16 で instanceof のパターンマッチングが Finalized になり、
 * Java 21 でついに switch にも完全対応。
 *
 * 主な新機能:
 *   - 型によるパターンマッチング (Type Patterns)
 *   - null を case で扱える
 *   - Guard 条件 (when) による絞り込み
 *   - sealed クラスの網羅性チェック
 */
public class PatternMatchingSwitchDemo {

    sealed interface Animal permits Dog, Cat, Bird {}
    record Dog(String name, String breed) implements Animal {}
    record Cat(String name, boolean indoor) implements Animal {}
    record Bird(String name, boolean canFly) implements Animal {}

    public static void run() {

        // --- ① 型パターン: switch で型によって処理を分岐 ---
        System.out.println("  [型パターン] 型に応じて処理を分岐:");
        Object[] objects = { 42, "Hello", 3.14, true, null };
        for (Object o : objects) {
            String desc = switch (o) {
                case Integer i  -> "整数: " + i + " (2倍=" + (i * 2) + ")";
                case String s   -> "文字列: \"" + s + "\" (長さ=" + s.length() + ")";
                case Double d   -> "小数: " + d;
                case Boolean b  -> "真偽値: " + b;
                case null       -> "null を受け取りました";  // ← Java 21: null を case で処理!
                default         -> "その他: " + o.getClass().getSimpleName();
            };
            System.out.println("    " + desc);
        }

        // --- ② Guard 条件 (when) で詳細なフィルタリング ---
        System.out.println("  [when] Guard 条件で詳細なパターン:");
        int[] numbers = { -10, 0, 1, 50, 100, 200 };
        for (int n : numbers) {
            String category = switch ((Integer) n) {
                case Integer i when i < 0    -> "負の数: " + i;
                case Integer i when i == 0   -> "ゼロ";
                case Integer i when i <= 10  -> "小さな正の数: " + i;
                case Integer i when i <= 100 -> "中程度: " + i;
                default                      -> "大きな数: " + n;
            };
            System.out.println("    " + category);
        }

        // --- ③ sealed interface の網羅性チェック ---
        System.out.println("  [sealed] sealed interface で網羅性を保証:");
        Animal[] animals = {
            new Dog("ポチ", "柴犬"),
            new Cat("タマ", true),
            new Bird("ピーちゃん", false)
        };
        for (Animal animal : animals) {
            // ★ sealed + switch: コンパイラが全 permits を網羅しているか検証
            //    new Dog/Cat/Bird を追加したときにコンパイルエラーで気づける
            String info = switch (animal) {
                case Dog(String name, String breed) ->
                        name + " (" + breed + ") はワンと鳴く";
                case Cat(String name, boolean indoor) ->
                        name + " は" + (indoor ? "室内猫" : "外猫");
                case Bird(String name, boolean canFly) ->
                        name + " は" + (canFly ? "飛べる" : "飛べない");
            };
            System.out.println("    " + info);
        }
    }
}
