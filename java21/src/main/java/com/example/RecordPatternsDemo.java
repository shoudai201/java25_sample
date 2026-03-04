package com.example;

/**
 * Record Patterns デモ (JEP 440)
 *
 * Java 21: FINALIZED → --enable-preview 不要!
 * Java 25: 継続サポート (変化なし)
 *
 * Record Patterns とは:
 *   instanceof や switch のパターンマッチングで、
 *   Record のコンポーネントを直接分解 (deconstruct) できる機能。
 *   ネストした Record も一度に分解可能。
 */
public class RecordPatternsDemo {

    // --- Record 定義 ---
    record Point(int x, int y) {}
    record Line(Point start, Point end) {}

    sealed interface Shape permits Circle, Rect, Triangle {}
    record Circle(Point center, double radius) implements Shape {}
    record Rect(Point topLeft, Point bottomRight) implements Shape {}
    record Triangle(Point a, Point b, Point c) implements Shape {}

    public static void run() {

        // --- ① instanceof でのレコード分解 ---
        System.out.println("  [instanceof] レコードのコンポーネントを直接取り出す:");
        Object obj = new Point(3, 4);
        if (obj instanceof Point(int x, int y)) {
            // Java 20 以前: if (obj instanceof Point p) { int x = p.x(); int y = p.y(); }
            System.out.println("    Point: x=" + x + ", y=" + y);
        }

        // --- ② ネストした Record の分解 ---
        System.out.println("  [ネスト] ネストしたレコードを一度に分解:");
        Object line = new Line(new Point(0, 0), new Point(10, 10));
        if (line instanceof Line(Point(int x1, int y1), Point(int x2, int y2))) {
            System.out.println("    Line: (" + x1 + "," + y1 + ") → (" + x2 + "," + y2 + ")");
            double length = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
            System.out.println("    長さ: " + String.format("%.2f", length));
        }

        // --- ③ switch 式でのレコードパターン (JEP 441 との組み合わせ) ---
        System.out.println("  [switch] sealed interface + Record Patterns:");
        Shape[] shapes = {
            new Circle(new Point(0, 0), 5.0),
            new Rect(new Point(1, 1), new Point(4, 3)),
            new Triangle(new Point(0, 0), new Point(3, 0), new Point(0, 4))
        };

        for (Shape shape : shapes) {
            String desc = switch (shape) {
                case Circle(Point(int cx, int cy), double r) ->
                        String.format("円: 中心(%d,%d) 半径%.1f 面積=%.2f", cx, cy, r, Math.PI * r * r);
                case Rect(Point(int x1, int y1), Point(int x2, int y2)) ->
                        String.format("矩形: (%d,%d)-(%d,%d) 面積=%d",
                                x1, y1, x2, y2, Math.abs(x2 - x1) * Math.abs(y2 - y1));
                case Triangle(Point a, Point b, Point c) ->
                        "三角形: " + a + " " + b + " " + c;
            };
            System.out.println("    " + desc);
        }
    }
}
