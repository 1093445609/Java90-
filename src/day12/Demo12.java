package src.day12;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Demo12：两个业务场景 + 4 条自己写的 check。
 *
 * 业务 3 问（直接在【答】后写，不要复述题目）：
 * ① 为什么通常让日志拦截器放在计时拦截器外层？
 *    【答】
 * ② 代理对象是否自动线程安全？单例 Service 通过 AOP 加日志后呢？
 *    【答】
 * ③ Spring 中注入接口为什么可能拿到 JDK 代理？目标没有接口时通常怎么办？
 *    【答】
 *
 * 交卷标准：===== 通过 4 / 失败 0 =====
 */
public class Demo12 {

    private static int pass;
    private static int fail;

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = expect == null ? actual == null : expect.equals(actual);
        if (ok) {
            pass++;
        } else {
            fail++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    public static void main(String[] args) {
        // ========== 场景 ①：日志 + 计时两个拦截器（2 条 check） ==========
        AopApi.GreetingTarget target = new AopApi.GreetingTarget();
        List<String> trace = new ArrayList<>();
        MiniAop.MethodInterceptor log = inv -> {
            trace.add("log-before");
            Object value = inv.proceed();
            trace.add("log-after");
            return value;
        };
        MiniAop.MethodInterceptor timing = inv -> {
            trace.add("timing-before");
            Object value = inv.proceed();
            trace.add("timing-after");
            return value;
        };
        AopApi.Greeting proxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Arrays.asList(log, timing));
        String result = proxy.greet("D12");

        // TODO check 1：把下面两个占位参数替换为实际值和期望值
        // 验证 log-before → timing-before → timing-after → log-after
        check("Demo1-01 interceptor order", null, "TODO");

        // TODO check 2：把下面两个占位参数替换为实际值和期望值
        // 验证代理返回目标方法结果
        check("Demo1-02 result", null, "TODO");

        // ========== 场景 ②：权限短路 + 目标异常解包（2 条 check） ==========
        AopApi.GreetingTarget deniedTarget = new AopApi.GreetingTarget();
        MiniAop.MethodInterceptor deny = inv -> {
            throw new IllegalStateException("denied");
        };
        AopApi.Greeting deniedProxy = MiniAop.proxy(
                AopApi.Greeting.class, deniedTarget, Collections.singletonList(deny));
        try {
            deniedProxy.greet("blocked");
        } catch (IllegalStateException expected) {
            // 权限拦截器按预期拒绝
        }

        // TODO check 3：把下面两个占位参数替换为实际值和期望值
        // 验证短路后目标方法没有执行
        check("Demo2-01 denied target calls", null, "TODO");

        AopApi.Greeting directProxy = MiniAop.proxy(
                AopApi.Greeting.class, new AopApi.GreetingTarget(),
                Collections.emptyList());
        String exceptionName = "none";
        try {
            directProxy.divide(1, 0);
        } catch (RuntimeException e) {
            exceptionName = e.getClass().getSimpleName();
        }

        // TODO check 4：把下面两个占位参数替换为实际值和期望值
        // 验证调用方看到原始 ArithmeticException，而不是反射包装异常
        check("Demo2-02 target exception preserved", null, "TODO");

        System.out.println();
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }
}
