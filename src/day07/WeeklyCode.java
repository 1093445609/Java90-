package src.day07;

import java.util.Arrays;

/**
 * ============================================================
 *  Day 7 周考 · 编码题（25 分）：手写泛型栈 MyStack<T>
 * ============================================================
 *  覆盖 Week1 三大块：ArrayList 的数组+扩容原理（Day1-2）、
 *  泛型与擦除（Day6）、异常选型（Day5）。
 *
 *  要求：
 *   - 底层用 Object[] 数组（提示：泛型数组不能 new T[]，想想擦除）
 *   - 初始容量 4，装满后扩容 2 倍
 *   - pop / peek 空栈时抛异常：抛哪个你定，但必须在下面的注释里
 *     写一句「为什么选它」，不写理由这题扣 5 分
 *
 *  交卷标准：===== 通过 8 / 失败 0 =====（把这一行发给我）
 */
public class WeeklyCode {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String name, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "OK " : "NG ") + name
                + "    实际=" + actual + "  期望=" + expect);
    }

    /** 断言「这段代码会抛出 RuntimeException 的子类」（具体类型你自己选） */
    private static void checkExc(String name, Runnable r) {
        try {
            r.run();
            fail++;
            System.out.println("NG " + name + "    实际=没有抛任何异常  期望=抛出 RuntimeException 子类");
        } catch (RuntimeException e) {
            pass++;
            System.out.println("OK " + name + "    实际=抛出 " + e.getClass().getSimpleName()
                    + "  期望=RuntimeException 子类");
        }
    }

    // ==================== 你要写的部分 ====================

    static class MyStack<T> {

        // TODO 1: 字段（提示：泛型数组不能 new T[]，用 Object[] + 强转；想想擦除那一课）
        // TODO 2: 构造器——初始容量 4（不写构造器就是默认 0 容量，第一题就崩）

        // 字段：底层用 Object[]，因为泛型擦除后 T 在运行时不存在，不能 new T[]
        private Object[] data;
        private int size;

        // 构造器：初始容量 4
        public MyStack() {
            this.data = new Object[4];
            this.size = 0;
        }

        /**
         * 入栈。满了先扩容（2 倍），再放元素。
         */
        public void push(T item) {
            if (size == data.length) {
                data = Arrays.copyOf(data, data.length * 2);
            }
            data[size++] = item;
        }

        /**
         * 弹出并返回栈顶。
         * 空栈时抛异常。为什么选这个异常：
         * 【答】选 IllegalStateException。因为空栈时调用 pop 不是参数传错了，
         * 而是栈对象当前处于"空"这个状态，不允许执行弹出操作；
         * 换时机（先 push 再 pop）就能解决。
         * 这属于状态不合法，所以用 IllegalStateException 而不是 IllegalArgumentException。
         */
        public T pop() {
            if (size == 0) {
                throw new IllegalStateException("栈为空，无法 pop");
            }
            T item = (T) data[--size];
            data[size] = null; // 防内存泄漏，帮 GC 回收
            return item;
        }

        /**
         * 只看栈顶，不弹出。空栈时抛异常（和 pop 保持同一个理由）。
         */
        public T peek() {
            if (size == 0) {
                throw new IllegalStateException("栈为空，无法 peek");
            }
            return (T) data[size - 1];
        }

        /**
         * 当前元素个数。
         */
        public int size() {
            return size;
        }
    }

    // ==================== 以下是验收断言，不许改 ====================

    public static void main(String[] args) {

        MyStack<String> s = new MyStack<>();

        // 1. 基本计数
        s.push("a"); s.push("b"); s.push("c");
        check("1-入栈3个后size", s.size(), 3);

        // 2. peek 只看不弹
        check("2-peek返回栈顶", s.peek(), "c");
        check("3-peek后size不变", s.size(), 3);

        // 4. pop 后进先出
        check("4-LIFO顺序", s.pop() + "," + s.pop() + "," + s.pop(), "c,b,a");
        check("5-弹空后size", s.size(), 0);

        // 6. 扩容：压 20 个（触发多次扩容），全弹出来顺序不能乱
        for (int i = 1; i <= 20; i++) s.push("v" + i);
        StringBuilder got = new StringBuilder();
        for (int i = 0; i < 20; i++) got.append(s.pop()).append(",");
        StringBuilder want = new StringBuilder();
        for (int i = 20; i >= 1; i--) want.append("v").append(i).append(",");
        check("6-扩容20个LIFO", got.toString(), want.toString());

        // 7、8. 空栈必须抛异常（异常选型对不对，批改时看你的注释）
        checkExc("7-空栈peek抛异常", () -> s.peek());
        checkExc("8-空栈pop抛异常", () -> s.pop());

        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
        if (fail > 0) {
            System.out.println("还有 NG，先修完再交卷。");
        } else {
            System.out.println("全绿。把汇总行发我，继续周考卷的卷面部分。");
        }
    }
}
