package src.day10;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 *  Demo10：Day 10 业务用例（2 条，共 4 条断言）+ 业务 3 问
 * ============================================================
 *  骨架由导师预建（check / 汇总行已写好），你只做两件事：
 *    1. 在 main 里按 TODO 注释补 2 条用例的代码，每条用例写 2 条 check，共 4 条
 *    2. 在下面头部注释的【答】后面填业务 3 问（直接填，不要另起注释块复述题目）
 *  运行 Demo10，交卷标准：===== 通过 4 / 失败 0 =====
 *
 * ------------------------------------------------------------
 * 业务 3 问（直接填在下面【答】后面，各 2—4 行）
 * ------------------------------------------------------------
 *
 * ① 线上一个批量接口：1 万条数据，每条要做一次远程调用（IO 密集，每次约 10ms）。
 *    用 ThreadPoolExecutor 而不是 newCachedThreadPool，核心线程数你会设多少？
 *    说出依据（CPU 密集 vs IO 密集的公式差异），以及为什么不用Executors 工厂。
 *
 * 【答】IO密集型任务线程数通常设为 CPU核数 * (1 + W/C)，其中W/C为等待时间与计算时间之比。
 *   由于远程调用耗时远大于CPU计算，W/C很大，因此线程数应显著大于CPU核数（如2*CPU或更多）。
 *  不用Executors工厂是因为newCachedThreadPool线程数无上限易导致OOM，newFixedThreadPool队列无界也易OOM，
 *  手动创建ThreadPoolExecutor可精确控制核心/最大线程数、队列容量及拒绝策略，保障系统稳定性。
 *
 *
 *
 * ② 按「谁 / 什么时候 / 会怎样 / 怎么修」四格说清这个坑：
 *    「我用 Executors.newFixedThreadPool 跑批量任务，结果把服务跑 OOM 了。」
 *    【怎么修】要给具体的构造方式或参数选择。
 *
 * 【答】
 *  谁：开发者；什么时候：提交任务速度 > 处理速度时；
 *  会怎样：无界队列无限堆积对象导致堆内存溢出(OOM)。
 *  怎么修：改用 ThreadPoolExecutor 构造函数，指定有界队列（如 ArrayBlockingQueue(1000)）和合理的最大线程数，
 *  并设置明确的拒绝策略（如 CallerRunsPolicy 或 AbortPolicy），防止资源无限膨胀。
 *
 *
 * ③ AtomicInteger 的底层靠什么保证原子？说出 CAS 的三个操作数和一个经典缺陷（ABA）。
 *    再说说 LongAdder 为什么在高并发下比 AtomicInteger 快，什么场景该选谁。
 *
 * 【答】
 *AtomicInteger 底层依靠 CAS (Compare-And-Swap) 指令保证原子性，操作数为：内存值V、旧预期值A、新值B。
 *  经典缺陷是 ABA 问题（值变回原值但中间发生过变化）。LongAdder 通过分段累加（Cell数组）分散热点，
 *  减少CAS冲突自旋，在高并发写多读少场景性能更优；低并发或需强一致实时值时选 AtomicInteger。
 *
 * ------------------------------------------------------------
 */
public class Demo10 {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    public static void main(String[] args) throws Exception {

        // ========== 用例 ①：线程池批量处理，1 万条一个不能少（2 条 check） ==========
        // 背景：1 万条数据交给固定线程池处理，业务要求「处理结果精确 10000，一条不能丢」。
        // 提示：调 PoolLab.fixedPoolSum(4, 10000) 断言 == 10000（验不丢任务）；
        //       再调 JucLab.atomicSum(4, 10000) 断言 == 40000（验原子累加精确）。
        //
        // TODO 在这里写用例 ① 的两条 check
        check("Demo-01 fixedPoolSum(4, 10000)", PoolLab.fixedPoolSum(4, 10000), 10000);
        check("Demo-02 atomicSum(4, 10000)", JucLab.atomicSum(4, 10000), 40000);
        // ========== 用例 ②：限流 + 拒绝策略，保护下游不被打爆（2 条 check） ==========
        // 背景：下游最多同时扛 2 个请求，用信号量限流；同时用 AbortPolicy 防止队列无限堆积。
        // 提示：调 JucLab.semaphoreLimit(2, 8) 断言峰值 <= 2（用 boolean check：实际值 <= 2）；
        //       再调 PoolLab.abortPolicy(2, 5) 断言 == 2（超出 core+队列的被拒绝，保护系统）。
        //       把 semaphoreLimit 的实际峰值 System.out.println 出来观察。
        //
        // TODO 在这里写用例 ② 的两条 check
        int peak = JucLab.semaphoreLimit(2, 8);
        System.out.println("Observed Semaphore Peak: " + peak);
        check("Demo-03 semaphoreLimit peak <= 2", peak <= 2, true);
        check("Demo-04 abortPolicy(2, 5)", PoolLab.abortPolicy(2, 5), 2);
        System.out.println();
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }
}
