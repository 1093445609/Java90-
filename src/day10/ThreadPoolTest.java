package src.day10;

/**
 * ============================================================
 *  Day 10 验收测试：线程池 / 原子类 / JUC 同步工具
 * ============================================================
 * 运行方式（在 java_test 目录下，加 -Dfile.encoding=UTF-8 防中文乱码）：
 *     javac -encoding UTF-8 -d out src/day10/*.java
 *     java -Dfile.encoding=UTF-8 -cp out src.day10.ThreadPoolTest
 * 交卷标准：最后一行输出 ===== 通过 66 / 失败 0 =====（共 66 条断言，6 组）
 * 空壳基线（导师已实跑）：===== 通过 N / 失败 M =====（不崩；少数几条边界 0 恰好满足）
 *
 * 【本文件由导师提供，冻结，不许修改】（md5 记在 TASK.md，改断言 = 作弊）
 *
 * 你要写的文件：PoolLab.java / JucLab.java / Demo10.java
 * 规格见 02-每日代码实战/D010-线程池与JUC实战/TASK.md 第 3 步。
 *
 * ------------------------------------------------------------
 * 第一原则：确定性。所有并发都用 join() / CountDownLatch.await() /
 *   Future.get() / awaitTermination() 收口后，只看最终结果。
 *   绝不写「某次调度恰好如何」的断言（那会让写对的人背锅）。
 * ------------------------------------------------------------
 */
public class ThreadPoolTest {

    private static int pass = 0;
    private static int fail = 0;

    // ==================== 断言工具 ====================

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    /** 数值断言专用：实际值 <= 期望上界（用于 semaphore 峰值这类「不超过」的断言） */
    private static void checkLE(String caseName, int actual, int upper) {
        boolean ok = actual <= upper;
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  上界=" + upper);
    }

    interface Action { void run() throws Exception; }

    /** 返回抛出的异常简单类名；没抛则返回「没抛异常」 */
    private static String exceptionOf(Action a) {
        try { a.run(); return "没抛异常"; }
        catch (Exception e) { return e.getClass().getSimpleName(); }
    }

    /** 返回值按 | 切成 n 段，null 补「null返回」，不足补「缺段」——防空壳 NPE 中断测试 */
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

    // ==================== 组 1：线程池创建与执行（12 条） ====================

    private static void group1() {
        group("组 1 · 线程池创建与执行");

        check("G1-01 fixedPoolSum(2,100)", PoolLab.fixedPoolSum(2, 100), 100);
        check("G1-02 fixedPoolSum(4,1000)", PoolLab.fixedPoolSum(4, 1000), 1000);
        check("G1-03 fixedPoolSum(1,50)", PoolLab.fixedPoolSum(1, 50), 50);
        check("G1-04 fixedPoolSum(0,10) → IAE", exceptionOf(new Action() {
            public void run() { PoolLab.fixedPoolSum(0, 10); }
        }), "IllegalArgumentException");
        check("G1-05 fixedPoolSum(2,0) → 0", PoolLab.fixedPoolSum(2, 0), 0);

        check("G1-06 cachedPoolSum(200)", PoolLab.cachedPoolSum(200), 200);
        check("G1-07 cachedPoolSum(0) → 0", PoolLab.cachedPoolSum(0), 0);

        check("G1-08 singlePoolSum(300)", PoolLab.singlePoolSum(300), 300);
        check("G1-09 singlePoolSum(1)", PoolLab.singlePoolSum(1), 1);

        check("G1-10 submitResult(3,4)", PoolLab.submitResult(3, 4), 7);
        check("G1-11 submitResult(0,0) 边界0", PoolLab.submitResult(0, 0), 0);
        check("G1-12 submitResult(-5,5)", PoolLab.submitResult(-5, 5), 0);
    }

    // ==================== 组 2：shutdown 语义（10 条） ====================

    private static void group2() {
        group("组 2 · shutdown / shutdownNow / 终止状态");

        String[] sr = parts(PoolLab.shutdownReject(20), 2);
        check("G2-01 shutdownReject(20) 第一段", sr[0], "done");
        check("G2-02 shutdownReject(20) 异常名", sr[1], "RejectedExecutionException");

        String[] sr2 = parts(PoolLab.shutdownReject(0), 2);
        check("G2-03 shutdownReject(0) 第一段", sr2[0], "done");
        check("G2-04 shutdownReject(0) 异常名", sr2[1], "RejectedExecutionException");

        check("G2-05 isTerminatedAfter(30)", PoolLab.isTerminatedAfter(30), "true");
        check("G2-06 isTerminatedAfter(0)", PoolLab.isTerminatedAfter(0), "true");

        // shutdownNow 返回「尚未开始」的任务列表大小：占住 core 线程，队列塞满，其余被拒但这里只验被丢弃的排队任务
        check("G2-07 shutdownNowPending(0)", PoolLab.shutdownNowPending(0), 0);
        check("G2-08 shutdownNowPending(1)", PoolLab.shutdownNowPending(1), 1);
        check("G2-09 shutdownNowPending(3)", PoolLab.shutdownNowPending(3), 3);
        check("G2-10 shutdownNowPending(5) → IAE(负)", exceptionOf(new Action() {
            public void run() { PoolLab.shutdownNowPending(-1); }
        }), "IllegalArgumentException");
    }

    // ==================== 组 3：拒绝策略（8 条） ====================

    private static void group3() {
        group("组 3 · 四种拒绝策略");

        // AbortPolicy：core=1,max=1,queue=cap，占住 core，超出的抛 RejectedExecutionException
        // 返回被拒绝的任务数 = tasks - (1 + cap)
        check("G3-01 abortPolicy(2,5)", PoolLab.abortPolicy(2, 5), 2);   // 5-1-2=2
        check("G3-02 abortPolicy(1,3)", PoolLab.abortPolicy(1, 3), 1);   // 3-1-1=1
        check("G3-03 abortPolicy(0,3)", PoolLab.abortPolicy(0, 3), 2);   // cap=0: 3-1-0=2
        check("G3-04 abortPolicy(2,2) → 0", PoolLab.abortPolicy(2, 2), 0); // 恰好装满不拒绝

        // CallerRunsPolicy：被拒绝的任务在提交线程（main）执行，总和仍精确
        check("G3-05 callerRunsPolicy(2,6)", PoolLab.callerRunsPolicy(2, 6), 6);
        check("G3-06 callerRunsPolicy(1,4)", PoolLab.callerRunsPolicy(1, 4), 4);
        check("G3-07 callerRunsPolicy(0,3)", PoolLab.callerRunsPolicy(0, 3), 3);
        check("G3-08 callerRunsPolicy(2,2)", PoolLab.callerRunsPolicy(2, 2), 2);
    }

    // ==================== 组 4：原子类与 CAS（14 条） ====================

    private static void group4() {
        group("组 4 · AtomicInteger / LongAdder / CAS");

        check("G4-01 atomicSum(4,5000)", JucLab.atomicSum(4, 5000), 20000);
        check("G4-02 atomicSum(8,1000)", JucLab.atomicSum(8, 1000), 8000);
        check("G4-03 atomicSum(2,0) 边界0", JucLab.atomicSum(2, 0), 0);

        check("G4-04 longAdderSum(4,5000)", JucLab.longAdderSum(4, 5000), 20000);
        check("G4-05 longAdderSum(6,100)", JucLab.longAdderSum(6, 100), 600);
        check("G4-06 longAdderSum(0,100) 边界0", JucLab.longAdderSum(0, 100), 0);

        String[] c1 = parts(JucLab.casAttempt(10, 99), 2);
        check("G4-07 casAttempt(10,99) 成功flag", c1[0], "true");
        check("G4-08 casAttempt(10,99) 新值", c1[1], "99");
        String[] c2 = parts(JucLab.casAttempt(0, 7), 2);
        check("G4-09 casAttempt(0,7) 边界0 flag", c2[0], "true");
        check("G4-10 casAttempt(0,7) 边界0 新值", c2[1], "7");

        String[] g1 = parts(JucLab.atomicGetAndIncrement(5, 3), 2);
        check("G4-11 getAndIncrement 返回旧值", g1[0], "5");
        check("G4-12 getAndIncrement 最终值", g1[1], "8");
        String[] g2 = parts(JucLab.atomicGetAndIncrement(0, 1), 2);
        check("G4-13 getAndIncrement(0,1) 边界 旧值", g2[0], "0");
        check("G4-14 getAndIncrement(0,1) 边界 终值", g2[1], "1");
    }

    // ==================== 组 5：JUC 同步工具（14 条） ====================

    private static void group5() {
        group("组 5 · ReentrantLock / CountDownLatch / CyclicBarrier / Semaphore");

        check("G5-01 reentrantSum(4,5000)", JucLab.reentrantSum(4, 5000), 20000);
        check("G5-02 reentrantSum(8,500)", JucLab.reentrantSum(8, 500), 4000);
        check("G5-03 reentrantSum(2,0) 边界0", JucLab.reentrantSum(2, 0), 0);

        check("G5-04 latchGate(4,1000)", JucLab.latchGate(4, 1000), 4000);
        check("G5-05 latchGate(6,100)", JucLab.latchGate(6, 100), 600);
        check("G5-06 latchGate(0,100) 边界0", JucLab.latchGate(0, 100), 0);

        check("G5-07 cyclicBarrierRounds(4,3)", JucLab.cyclicBarrierRounds(4, 3), 3);
        check("G5-08 cyclicBarrierRounds(3,5)", JucLab.cyclicBarrierRounds(3, 5), 5);
        check("G5-09 cyclicBarrierRounds(2,1)", JucLab.cyclicBarrierRounds(2, 1), 1);
        check("G5-10 cyclicBarrierRounds(0,3) → IAE", exceptionOf(new Action() {
            public void run() { JucLab.cyclicBarrierRounds(0, 3); }
        }), "IllegalArgumentException");

        // semaphore 峰值绝不会超过 permits（确定性上界断言）
        checkLE("G5-11 semaphoreLimit峰值<=2", JucLab.semaphoreLimit(2, 8), 2);
        checkLE("G5-12 semaphoreLimit峰值<=4", JucLab.semaphoreLimit(4, 10), 4);
        check("G5-13 semaphoreLimit(0,8) → IAE", exceptionOf(new Action() {
            public void run() { JucLab.semaphoreLimit(0, 8); }
        }), "IllegalArgumentException");
        check("G5-14 semaphoreLimit(1,0) → 0", JucLab.semaphoreLimit(1, 0), 0);
    }

    // ==================== 组 6：参数与公平性真实采集（8 条） ====================

    private static void group6() {
        group("组 6 · 参数生效 + 真实采集（防硬编码）");

        String[] f1 = parts(JucLab.reentrantLockFair(true), 1);
        check("G6-01 ReentrantLock(true).isFair()", f1[0], "true");
        String[] f2 = parts(JucLab.reentrantLockFair(false), 1);
        check("G6-02 ReentrantLock(false).isFair()", f2[0], "false");

        String[] p1 = parts(PoolLab.poolParams(2, 8), 2);
        check("G6-03 poolParams(2,8) core", p1[0], "2");
        check("G6-04 poolParams(2,8) max", p1[1], "8");
        String[] p2 = parts(PoolLab.poolParams(1, 1), 2);
        check("G6-05 poolParams(1,1) core", p2[0], "1");
        check("G6-06 poolParams(1,1) max", p2[1], "1");

        check("G6-07 atomicInitial(0) 边界0", JucLab.atomicInitial(0), 0);
        check("G6-08 atomicInitial(42)", JucLab.atomicInitial(42), 42);
    }

    public static void main(String[] args) {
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
