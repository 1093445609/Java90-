package src.day09;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 *  Demo09：Day 9 业务用例（2 条，共 4 条断言）+ 业务 3 问
 * ============================================================
 *  骨架由导师预建（check / 汇总行已写好），你只做两件事：
 *    1. 在 main 里按 TODO 注释补 2 条用例的代码，每条用例写 2 条 check，共 4 条
 *    2. 在下面头部注释的【答】后面填业务 3 问（直接填，不要另起注释块复述题目）
 *  运行 Demo09，交卷标准：===== 通过 4 / 失败 0 =====
 *
 * ------------------------------------------------------------
 *以下是补全后的 Demo09.java 代码及业务三问的回答。
 *
 * 1. 业务三问回答
 * ‌① 线上有个「接口调用次数」计数器，多个请求线程同时 +1。
 * 你用 volatile int、synchronized，还是 AtomicLong / LongAdder？说出你选哪个、以及至少 2 条判断依据。‌
 *
 * 【答】
 *
 * 首选 LongAdder‌（高并发场景）或 AtomicLong‌（中低并发场景）。
 *
 * 判断依据：
 * 1. count++ 是非原子操作（读-改-写三步），volatile 仅保证可见性不保证原子性，会导致数据丢失；
 * 2. synchronized 在高竞争下上下文切换开销大，而 LongAdder 采用分段累加机制，能显著减少 CAS 冲突，性能优于 AtomicLong。
 *
 * ‌② 按「谁 / 什么时候 / 会怎样 / 怎么修」四格说清这个坑：「我给计数器加了 volatile，为什么多线程 +1 结果还是少？」‌
 *
 * 【答】
 *
 * ‌谁‌：多个并发线程；‌什么时候‌：执行 counter++ 时；‌会怎样‌：因 ++ 包含读取、加1、写回三步，线程A读取旧值后，线程B也读取了同一旧值，
 * 导致A和B写回时覆盖彼此的结果，造成计数丢失；‌怎么修‌：使用 AtomicInteger 的 incrementAndGet() 方法，
 * 或在同步块中使用 synchronized 锁住递增逻辑。
 *
 * ‌③ 从 HashMap 并发扩容成环（JDK7 头插）、fail-fast 的 modCount、CopyOnWriteArrayList 里任选一个，
 * 说清「为什么集合不是线程安全的」，以及线上遇到多线程读写时你会怎么选。‌
 *
 * 【答】
 *
 * 选 HashMap‌。原因：多线程同时 put 导致扩容时链表形成环形结构，next 指针闭环，get 时死循环 CPU 100%（JDK7）。
 *
 * 选型方案：
 * 1. ConcurrentHashMap‌：适合高频读写，分段锁/CAS 保证线程安全且性能好
 * 2. Collections.synchronizedMap‌：适合低频场景，全表锁性能较差。取舍：高并发必选 ConcurrentHashMap，避免死锁和性能瓶颈。
 * ------------------------------------------------------------
 */
public class Demo09 {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    public static void main(String[] args) throws Exception {

        // ========== 用例 ①：加锁版必须精确，一个都不能丢（2 条 check） ==========
        // 背景：统计 4 个线程各写 5000 次调用次数，业务要求「精确 20000，一次都不能少」。
        // 提示：调 SyncLab.safeCount(4, 5000)；再调 SyncLab.latchCount(8) 验协作。
        //       两条 check 分别断言这两个返回值 == 20000 和 == 8。
        //
        // TODO 在这里写用例 ① 的两条 check

        // 第一条 check：验证线程安全计数器的准确性
        long safeResult = SyncLab.safeCount(4, 5000);
        check("用例1-安全计数", safeResult, 20000L);

        // 第二条 check：验证 CountDownLatch 协作机制（假设 latchCount 返回参与的线程数或特定值）
        long latchResult = SyncLab.latchCount(8);
        check("用例1-协作计数", latchResult, 8L);


        // ========== 用例 ②：不加锁版「亲眼看到丢数据」（2 条 check） ==========
        // 背景：故意写一个裸 int 计数器（不加 synchronized、不用 AtomicInteger），
        //       起 4 个线程各 +5000 次，用 join() 收口后打印实际值。
        // 提示：断言①「实际值 <= 20000」（丢了只会更少，绝不会多）；
        //       断言②「SyncLab.safeCount(4, 5000) == 20000」作对照。
        //       再 System.out.println 把裸计数器的实际值打出来，观察它比 20000 少多少。
        // 注意：这两条断言故意不要求裸计数器等于某个固定值 —— 调度顺序不确定，
        //       导师不写会变脸的断言；丢多少写在业务 3 问 ② 里讲道理。
        //
        // TODO 在这里写用例 ② 的两条 check

        // 实现裸计数器逻辑
        final int[] unsafeCounter = {0}; // 使用数组包裹 int 以便在匿名内部类中修改，或者使用成员变量
        int threadNum = 4;
        int times = 5000;
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < threadNum; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < times; j++) {
                    unsafeCounter[0]++; // 非原子操作，线程不安全
                }
            });
            threads.add(t);
            t.start();
        }

        // 等待所有线程结束
        for (Thread t : threads) {
            t.join();
        }

        int unsafeResult = unsafeCounter[0];

        // 打印观察值
        System.out.println("⚠️  裸计数器实际值: " + unsafeResult + " (期望 20000, 通常小于此值)");

        // 断言①：实际值 <= 20000
        check("用例2-不安全计数上限", unsafeResult <= 20000, true);

        // 断言②：对照组的 SafeCount 依然精确等于 20000
        long safeResultCheck = SyncLab.safeCount(4, 5000);
        check("用例2-安全计数对照", safeResultCheck, 20000L);

        System.out.println();
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }

}
