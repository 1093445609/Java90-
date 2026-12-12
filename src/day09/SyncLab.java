package src.day09;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 *  SyncLab：Day 9 组 4—6 的实现文件（6 个方法）
 * ============================================================
 *  骨架由导师预建，你只填方法体，签名一个字都不能改。
 *
 *  【本文件第一原则】每个起了线程的方法，结束前必须把线程全部收口
 *  （join() 或 latch.await()），否则主线程读到的是半成品。
 *  【本文件第二原则】threads == 0 / loops == 0 / n == 0 / depth == 0 都是合法输入，
 *  一律返回 0，不许当成「没数据」抛异常（边界值 0 第 8 次盯防）。
 */
public class SyncLab {

    private int count = 0;                 // 实例字段，配合 synchronized 实例方法
    private static int staticCount = 0;   // 静态字段，配合静态 synchronized 方法
    private int reentrantCounter = 0;
    // ------------------------------------------------------------
    // 组 4：synchronized 三种写法 / 可重入
    // ------------------------------------------------------------

    /**
     * ① synchronized 实例方法（锁 = this）。
     * 规格：
     *   - threads < 0 或 loops < 0 → 抛 IllegalArgumentException
     *   - threads == 0 或 loops == 0 → 返回 0（边界 0 合法）
     *   - 把 count 清零，起 threads 个线程，每个线程对「同一个 SyncLab 实例」调 loops 次
     *     synchronized 的 increment()；全部 join() 后返回 count
     *   - 正确结果必须精确等于 threads * loops（一次都不能丢）
     * 提示：increment() 必须自己加 synchronized；光把循环包起来没用，锁要护住 count++。
     *
     * TODO 在这里写方法体（含必要的辅助方法/字段）
     */
    public static int safeCount(int threads, int loops) {
        if (threads < 0 || loops < 0) {
            throw new IllegalArgumentException();
        }
        if (threads == 0 || loops == 0) {
            return 0;
        }
        SyncLab lab = new SyncLab();
        Thread[] threadArr = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            threadArr[i] = new Thread(() -> lab.safeIncrement(loops));
            threadArr[i].start();
        }
        for (Thread t : threadArr) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return lab.count;
    }

    /**
     * ② synchronized(lock) 代码块（锁 = 传进来的对象）。
     * 规格：
     *   - lock == null / threads < 0 / loops < 0 → 抛 IllegalArgumentException
     *   - threads == 0 或 loops == 0 → 返回 0
     *   - 起 threads 个线程，每个对 synchronized(lock) 块内的局部共享计数器加 loops 次
     *   - 全部 join() 后返回精确值 threads * loops
     *   - 同一个 lock 连调两次不能串账（每次调用用自己的计数器）
     * 提示：锁对象必须是参数 lock 本身，不要换成 this 或新建对象。
     *
     * TODO 在这里写方法体
     */
    public static int syncBlockCount(Object lock, int threads, int loops) {
        if (lock == null || threads < 0 || loops < 0) {
            throw new IllegalArgumentException();
        }
        if (threads == 0 || loops == 0) {
            return 0;
        }
        final int[] localCounter = new int[1];
        Thread[] threadArr = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            threadArr[i] = new Thread(() -> {
                // 严格使用传入的lock作为锁对象，不替换成其他对象
                for (int j = 0; j < loops; j++) {
                    synchronized (lock) {
                        localCounter[0]++;
                    }
                }
            });
            threadArr[i].start();
        }
        for (Thread t : threadArr) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return localCounter[0];
    }

    /**
     * ③ 静态 synchronized 方法（锁 = SyncLab.class）。
     * 规格：
     *   - threads < 0 或 loops < 0 → 抛 IllegalArgumentException
     *   - threads == 0 或 loops == 0 → 返回 0
     *   - **每次调用开头必须把 staticCount 清零**，否则连调会累加（测试会连调两次验这一点）
     *   - 起 threads 个线程，每个调 loops 次静态同步方法，全部 join() 后返回 staticCount
     *
     * TODO 在这里写方法体
     */
    public static int staticSyncCount(int threads, int loops) {
        if (threads < 0 || loops < 0) {
            throw new IllegalArgumentException();
        }
        if (threads == 0 || loops == 0) {
            return 0;
        }
        // 每次调用前强制清零，保证跨调用结果独立不串账
        staticCount = 0;
        Thread[] threadArr = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            threadArr[i] = new Thread(() -> SyncLab.staticSafeIncrement(loops));
            threadArr[i].start();
        }
        for (Thread t : threadArr) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return staticCount;
    }
    /**
     * ④ synchronized 可重入：同一线程能重复进自己持有的锁。
     * 规格：返回实际进入的递归层数
     *   - depth < 0 → 抛 IllegalArgumentException
     *   - depth == 0 → 返回 0（边界 0 合法）
     *   - depth = 3 → 递归进入 synchronized 方法 3 层，返回 3
     * 若 synchronized 不可重入，这里会自己把自己锁死（死锁）—— 它可重入，所以不会。
     * 提示：写一个 synchronized 的递归方法，每进一层把层数 +1 带出来。
     *
     * TODO 在这里写方法体
     */
    public static int reentrantDepth(int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException();
        }
        if (depth == 0) {
            return 0;
        }
        SyncLab lab = new SyncLab();
        lab.reentrantRecursive(depth);
        return lab.reentrantCounter;
    }
    // ------------------------------------------------------------
    // 组 5：CountDownLatch
    // ------------------------------------------------------------

    /**
     * ⑤ 用 CountDownLatch 等 n 个线程各自完成一次自增。
     * 规格：
     *   - n < 0 → 抛 IllegalArgumentException
     *   - n == 0 → 直接返回 0（new CountDownLatch(0).await() 会立刻返回，边界 0 合法）
     *   - n > 0：起 n 个线程，每个把计数器 +1 并 countDown()；主线程 await() 后返回计数
     *   - 全部线程必须 join() 收口（await 只保证 countDown 完成，不保证线程已结束）
     * 提示：计数器用 AtomicInteger 或 synchronized 保护，别用裸 int（这正是考点）。
     *
     * TODO 在这里写方法体
     */
    public static int latchCount(int n) {
        if (n < 0) {
            throw new IllegalArgumentException();
        }
        if (n == 0) {
            return 0;
        }
        CountDownLatch latch = new CountDownLatch(n);
        AtomicInteger counter = new AtomicInteger(0);
        Thread[] threadArr = new Thread[n];
        for (int i = 0; i < n; i++) {
            threadArr[i] = new Thread(() -> {
                counter.incrementAndGet();
                latch.countDown();
            });
            threadArr[i].start();
        }
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // 严格执行全部线程join收口，保证所有线程完全执行完毕
        for (Thread t : threadArr) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return counter.get();
    }
    // ------------------------------------------------------------
    // 组 6：锁对象术语精度
    // ------------------------------------------------------------

    /**
     * ⑥ 术语精度：同步实例方法和静态同步方法分别锁谁？
     * 规格：返回 "this|SyncLab.class" 两段（用 | 拼接，不要有空格）
     *   - 第一段：普通 synchronized 实例方法锁的是当前实例 → 写 "this"
     *   - 第二段：static synchronized 方法锁的是类对象 → 写 "SyncLab.class"
     * 这是纯概念题，考的是「别把锁对象说串」（周考术语精度必修）。
     *
     * TODO 在这里写方法体
     */
    public static String lockTargets() {
        return "this|SyncLab.class";
    }

    // 私有同步递归方法，验证synchronized可重入性
    private synchronized void reentrantRecursive(int currentDepth) {
        if (currentDepth <= 0) {
            return;
        }
        reentrantCounter++;
        reentrantRecursive(currentDepth - 1);
    }
    // 私有静态同步方法，锁SyncLab.class类对象，保证静态字段自增原子性
    private static synchronized void staticSafeIncrement(int times) {
        for (int i = 0; i < times; i++) {
            staticCount++;
        }
    }
    // 私有同步实例方法，锁当前实例this，保证count++原子性
    private synchronized void safeIncrement(int times) {
        for (int i = 0; i < times; i++) {
            count++;
        }
    }
}
