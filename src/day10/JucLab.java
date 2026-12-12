package src.day10;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ============================================================
 *  JucLab：Day 10 原子类 + JUC 同步工具实现文件（组 4—6，共 10 个方法）
 * ============================================================
 *  骨架由导师预建：方法签名、import、TODO 提示齐全，可编译可运行。
 *  你只填方法体，签名一个字都不能改。
 *
 *  运行：java -Dfile.encoding=UTF-8 -cp out src.day10.ThreadPoolTest
 *
 *  【答题前必读】
 *   1. 凡起线程的方法，结束前必须 join() 收口（和 Day 9 一样）。
 *   2. 参数不合法一律抛 IllegalArgumentException；边界 0 多数合法，见各方法规格。
 */
public class JucLab {

    // ------------------------------------------------------------
    // 组 4：原子类与 CAS
    // ------------------------------------------------------------

    /**
     * ① AtomicInteger 精确累加（替代 synchronized 的 count++）。
     * 规格：
     *   - threads < 0 或 loops < 0 → 抛 IllegalArgumentException
     *   - threads == 0 或 loops == 0 → 返回 0（边界 0 合法）
     *   - threads 个线程各 loops 次 incrementAndGet()，join 收口，返回最终值
     * 正确结果 = threads * loops。
     *
     * TODO 在这里写方法体（当前是占位 return，跑测试会 ❌）
     */
    public static int atomicSum(int threads, int loops) {
        if (threads < 0 || loops < 0) {
            throw new IllegalArgumentException("threads and loops must be >= 0");
        }
        if (threads == 0 || loops == 0) {
            return 0;
        }

        AtomicInteger sum = new AtomicInteger(0);
        Thread[] ts = new Thread[threads];

        for (int i = 0; i < threads; i++) {
            ts[i] = new Thread(() -> {
                for (int j = 0; j < loops; j++) {
                    sum.incrementAndGet();
                }
            });
            ts[i].start();
        }

        for (Thread t : ts) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return sum.get();
    }

    /**
     * ② LongAdder 精确累加（高并发下比 AtomicInteger 快：分段 Cell 分散竞争）。
     * 规格：同 atomicSum，但用 LongAdder：每个线程 loops 次 increment()，
     *       join 收口后返回 intValue()。
     *   - 负数参数 → 抛 IAE；任一为 0 → 返回 0
     * 正确结果 = threads * loops。
     *
     * TODO 在这里写方法体
     */
    public static int longAdderSum(int threads, int loops) {
        if (threads < 0 || loops < 0) {
            throw new IllegalArgumentException("threads and loops must be >= 0");
        }
        if (threads == 0 || loops == 0) {
            return 0;
        }

        LongAdder adder = new LongAdder();
        Thread[] ts = new Thread[threads];

        for (int i = 0; i < threads; i++) {
            ts[i] = new Thread(() -> {
                for (int j = 0; j < loops; j++) {
                    adder.increment();
                }
            });
            ts[i].start();
        }

        for (Thread t : ts) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return adder.intValue();
    }

    /**
     * ③ CAS：compareAndSet 成功改值。返回 "flag|值" 两段
     * 规格：new AtomicInteger(expect)，调 compareAndSet(expect, update)，
     *       返回 布尔结果 + "|" + 当前值（都从对象真实取）。
     * 例：casAttempt(10, 99) → "true|99"；casAttempt(0, 7) → "true|7"（边界 0）。
     *
     * TODO 在这里写方法体
     */
    public static String casAttempt(int expect, int update) {
        AtomicInteger ai = new AtomicInteger(expect);
        boolean success = ai.compareAndSet(expect, update);
        return success + "|" + ai.get();
    }

    /**
     * ④ getAndIncrement 的「返回旧值」语义。返回 "首次旧值|最终值" 两段
     * 规格：new AtomicInteger(start)，第一次 getAndIncrement 记下返回的旧值，
     *       再调用到累计 times 次，返回 "首次旧值|最终值"。
     * 例：atomicGetAndIncrement(5, 3) → "5|8"（首次旧值 5，加 3 次后最终 8）；
     *     atomicGetAndIncrement(0, 1) → "0|1"（边界 0）。
     * 提示：循环第 1 次就记旧值，第 2..times 次只调用不记。
     *
     * TODO 在这里写方法体
     */
    public static String atomicGetAndIncrement(int start, int times) {
        if (times <= 0) {
            // Although spec says times is likely >0 for meaningful test, handle edge
            // If times is 0, no increment happens. Old value is start, final is start.
            // But spec implies loop. Let's assume times >= 1 for standard case, but handle 0 safely.
            if (times == 0) return start + "|" + start;
            throw new IllegalArgumentException("times must be positive");
        }

        AtomicInteger ai = new AtomicInteger(start);
        int firstOldValue = ai.getAndIncrement(); // 1st call

        for (int i = 1; i < times; i++) {
            ai.getAndIncrement();
        }

        return firstOldValue + "|" + ai.get();
    }

    // ------------------------------------------------------------
    // 组 5：JUC 同步工具
    // ------------------------------------------------------------

    /**
     * ⑤ ReentrantLock 护住 count++。
     * 规格：
     *   - threads < 0 或 loops < 0 → 抛 IAE；任一为 0 → 返回 0
     *   - threads 个线程各 loops 次：lock.lock() → 共享计数 +1 → lock.unlock()
     *   - 【红线】unlock 必须放在 finally 里，否则异常时锁永远不释放（死锁）
     *   - join 收口，返回最终计数
     * 正确结果 = threads * loops。
     *
     * TODO 在这里写方法体
     */
    public static int reentrantSum(int threads, int loops) {
        if (threads < 0 || loops < 0) {
            throw new IllegalArgumentException("threads and loops must be >= 0");
        }
        if (threads == 0 || loops == 0) {
            return 0;
        }

        ReentrantLock lock = new ReentrantLock();
        int[] count = {0}; // Using array to allow modification in lambda if needed, but AtomicInteger is safer/easier.
        // Spec says "shared count +1". Let's use AtomicInteger for the counter itself to be safe,
        // but the LOCK protects the operation. Actually, if we use lock, we can use a plain int if it was a field,
        // but in local method, we need a mutable container. AtomicInteger is fine inside lock too.
        // Or just use an int[] wrapper.


        Thread[] ts = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            ts[i] = new Thread(() -> {
                for (int j = 0; j < loops; j++) {
                    lock.lock();
                    try {
                        count[0]++;
                    } finally {
                        lock.unlock();
                    }
                }
            });
            ts[i].start();
        }

        for (Thread t : ts) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return count[0];
    }

    /**
     * ⑥ CountDownLatch 当「发令枪」：n 个线程先 gate.await() 堵住，
     *    主线程 gate.countDown() 后一起起跑，各自 loops 次 +1。
     * 规格：
     *   - n < 0 或 loops < 0 → 抛 IAE；n == 0 或 loops == 0 → 返回 0
     *   - 每个线程末尾 done.countDown()，主线程 done.await() 收口后再 join
     * 正确结果 = n * loops。
     * 提示：这和 Day 9 的 latchCount 不同——那是「等 n 个完成」，这是「发令后一起跑」。
     *
     * TODO 在这里写方法体
     */
    public static int latchGate(int n, int loops) {
        if (n < 0 || loops < 0) {
            throw new IllegalArgumentException("n and loops must be >= 0");
        }
        if (n == 0 || loops == 0) {
            return 0;
        }

        CountDownLatch gate = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(n);
        AtomicInteger sum = new AtomicInteger(0);

        Thread[] ts = new Thread[n];
        for (int i = 0; i < n; i++) {
            ts[i] = new Thread(() -> {
                try {
                    gate.await(); // Wait for signal
                    for (int j = 0; j < loops; j++) {
                        sum.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
            ts[i].start();
        }

        // Fire the gate
        gate.countDown();

        try {
            done.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Join to ensure all threads are fully finished before returning
        for (Thread t : ts) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return sum.get();
    }

    /**
     * ⑦ CyclicBarrier 可复用屏障：parties 个线程，每轮都在 barrier 汇合，
     *    汇合时屏障动作把 roundsDone +1，共跑 rounds 轮。
     * 规格：
     *   - parties <= 0 或 rounds <= 0 → 抛 IAE
     *   - new CyclicBarrier(parties, () -> roundsDone.incrementAndGet())
     *   - 每个线程循环 rounds 轮，每轮 barrier.await(5, SECONDS)
     *   - join 收口，返回屏障动作执行次数（= 完成的轮数）
     * 正确结果 = rounds。
     * 提示：CyclicBarrier 能复用（跑完一轮自动重置），这正是它和 CountDownLatch 的区别。
     *       await 抛 InterruptedException / BrokenBarrierException / TimeoutException，catch 后中断退出。
     *
     * TODO 在这里写方法体
     */
    public static int cyclicBarrierRounds(int parties, int rounds) {
        if (parties <= 0 || rounds <= 0) {
            throw new IllegalArgumentException("parties and rounds must be > 0");
        }

        AtomicInteger roundsDone = new AtomicInteger(0);
        CyclicBarrier barrier = new CyclicBarrier(parties, () -> {
            roundsDone.incrementAndGet();
        });

        Thread[] ts = new Thread[parties];
        for (int i = 0; i < parties; i++) {
            ts[i] = new Thread(() -> {
                for (int r = 0; r < rounds; r++) {
                    try {
                        barrier.await(5, TimeUnit.SECONDS);
                    } catch (InterruptedException | BrokenBarrierException | TimeoutException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
            ts[i].start();
        }

        for (Thread t : ts) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return roundsDone.get();
    }

    /**
     * ⑧ Semaphore 限流：permits 个许可，threads 个线程竞争进入临界区。
     * 规格：返回「同时在临界区内的最大线程数」（峰值），它必须 <= permits。
     *   - permits <= 0 → 抛 IAE；threads == 0 → 返回 0
     *   - 每个线程 sem.acquire() → inside+1 → 记录峰值 → sleep(5ms) → inside-1 → sem.release()
     *   - 峰值用 AtomicInteger + accumulateAndGet(cur, Math::max) 记录
     *   - join 收口，返回峰值
     * 提示：测试只断言「峰值 <= permits」（确定性），不会要求它恰好等于 permits ——
     *       具体峰值取决于调度，但你写对了绝不会超过 permits。
     *
     * TODO 在这里写方法体
     */
    public static int semaphoreLimit(int permits, int threads) {
        if (permits <= 0) {
            throw new IllegalArgumentException("permits must be > 0");
        }
        if (threads == 0) {
            return 0;
        }

        Semaphore sem = new Semaphore(permits);
        AtomicInteger inside = new AtomicInteger(0);
        AtomicInteger peak = new AtomicInteger(0);

        Thread[] ts = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            ts[i] = new Thread(() -> {
                try {
                    sem.acquire();
                    int cur = inside.incrementAndGet();
                    // Update peak atomically
                    peak.accumulateAndGet(cur, Math::max);

                    // Simulate work to ensure overlap
                    Thread.sleep(5);

                    inside.decrementAndGet();

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }finally {
                    sem.release();
                }
            });
            ts[i].start();
        }

        for (Thread t : ts) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return peak.get();
    }

    // ------------------------------------------------------------
    // 组 6：真实采集（防硬编码）
    // ------------------------------------------------------------

    /**
     * ⑨ ReentrantLock 公平性：new ReentrantLock(fair).isFair()，返回字符串。
     * 提示：true → "true"，false → "false"，从对象真实取，别硬编码。
     *
     * TODO 在这里写方法体
     */
    public static String reentrantLockFair(boolean fair) {
        ReentrantLock lock = new ReentrantLock(fair);
        return String.valueOf(lock.isFair());
    }

    /**
     * ⑩ AtomicInteger 初始值：new AtomicInteger(v).get()。
     * 提示：v == 0 是合法的（边界 0），原样返回即可。
     *
     * TODO 在这里写方法体
     */
    public static int atomicInitial(int v) {
        return new AtomicInteger(v).get();
    }
}
