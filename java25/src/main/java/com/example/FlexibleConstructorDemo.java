package com.example;

/**
 * Flexible Constructor Bodies デモ (JEP 492)
 *
 * Java 24: 3rd PREVIEW → --enable-preview 必須
 * Java 25: JEP 513 として FINALIZED → フラグ不要!
 *
 * 変更内容:
 *   Before (Java 23 以前): super() や this() は コンストラクタの「最初の文」でなければならなかった
 *   After  (Java 24+):     super()/this() 呼び出し前にコードを書けるようになった
 *
 * 用途:
 *   - 引数の検証 (バリデーション)
 *   - 引数の変換 (前処理)
 *   - フィールドの事前初期化
 *
 * コードは Java 24/25 で全く同じ。違いはビルド設定のみ。
 */
public class FlexibleConstructorDemo {

    public static void run() {
        System.out.println("  [引数検証] 負の半径を絶対値に変換してから親コンストラクタへ:");
        var circle = new Circle(-5.0);
        System.out.println("    入力: -5.0 → Circle.radius = " + circle.getRadius());

        System.out.println("  [引数変換] トリム＋大文字化してから親コンストラクタへ:");
        var employee = new Employee("  alice smith  ", -50_000);
        System.out.println("    名前: '" + employee.getName() + "'");
        System.out.println("    給与: " + employee.getSalary());

        System.out.println("  [ローカル変数] 共通計算結果を両方の引数に使用:");
        var rectangle = new Rectangle(3.0, 4.0);
        System.out.println("    面積: " + rectangle.getArea() + ", 対角線: " + String.format("%.2f", rectangle.getDiagonal()));
    }
}

// ── Shape 基底クラス ────────────────────────────────────────
class Shape {
    protected final String type;
    protected final double primarySize;

    Shape(String type, double primarySize) {
        if (primarySize < 0) throw new IllegalArgumentException("サイズは0以上必須: " + primarySize);
        this.type = type;
        this.primarySize = primarySize;
        System.out.println("    Shape 初期化: type=" + type + ", size=" + primarySize);
    }
}

// ── Circle - super() 前に引数を加工 ──────────────────────────
class Circle extends Shape {

    Circle(double radius) {
        // ★ JEP 492 の核心: super() の前にコードを書ける!
        // Java 23 以前は: super("circle", Math.abs(radius)); // これしかできなかった
        // Java 24 以降は: super() 呼び出し前に任意のコードが書ける

        double validatedRadius = Math.abs(radius); // ← super() より前!
        System.out.println("    検証前: " + radius + " → 検証後: " + validatedRadius);

        super("circle", validatedRadius); // ← super() は最初の文でなくてOK
    }

    double getRadius() {
        return primarySize;
    }
}

// ── Person 基底クラス ─────────────────────────────────────────
class Person {
    protected final String name;

    Person(String name) {
        this.name = name;
    }

    String getName() { return name; }
}

// ── Employee - 複数の引数を前処理 ─────────────────────────────
class Employee extends Person {
    private final int salary;

    Employee(String name, int salary) {
        // ★ 複数の前処理を super() 前に行える
        String processedName = name.trim().toUpperCase(); // トリム + 大文字化
        int adjustedSalary   = Math.max(salary, 0);       // 負の給与は0に補正
        System.out.println("    名前加工: '" + name.trim() + "' → '" + processedName + "'");
        System.out.println("    給与補正: " + salary + " → " + adjustedSalary);

        super(processedName);    // ← super() は最初の文でなくてOK
        this.salary = adjustedSalary;
    }

    int getSalary() { return salary; }
}

// ── Rectangle - ローカル変数を複数の引数に再利用 ─────────────────
class Rectangle extends Shape {
    private final double height;
    private final double diagonal;

    Rectangle(double width, double height) {
        // ★ 計算結果をローカル変数に保存して super() と this フィールドに使える
        double calculatedDiagonal = Math.sqrt(width * width + height * height);
        System.out.println("    対角線計算: sqrt(" + width + "^2 + " + height + "^2) = "
                + String.format("%.2f", calculatedDiagonal));

        super("rectangle", width);         // ← super() は最初の文でなくてOK
        this.height = height;
        this.diagonal = calculatedDiagonal; // ← super() 前の計算結果を利用!
    }

    double getArea()     { return primarySize * height; }
    double getDiagonal() { return diagonal; }
}
