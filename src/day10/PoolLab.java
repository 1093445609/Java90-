package src.day10;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 *  PoolLab：Day 10 线程池实现文件（组 1—3 + 组 6 部分，共 8 个方法）
 * ============================================================
 *  骨架由导师预建：方法签名、import、TODO 提示齐全，可编译可运行。
 *  你只填方法体，签名一个字都不能改。
 *
 *  运行：java -Dfile.encoding=UTF-8 -cp out src.day10.ThreadPoolTest
 *
 *  【答题前必读】
 *   1. 凡提交任务到线程池的方法，结束前必须 shutdown() / awaitTermination() 收口，
 *      否则线程池不关、JVM 不退出（这正是线程池考点）。
 *   2. 用 CountDownLatch 等待所有任务跑完再取结果，别「提交了就以为跑完了」。
 *   3. 参数不合法一律抛 IllegalArgumentException（边界值 0 多数是合法的，见各方法规格）。
 */
public class PoolLab {

    // ------------------------------------------------------------
    // 组 1：三种线程池 + submit
    // ------------------------------------------------------------

    /**
     * ① 固定线程池：Executors.newFixedThreadPool(threads)
     * 规格：
     *   - threads <= 0 → 抛 IllegalArgumentException
     *   - taskCount == 0 → 返回 0（合法，别排除 0）
     *   - 提交 taskCount 个任务，每个把 AtomicInteger 加 1
     *   - 用 CountDownLatch 等全部跑完，shutdown() 后返回累加值
     * 正确结果 = taskCount。
     * 提示：CountDownLatch(taskCount)，每个任务末尾 countDown()，主线程 await()。
     *
     * TODO 在这里写方法体（当前是占位 return，跑测试会 ❌）
     */
    public static int fixedPoolSum(int threads, int taskCount) {
        if (threads <= 0) {
            throw new IllegalArgumentException("threads must be > 0");
        }
        if (taskCount == 0) {
            return 0;
        }

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        AtomicInteger sum = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(taskCount);

        for (int i = 0; i < taskCount; i++) {
            pool.execute(() -> {
                try {
                    sum.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdown();
        }

        return sum.get();
    }

    /**
     * ② 可缓存线程池：Executors.newCachedThreadPool()
     * 规格：
     *   - tasks == 0 → 返回 0（边界 0）
     *   - 提交 tasks 个 +1 任务，CountDownLatch 收口，shutdown() 后返回总和
     * 正确结果 = tasks。
     *
     * TODO 在这里写方法体
     */
    public static int cachedPoolSum(int tasks) {
        if (tasks == 0) {
            return 0;
        }

        ExecutorService pool = Executors.newCachedThreadPool();
        AtomicInteger sum = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(tasks);

        for (int i = 0; i < tasks; i++) {
            pool.execute(() -> {
                try {
                    sum.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdown();
        }

        return sum.get();
    }

    /**
     * ③ 单线程线程池：Executors.newSingleThreadExecutor()
     * 规格：
     *   - tasks == 0 → 返回 0
     *   - 提交 tasks 个 +1 任务，CountDownLatch 收口，shutdown() 后返回总和
     * 正确结果 = tasks。它和 fixedPoolSum(1, tasks) 效果一样 —— 这就是本题的意图。
     *
     * TODO 在这里写方法体
     */
    public static int singlePoolSum(int tasks) {
        if (tasks == 0) {
            return 0;
        }

        ExecutorService pool = Executors.newSingleThreadExecutor();
        AtomicInteger sum = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(tasks);

        for (int i = 0; i < tasks; i++) {
            pool.execute(() -> {
                try {
                    sum.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdown();
        }

        return sum.get();
    }

    /**
     * ④ submit + Future：提交 Callable 拿返回值（execute 没有返回值，submit 才有）
     * 规格：返回 a + b。
     *   - 用 newSingleThreadExecutor() 提交 () -> a + b
     *   - Future.get() 拿结果（get 抛受检异常，catch 后包成 RuntimeException 或 Thread.currentThread().interrupt()）
     *   - 结束前 shutdown()
     * 注意：0 + 0 = 0、-5 + 5 = 0 都是合法结果，别把 0 当「没值」排除（边界 0 第 9 次盯防）。
     *
     * TODO 在这里写方法体
     */
    public static int submitResult(int a, int b) {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        Future<Integer> future = pool.submit(() -> a + b);

        int result;
        try {
            result = future.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        } finally {
            pool.shutdown();
        }

        return result;
    }

    // ------------------------------------------------------------
    // 组 2：shutdown 语义
    // ------------------------------------------------------------

    /**
     * ⑤ shutdown 之后再提交任务会抛 RejectedExecutionException。
     * 规格：返回 "done|异常简单类名" 两段
     *   - 用固定线程池提交 tasks 个空任务
     *   - shutdown() + awaitTermination(5, SECONDS) 等它们跑完
     *   - 再 execute 一个任务，捕获异常，取 e.getClass().getSimpleName()
     *     （正确应是 "RejectedExecutionException"，必须真实捕获，别硬编码）
     *   - 返回 "done|" + 那个名字
     * 提示：tasks == 0 也要返回 "done|RejectedExecutionException"（空池 shutdown 后一样拒绝）。
     *
     * TODO 在这里写方法体
     */
    public static String shutdownReject(int tasks) {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        CountDownLatch latch = new CountDownLatch(tasks);

        for (int i = 0; i < tasks; i++) {
            pool.execute(() -> {
                try {
                    // do nothing
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        pool.shutdown();
        try {
            pool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        String exceptionName;
        try {
            pool.execute(() -> {});
            exceptionName = "没抛异常";
        } catch (RejectedExecutionException e) {
            exceptionName = e.getClass().getSimpleName();
        }

        return "done|" + exceptionName;
    }

    /**
     * ⑥ shutdown 平滑关闭：awaitTermination 之后 isTerminated() 应为 true。
     * 规格：提交 tasks 个空任务 → shutdown() → awaitTermination(5, SECONDS)
     *       → 返回 String.valueOf(pool.isTerminated())，正确是 "true"。
     * 提示：tasks == 0 时 shutdown 空池，isTerminated() 也是 true。
     *
     * TODO 在这里写方法体
     */
    public static String isTerminatedAfter(int tasks) {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        CountDownLatch latch = new CountDownLatch(tasks);

        for (int i = 0; i < tasks; i++) {
            pool.execute(() -> {
                try {
                    // do nothing
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        pool.shutdown();
        try {
            pool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return String.valueOf(pool.isTerminated());
    }

    /**
     * ⑦ shutdownNow 返回「尚未开始执行」的任务列表。
     * 规格：
     *   - queueCap < 0 → 抛 IllegalArgumentException
     *   - core=1, max=1, 队列容量 = queueCap
     *     注意：queueCap == 0 时用 SynchronousQueue（ArrayBlockingQueue(0) 是非法的）
     *   - 先提交 1 个「占用任务」把唯一的 core 线程卡住（用 CountDownLatch 让它阻塞，
     *     并用另一个 started latch 确认它确实开始了）
     *   - 再提交 queueCap 个排队任务（它们进队列、还没开始）
     *   - 调 shutdownNow()，返回它返回的 List<Runnable> 的 size()
     *   - 最后放行占用任务（blocker.countDown()）并 awaitTermination 收尾
     * 正确结果 = queueCap（0/1/3/5）。
     * 提示：占用任务里 catch InterruptedException 后 Thread.currentThread().interrupt()。
     *
     * TODO 在这里写方法体
     */
    public static int shutdownNowPending(int queueCap) {
        if (queueCap < 0) {
            throw new IllegalArgumentException("queueCap must be >= 0");
        }

        // Core=1, Max=1.
        // If cap==0, use SynchronousQueue. Else use ArrayBlockingQueue(cap).
        BlockingQueue<Runnable> queue;
        if (queueCap == 0) {
            queue = new SynchronousQueue<>();
        } else {
            queue = new ArrayBlockingQueue<>(queueCap);
        }

        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, queue);

        CountDownLatch blocker = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(1);

        // 1. Submit blocking task to occupy the core thread
        pool.execute(() -> {
            started.countDown(); // Signal that this task has started
            try {
                blocker.await(); // Block here until released
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Wait for the occupying task to actually start
        try {
            started.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 2. Submit queueCap tasks to fill the queue
        for (int i = 0; i < queueCap; i++) {
            pool.execute(() -> {
                // These will sit in the queue
            });
        }

        // 3. shutdownNow returns list of tasks that were waiting in the queue
        List<Runnable> pendingTasks = pool.shutdownNow();

        // 4. Release the blocking task so it can finish/interrupt cleanly
        blocker.countDown();

        try {
            pool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return pendingTasks.size();
    }

    // ------------------------------------------------------------
    // 组 3：拒绝策略
    // ------------------------------------------------------------

    /**
     * ⑧ AbortPolicy（默认）：队列装满且线程用尽，新任务被拒绝并抛异常。
     * 规格：返回「被拒绝的任务数」
     *   - cap < 0 或 tasks < 0 → 抛 IllegalArgumentException
     *   - core=1, max=1, 队列容量 = cap（cap==0 用 SynchronousQueue），
     *     拒绝策略 new ThreadPoolExecutor.AbortPolicy()
     *   - 先提交 1 个占用任务卡住 core（started latch 确认）
     *   - 从第 2 个任务开始，共提交 tasks-1 个，每提交一个用 try-catch 捕获
     *     RejectedExecutionException 并计数
     *   - 放行占用任务，shutdown()
     * 正确结果 = max(0, (tasks - 1) - cap)。
     *   例：abortPolicy(2,5) → 5-1-2=2；abortPolicy(2,2) → 2-1-2<0 → 0。
     *
     * TODO 在这里写方法体
     */
    public static int abortPolicy(int cap, int tasks) {
        if (cap < 0 || tasks < 0) {
            throw new IllegalArgumentException("cap and tasks must be >= 0");
        }

        BlockingQueue<Runnable> queue;
        if (cap == 0) {
            queue = new SynchronousQueue<>();
        } else {
            queue = new ArrayBlockingQueue<>(cap);
        }

        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, queue, new ThreadPoolExecutor.AbortPolicy());

        CountDownLatch blocker = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(1);

        // Occupy the core thread
        pool.execute(() -> {
            started.countDown();
            try {
                blocker.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        try {
            started.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        int rejectedCount = 0;
        // Submit remaining tasks. The first 'cap' tasks will go to queue.
        // The rest will be rejected.
        // Total tasks to submit now: tasks - 1 (since 1 is already running)
        for (int i = 1; i < tasks; i++) {
            try {
                pool.execute(() -> {});
            } catch (RejectedExecutionException e) {
                rejectedCount++;
            }
        }

        blocker.countDown();
        pool.shutdown();
        try {
            pool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return rejectedCount;
    }

    /**
     * ⑨ CallerRunsPolicy：队列满且线程用尽时，由「提交任务的那个线程」自己执行任务。
     * 规格：返回所有任务执行的总次数（正确 = tasks）
     *   - cap < 0 或 tasks < 0 → 抛 IllegalArgumentException
     *   - core=1, max=1, 队列容量 = cap（cap==0 用 SynchronousQueue），
     *     拒绝策略 new ThreadPoolExecutor.CallerRunsPolicy()
     *   - 用 AtomicInteger sum 计数
     *   - 第 1 个占用任务也 sum+1 并卡住 core（started latch 确认）
     *   - 其余 tasks-1 个任务各 sum+1 提交进去 —— 装不下的会被 main 线程直接执行，
     *     所以一个都不会丢
     *   - 放行占用任务，shutdown() + awaitTermination 后返回 sum
     * 正确结果 = tasks。
     * 提示：这正是 CallerRunsPolicy 的「回压」效果 —— 提交方被拖慢，生产不会雪崩。
     *
     * TODO 在这里写方法体
     */
    public static int callerRunsPolicy(int cap, int tasks) {
        if (cap < 0 || tasks < 0) {
            throw new IllegalArgumentException("cap and tasks must be >= 0");
        }
        if (tasks == 0 ){
            return 0;
        }


        BlockingQueue<Runnable> queue;
        if (cap == 0) {
            queue = new SynchronousQueue<>();
        } else {
            queue = new ArrayBlockingQueue<>(cap);
        }

        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, queue, new ThreadPoolExecutor.CallerRunsPolicy());

        AtomicInteger sum = new AtomicInteger(0);
        CountDownLatch blocker = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(1);

        // Occupy the core thread
        pool.execute(() -> {
            sum.incrementAndGet();
            started.countDown();
            try {
                blocker.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        try {
            started.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Submit remaining tasks
        for (int i = 1; i < tasks; i++) {
            pool.execute(() -> {
                sum.incrementAndGet();
            });
        }

        blocker.countDown();
        pool.shutdown();
        try {
            pool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return sum.get();
    }

    // ------------------------------------------------------------
    // 组 6：参数真实采集（防硬编码）
    // ------------------------------------------------------------

    /**
     * ⑩ 线程池参数确实生效：返回 "core|max" 两段（从 getCorePoolSize /
     *    getMaximumPoolSize 真实取，别硬编码）。
     * 规格：ThreadPoolExecutor(core, max, 60, SECONDS, new LinkedBlockingQueue<>())
     *       → 返回 getCorePoolSize() + "|" + getMaximumPoolSize()，最后 shutdown()。
     *
     * TODO 在这里写方法体
     */
    public static String poolParams(int core, int max) {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(core, max, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
        String res = pool.getCorePoolSize() + "|" + pool.getMaximumPoolSize();
        pool.shutdown();
        return res;
    }
}
