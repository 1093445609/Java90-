package src.day09;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/**
 * ============================================================
 *  ThreadBasics：Day 9 组 1—3 的实现文件（8 个方法）
 * ============================================================
 *  骨架由导师预建：方法签名、import、TODO 提示齐全，可编译可运行。
 *  你只填方法体，签名一个字都不能改。
 *
 *  运行：java -Dfile.encoding=UTF-8 -cp out src.day09.ThreadTest
 *
 *  【答题前必读】所有需要「起线程」的方法，最后都要 join() 等它跑完再取结果，
 *  否则读到的是没写完的数据 —— 这正是本天的考点之一。
 */
public class ThreadBasics {

    // ------------------------------------------------------------
    // 组 1：三种创建线程的方式
    // ------------------------------------------------------------

    /**
     * ① 继承 Thread 类的方式创建线程。
     * 规格：
     *   - tag 为 null 时抛 IllegalArgumentException（参数不合法，Day 6/Day 8 已练过）
     *   - 新建一个 Thread 子类对象，把线程名设成 tag，start() 启动
     *   - run() 里把 Thread.currentThread().getName() 记下来
     *   - join() 等它结束后，返回记下来的那个名字
     * 提示：结果必须是「新线程自己的名字」，不是主线程名 —— 用局部 final 数组或 AtomicReference 带出来。
     *
     * TODO 在这里写方法体（当前是占位 return，跑测试会 ❌）
     */
    public static String byExtends(String tag) {
        if (tag == null) {
            throw new IllegalArgumentException();
        }
        // 局部内部类继承Thread，完全符合「继承方式创建线程」的要求
        class InnerExtendThread extends Thread {
            private String threadNameCapture;

            @Override
            public void run() {
                threadNameCapture = Thread.currentThread().getName();
            }
        }
        InnerExtendThread t = new InnerExtendThread();
        t.setName(tag);
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return t.threadNameCapture;
    }

    /**
     * ② 实现 Runnable 接口的方式创建线程。
     * 规格：
     *   - tag 为 null 或空串 "" 时抛 IllegalArgumentException
     *   - Runnable r = ...（在 run() 里记录当前线程名）
     *   - new Thread(r, tag).start()，join() 后返回记录的名字
     * 提示：Runnable 是函数式接口（Day 8），可以写 lambda，也可以写匿名内部类。
     *
     * TODO 在这里写方法体
     */
    public static String byRunnable(String tag) {
        if (tag == null || "".equals(tag)) {
            throw new IllegalArgumentException();
        }
        final String[] nameHolder = new String[1];
        // Lambda实现Runnable，符合函数式接口写法
        Runnable task = () -> nameHolder[0] = Thread.currentThread().getName();
        Thread t = new Thread(task, tag);
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return nameHolder[0];
    }

    /**
     * ③ Callable + FutureTask 的方式（能拿到返回值，前两种不能）。
     * 规格：返回 a + b；Callable<Integer> → FutureTask<Integer> → new Thread(task).start()
     *       → task.get() 拿结果后返回。get() 会抛受检异常，方法内 catch 后包成 RuntimeException。
     * 注意：0 + 0 = 0 是合法结果，别把 0 当「没值」排除掉（边界值 0 第 8 次盯防）。
     *
     * TODO 在这里写方法体
     */
    public static int byCallable(int a, int b) {
        Callable<Integer> sumTask = () -> a + b;
        FutureTask<Integer> future = new FutureTask<>(sumTask);
        Thread t = new Thread(future);
        t.start();
        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    // ------------------------------------------------------------
    // 组 2：start() vs run() / 线程状态 / 中断标志
    // ------------------------------------------------------------

    /**
     * ④ 本天最经典的坑：start() 和 run() 的区别。
     * 规格：返回 "X|Y" 两段，用 | 拼接（不要有空格）
     *   - X = 直接调用 run() 时，执行那段代码的线程名
     *   - Y = 用 start() 启动、join() 等结束后，执行那段代码的线程名
     *   - 新线程要起名为 tag
     * 正确结果应为 "main|<tag>"：直接 run() 只是普通方法调用，根本没开新线程。
     * 提示：两段都要采集 Thread.currentThread().getName()，别硬编码字符串。
     *
     * TODO 在这里写方法体
     */
    public static String startVsRun(String tag) {
        final String[] directRunResult = new String[1];
        final String[] startRunResult = new String[1];
        Thread t = new Thread(tag) {
            @Override
            public void run() {
                if (directRunResult[0] == null) {
                    // 第一次执行：主线程直接调用run()，捕获主线程名
                    directRunResult[0] = Thread.currentThread().getName();
                } else {
                    // 第二次执行：start()触发的异步执行，捕获新线程名
                    startRunResult[0] = Thread.currentThread().getName();
                }
            }
        };
        // 先直接调用run()，完全在主线程执行
        t.run();
        // 再启动新线程执行
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return directRunResult[0] + "|" + startRunResult[0];
    }

    /**
     * ⑤ 线程生命周期：NEW → RUNNABLE → TERMINATED。
     * 规格：返回 "tag|NEW|TERMINATED" 三段
     *   - new Thread(r, tag) 之后、start() 之前，取 getState().name() → 应为 NEW
     *   - start() + join() 之后，再取一次 getState().name() → 应为 TERMINATED
     *   - 第一段原样返回 tag
     * 提示：三段用 | 拼接，状态名从 getState() 真实取，不要硬编码。
     *
     * TODO 在这里写方法体
     */
    public static String stateBeforeAndAfter(String tag) {
        Runnable emptyTask = () -> {};
        Thread t = new Thread(emptyTask, tag);
        // start()之前获取状态，必然是NEW
        String stateBefore = t.getState().name();
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // join()之后线程执行完毕，状态必然是TERMINATED
        String stateAfter = t.getState().name();
        return tag + "|" + stateBefore + "|" + stateAfter;
    }

    /**
     * ⑥ 中断标志：isInterrupted() 与 Thread.interrupted() 的区别。
     * 规格：在一个名为 tag 的新线程内部，依次做四件事并返回 "tag|A|B|C"：
     *   A = Thread.currentThread().isInterrupted() 的结果（应为 false？注意先看提示）
     *   —— 顺序要求：先 Thread.currentThread().interrupt();
     *      然后 A = isInterrupted()                          → "true"
     *      然后 B = Thread.interrupted()                     → "true"（静态方法，会清标志）
     *      然后 C = isInterrupted()                          → "false"
     *   返回 tag + "|" + A + "|" + B + "|" + C
     * 提示：主线程 join() 等它跑完再取结果；interrupt() 只是置标志，不会终止线程。
     *
     * TODO 在这里写方法体
     */
    public static String interruptFlags(String tag) {
        final String[] result = new String[4];
        Thread t = new Thread(() -> {
            // 严格按题目指定的顺序执行操作
            Thread.currentThread().interrupt();
            result[1] = String.valueOf(Thread.currentThread().isInterrupted());
            result[2] = String.valueOf(Thread.interrupted());
            result[3] = String.valueOf(Thread.currentThread().isInterrupted());
        }, tag);
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        result[0] = tag;
        return String.join("|", result);
    }

    // ------------------------------------------------------------
    // 组 3：join 的 happens-before / 守护线程
    // ------------------------------------------------------------

    /** ⑦ join 之前子线程写的普通字段（没 volatile），join 之后主线程能看见吗？ */
    private static int sharedValue = 0;

    /**
     * 规格：返回 "tag|V" 两段
     *   - 把 sharedValue 先清零
     *   - 起一个名为 tag 的新线程，在 run() 里写 sharedValue = 42
     *   - 主线程 join() 等它结束，然后读 sharedValue，作为 V 返回
     * 正确结果是 "tag|42"：join() 有 happens-before 保证，普通字段也一定可见。
     * 提示：不要在这里加 volatile（本类字段故意是普通字段），考的就是 join 的语义。
     *
     * TODO 在这里写方法体
     */
    public static String joinMakesVisible(String tag) {
        // 每次调用前清零，避免跨调用串账
        sharedValue = 0;
        Thread t = new Thread(() -> sharedValue = 42, tag);
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return tag + "|" + sharedValue;
    }

    /**
     * ⑧ 守护线程：setDaemon 必须在 start() 之前。
     * 规格：返回 "tag|before|after|exception" 四段
     *   - new Thread(r, tag) 之后，先记 t.isDaemon()        → before（应为 "false"）
     *   - start() 之前调 t.setDaemon(true)，再记 isDaemon() → after（应为 "true"）
     *   - t.start() 之后，再调一次 t.setDaemon(false)，捕获异常的
     *     getClass().getSimpleName()                        → exception
     *     正确应是 "IllegalThreadStateException"
     *   - 最后 t.join() 收尾
     * 提示：异常名要真实捕获，别硬编码字符串。
     *
     * TODO 在这里写方法体
     */
    public static String daemonFlag(String tag) {
        Runnable emptyTask = () -> {};
        Thread t = new Thread(emptyTask, tag);
        String beforeSetDaemon = String.valueOf(t.isDaemon());
        // start()之前设置守护状态，合法操作
        t.setDaemon(true);
        String afterSetDaemon = String.valueOf(t.isDaemon());
        String exceptionName;
        try {
            t.start();
            // start()之后再修改守护状态，必然抛IllegalThreadStateException
            t.setDaemon(false);
            exceptionName = "没抛异常";
        } catch (IllegalThreadStateException e) {
            exceptionName = e.getClass().getSimpleName();
        }
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return tag + "|" + beforeSetDaemon + "|" + afterSetDaemon + "|" + exceptionName;
    }
}
