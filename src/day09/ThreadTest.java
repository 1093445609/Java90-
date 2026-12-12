package src.day09;

/**
 * ============================================================
 *  Day 9 验收测试：多线程基础 / 线程安全三要素 / synchronized
 * ============================================================
 * 运行方式（在 java_test 目录下，加 -Dfile.encoding=UTF-8 防中文乱码）：
 *     javac -encoding UTF-8 -d out src/day09/*.java
 *     java -Dfile.encoding=UTF-8 -cp out src.day09.ThreadTest
 * 交卷标准：最后一行输出 ===== 通过 64 / 失败 0 =====（共 64 条断言，6 组）
 * 空壳基线（导师已实跑）：===== 通过 8 / 失败 56 =====（不崩；8 条意外通过是边界 0 恰好满足）
 *
 * 【本文件由导师提供，冻结，不许修改】（md5 记在 TASK.md，改断言 = 作弊）
 *
 * 你要写的文件：ThreadBasics.java / SyncLab.java / Demo09.java
 * 规格见 02-每日代码实战/D009-线程与线程安全/TASK.md 第 3 步。
 *
 * ------------------------------------------------------------
 * 为什么本测试没有「不加锁会丢数据」这类断言？
 *   线程调度顺序不确定，同一份错代码可能这次丢、下次不丢。
 *   导师不写会随机器状态变脸的断言 —— 确定性是本测试的第一原则：
 *   所有并发都用 join() / CountDownLatch.await() 收口后，只看最终结果。
 *   「不加锁为什么会少」放在 Demo09 观察 + 面试题里讲道理。
 * ------------------------------------------------------------
 */
public class ThreadTest {

    private static int pass = 0;
    private static int fail = 0;

    // ==================== 断言工具 ====================

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    interface Action { void run() throws Exception; }

    /** 返回抛出的异常简单类名；没抛则返回「没抛异常」 */
    private static String exceptionOf(Action a) {
        try { a.run(); return "没抛异常"; }
        catch (Exception e) { return e.getClass().getSimpleName(); }
    }

    /**
     * 防 NPE：把返回值按 | 切成 n 段，不足补「缺段」，null 补「null返回」。
     * 学员空壳返回 null 时测试不崩，只是判 ❌。
     */
    private static String[] parts(String s, int n) {
        String[] r = new String[n];
        if (s == null) {
            for (int i = 0; i < n; i++) r[i] = "null返回";
            return r;
        }
        String[] p = s.split("\\|", -1);
        for (int i = 0; i < n; i++) r[i] = (i < p.length) ? p[i] : "缺段";
        return r;
    }

    private static void group(String title) {
        System.out.println();
        System.out.println("---------- " + title + " ----------");
    }

    // ==================== 组 1：三种创建方式（12 条） ====================

    private static void group1() {
        group("组 1 · 三种创建线程的方式");

        // 线程名用参数传进去，两次调用给不同名字 —— 防止硬编码返回值蒙混
        check("G1-01 byExtends(D9-A)", ThreadBasics.byExtends("D9-A"), "D9-A");
        check("G1-02 byExtends(D9-B)", ThreadBasics.byExtends("D9-B"), "D9-B");
        check("G1-03 byExtends(null) → IAE", exceptionOf(new Action() {
            public void run() { ThreadBasics.byExtends(null); }
        }), "IllegalArgumentException");

        check("G1-04 byRunnable(D9-C)", ThreadBasics.byRunnable("D9-C"), "D9-C");
        check("G1-05 byRunnable(D9-D)", ThreadBasics.byRunnable("D9-D"), "D9-D");
        check("G1-06 byRunnable(空串) → IAE", exceptionOf(new Action() {
            public void run() { ThreadBasics.byRunnable(""); }
        }), "IllegalArgumentException");

        check("G1-07 byCallable(2,3)", ThreadBasics.byCallable(2, 3), 5);
        check("G1-08 byCallable(0,0) 边界0", ThreadBasics.byCallable(0, 0), 0);
        check("G1-09 byCallable(-5,8)", ThreadBasics.byCallable(-5, 8), 3);
        check("G1-10 byCallable(1e6,2e6)", ThreadBasics.byCallable(1000000, 2000000), 3000000);
        check("G1-11 byCallable(0,7) 边界0", ThreadBasics.byCallable(0, 7), 7);
        check("G1-12 byCallable(-3,-4)", ThreadBasics.byCallable(-3, -4), -7);
    }

    // ==================== 组 2：start vs run / 状态 / 中断（14 条） ====================

    private static void group2() {
        group("组 2 · start 与 run / 线程状态 / 中断标志");

        String[] a = parts(ThreadBasics.startVsRun("D9-E"), 2);
        check("G2-01 直接 run 在 main 线程", a[0], "main");
        check("G2-02 start 在新线程 D9-E", a[1], "D9-E");

        String[] b = parts(ThreadBasics.startVsRun("D9-F"), 2);
        check("G2-03 直接 run 仍在 main", b[0], "main");
        check("G2-04 start 在新线程 D9-F", b[1], "D9-F");

        String[] c = parts(ThreadBasics.stateBeforeAndAfter("D9-G"), 3);
        check("G2-05 线程名透传", c[0], "D9-G");
        check("G2-06 start 前是 NEW", c[1], "NEW");
        check("G2-07 join 后是 TERMINATED", c[2], "TERMINATED");

        String[] d = parts(ThreadBasics.stateBeforeAndAfter("D9-H"), 3);
        check("G2-08 线程名透传(换名)", d[0], "D9-H");
        check("G2-09 换名后仍是 NEW", d[1], "NEW");
        check("G2-10 换名后仍是 TERMINATED", d[2], "TERMINATED");

        String[] e = parts(ThreadBasics.interruptFlags("D9-I"), 4);
        check("G2-11 中断采集线程名", e[0], "D9-I");
        check("G2-12 interrupt 后 isInterrupted=true", e[1], "true");
        check("G2-13 Thread.interrupted()=true", e[2], "true");
        check("G2-14 interrupted() 后标志被清空=false", e[3], "false");
    }

    // ==================== 组 3：join 可见性 + daemon（8 条） ====================

    private static void group3() {
        group("组 3 · join 的 happens-before / 守护线程");

        String[] a = parts(ThreadBasics.joinMakesVisible("D9-J"), 2);
        check("G3-01 join 子线程名", a[0], "D9-J");
        check("G3-02 join 后普通字段可见=42", a[1], "42");

        String[] b = parts(ThreadBasics.joinMakesVisible("D9-K"), 2);
        check("G3-03 换名后仍可 join", b[0], "D9-K");
        check("G3-04 换名后字段仍可见=42", b[1], "42");

        String[] c = parts(ThreadBasics.daemonFlag("D9-L"), 4);
        check("G3-05 daemon 名称透传", c[0], "D9-L");
        check("G3-06 默认非守护=false", c[1], "false");
        check("G3-07 setDaemon(true) 后=true", c[2], "true");
        check("G3-08 start 后再设 daemon 抛异常", c[3], "IllegalThreadStateException");
    }

    // ==================== 组 4：synchronized 三写法 + 可重入（16 条） ====================

    private static void group4() {
        group("组 4 · synchronized 三种写法 / 可重入 / 精确计数");

        // synchronized 实例方法：结果必须精确，含 0 边界
        check("G4-01 safeCount(1,1)", SyncLab.safeCount(1, 1), 1);
        check("G4-02 safeCount(0,0) 边界0", SyncLab.safeCount(0, 0), 0);
        check("G4-03 safeCount(2,0) 边界0", SyncLab.safeCount(2, 0), 0);
        check("G4-04 safeCount(0,100) 边界0", SyncLab.safeCount(0, 100), 0);
        check("G4-05 safeCount(4,5000)", SyncLab.safeCount(4, 5000), 20000);
        check("G4-06 safeCount(8,20000)", SyncLab.safeCount(8, 20000), 160000);

        // synchronized(lock) 代码块：同一个锁连调两次不串账
        final Object lock = new Object();
        check("G4-07 syncBlockCount(同锁,3,1000)", SyncLab.syncBlockCount(lock, 3, 1000), 3000);
        check("G4-08 syncBlockCount(同锁再来一次,2,2000)", SyncLab.syncBlockCount(lock, 2, 2000), 4000);
        check("G4-09 syncBlockCount(换把锁,4,500)", SyncLab.syncBlockCount(new Object(), 4, 500), 2000);
        check("G4-10 syncBlockCount(lock=null) → IAE", exceptionOf(new Action() {
            public void run() { SyncLab.syncBlockCount(null, 2, 10); }
        }), "IllegalArgumentException");

        // 静态 synchronized 方法：每次调用开头必须清零，否则连调会累加
        check("G4-11 staticSyncCount(2,1000)", SyncLab.staticSyncCount(2, 1000), 2000);
        check("G4-12 staticSyncCount(4,2000) 不累加", SyncLab.staticSyncCount(4, 2000), 8000);
        check("G4-13 staticSyncCount(0,0) 边界0", SyncLab.staticSyncCount(0, 0), 0);

        // 可重入：递归进 synchronized 方法，返回实际进入层数
        check("G4-14 reentrantDepth(1)", SyncLab.reentrantDepth(1), 1);
        check("G4-15 reentrantDepth(3)", SyncLab.reentrantDepth(3), 3);
        check("G4-16 reentrantDepth(5)", SyncLab.reentrantDepth(5), 5);
    }

    // ==================== 组 5：CountDownLatch + 边界 0（8 条） ====================

    private static void group5() {
        group("组 5 · CountDownLatch 协作 / 边界值 0");

        check("G5-01 latchCount(0) 边界0", SyncLab.latchCount(0), 0);
        check("G5-02 latchCount(1)", SyncLab.latchCount(1), 1);
        check("G5-03 latchCount(3)", SyncLab.latchCount(3), 3);
        check("G5-04 latchCount(8)", SyncLab.latchCount(8), 8);
        check("G5-05 latchCount(16)", SyncLab.latchCount(16), 16);
        check("G5-06 latchCount(32)", SyncLab.latchCount(32), 32);
        check("G5-07 latchCount(-1) → IAE", exceptionOf(new Action() {
            public void run() { SyncLab.latchCount(-1); }
        }), "IllegalArgumentException");
        check("G5-08 latchCount(0) 再跑一次不串账", SyncLab.latchCount(0), 0);
    }

    // ==================== 组 6：锁对象术语精度 + 综合（6 条） ====================

    private static void group6() {
        group("组 6 · 锁对象是谁（术语精度）");

        String[] a = parts(SyncLab.lockTargets(), 2);
        check("G6-01 同步实例方法锁 this", a[0], "this");
        check("G6-02 静态同步方法锁 Class 对象", a[1], "SyncLab.class");

        check("G6-03 safeCount(-1,10) → IAE", exceptionOf(new Action() {
            public void run() { SyncLab.safeCount(-1, 10); }
        }), "IllegalArgumentException");
        check("G6-04 safeCount(2,-5) → IAE", exceptionOf(new Action() {
            public void run() { SyncLab.safeCount(2, -5); }
        }), "IllegalArgumentException");
        check("G6-05 staticSyncCount(-1,1) → IAE", exceptionOf(new Action() {
            public void run() { SyncLab.staticSyncCount(-1, 1); }
        }), "IllegalArgumentException");
        check("G6-06 reentrantDepth(0) 边界0", SyncLab.reentrantDepth(0), 0);
    }

    // ==================== 主流程 ====================

    public static void main(String[] args) {
        System.out.println("===== Day 9 · 多线程基础与线程安全 · 验收测试 =====");
        group1();
        group2();
        group3();
        group4();
        group5();
        group6();
        System.out.println();
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }
}
