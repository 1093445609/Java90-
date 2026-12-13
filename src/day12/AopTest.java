package src.day12;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Day12 冻结验收测试：60 条断言 / 6 组。
 * 本文件由导师提供，学员不许修改。
 */
public class AopTest {

    private static int pass;
    private static int fail;

    private static void check(String name, boolean ok) {
        if (ok) {
            pass++;
        } else {
            fail++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }

    private static void eq(String name, Object actual, Object expected) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        check(name, ok);
        if (!ok) {
            System.out.println("  actual=" + actual + ", expected=" + expected);
        }
    }

    private static Throwable thrown(Runnable action) {
        try {
            action.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) {
        group1ProxyBasics();
        group2ValidationAndSnapshot();
        group3ChainAndShortCircuit();
        group4ObjectAndArguments();
        group5ExceptionsAndState();
        group6CombinedScenario();
        System.out.println();
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }

    // ==================== 组 1：代理基础（10） ====================
    private static void group1ProxyBasics() {
        AopApi.GreetingTarget target = new AopApi.GreetingTarget();
        AopApi.Greeting proxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.emptyList());

        check("G1-01 is JDK proxy", Proxy.isProxyClass(proxy.getClass()));
        check("G1-02 implements interface", proxy instanceof AopApi.Greeting);
        check("G1-03 is not target", proxy != target);
        eq("G1-04 empty chain result", proxy.greet("D12"), "hello:D12");
        eq("G1-05 target called", target.greetCalls, 1);
        AopApi.Greeting another = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.emptyList());
        check("G1-06 each proxy is distinct", another != proxy);
        check("G1-07 class loader", proxy.getClass().getClassLoader()
                == AopApi.Greeting.class.getClassLoader());
        eq("G1-08 interface count", proxy.getClass().getInterfaces().length, 1);
        check("G1-09 interface type", proxy.getClass().getInterfaces()[0]
                == AopApi.Greeting.class);
        check("G1-10 has invocation handler", Proxy.getInvocationHandler(proxy) != null);
    }

    // ==================== 组 2：校验与快照（10） ====================
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void group2ValidationAndSnapshot() {
        AopApi.GreetingTarget target = new AopApi.GreetingTarget();
        List<MiniAop.MethodInterceptor> empty = Collections.emptyList();

        check("G2-01 null interface", thrown(() ->
                MiniAop.proxy(null, target, empty)) instanceof IllegalArgumentException);
        check("G2-02 null target", thrown(() ->
                MiniAop.proxy(AopApi.Greeting.class, null, empty))
                instanceof IllegalArgumentException);
        check("G2-03 null interceptors", thrown(() ->
                MiniAop.proxy(AopApi.Greeting.class, target, null))
                instanceof IllegalArgumentException);
        check("G2-04 non-interface type", thrown(() ->
                MiniAop.proxy(AopApi.GreetingTarget.class, target, empty))
                instanceof IllegalArgumentException);
        check("G2-05 target type mismatch", thrown(() ->
                MiniAop.proxy((Class) AopApi.Failing.class, new Object(), empty))
                instanceof IllegalArgumentException);
        check("G2-06 null interceptor", thrown(() ->
                MiniAop.proxy(AopApi.Greeting.class, target,
                        Arrays.asList((MiniAop.MethodInterceptor) null)))
                instanceof IllegalArgumentException);

        AopApi.Greeting emptyProxy = MiniAop.proxy(
                AopApi.Greeting.class, target, empty);
        check("G2-07 empty list legal", emptyProxy != null);
        eq("G2-08 empty list delegates", emptyProxy.greet("empty"), "hello:empty");

        List<String> calls = new ArrayList<>();
        List<MiniAop.MethodInterceptor> mutable = new ArrayList<>();
        mutable.add(inv -> {
            calls.add("first");
            return inv.proceed();
        });
        AopApi.Greeting snapshotProxy = MiniAop.proxy(
                AopApi.Greeting.class, target, mutable);
        mutable.add(inv -> {
            calls.add("late");
            return inv.proceed();
        });
        snapshotProxy.greet("snapshot");
        eq("G2-09 added interceptor ignored", calls.toString(), "[first]");

        mutable.clear();
        snapshotProxy.greet("clear");
        eq("G2-10 clear does not affect proxy", calls.toString(), "[first, first]");
    }

    // ==================== 组 3：链、结果与短路（10） ====================
    private static void group3ChainAndShortCircuit() {
        AopApi.GreetingTarget target = new AopApi.GreetingTarget();
        List<String> trace = new ArrayList<>();

        MiniAop.MethodInterceptor a = inv -> {
            trace.add("A-before");
            Object result = inv.proceed();
            trace.add("A-after");
            return result;
        };
        MiniAop.MethodInterceptor b = inv -> {
            trace.add("B-before");
            Object result = inv.proceed();
            trace.add("B-after");
            return result;
        };
        AopApi.Greeting proxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Arrays.asList(a, b));

        trace.clear();
        eq("G3-01 final result", proxy.greet("chain"), "hello:chain");
        eq("G3-02 nested order", trace.toString(),
                "[A-before, B-before, B-after, A-after]");

        trace.clear();
        MiniAop.MethodInterceptor recorder = inv -> {
            trace.add(inv.getMethod().getName());
            return inv.proceed();
        };
        AopApi.Greeting recordProxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.singletonList(recorder));
        recordProxy.ping();
        eq("G3-03 real method name", trace.toString(), "[ping]");

        final int[] seen = {-1};
        MiniAop.MethodInterceptor argsReader = inv -> {
            Object[] values = inv.getArguments();
            seen[0] = (Integer) values[0] + (Integer) values[1];
            return inv.proceed();
        };
        AopApi.Greeting argsProxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.singletonList(argsReader));
        eq("G3-04 argument read", argsProxy.divide(9, 3), 3);
        eq("G3-05 argument values", seen[0], 12);

        AopApi.GreetingTarget shortTarget = new AopApi.GreetingTarget();
        MiniAop.MethodInterceptor shortCircuit = inv -> "blocked";
        AopApi.Greeting shortProxy = MiniAop.proxy(
                AopApi.Greeting.class, shortTarget, Collections.singletonList(shortCircuit));
        eq("G3-06 short-circuit result", shortProxy.greet("x"), "blocked");
        eq("G3-07 target not called", shortTarget.greetCalls, 0);

        List<String> shortTrace = new ArrayList<>();
        MiniAop.MethodInterceptor stop = inv -> {
            shortTrace.add("stop");
            return "stop-result";
        };
        MiniAop.MethodInterceptor never = inv -> {
            shortTrace.add("never");
            return inv.proceed();
        };
        AopApi.Greeting neverProxy = MiniAop.proxy(
                AopApi.Greeting.class, shortTarget, Arrays.asList(stop, never));
        eq("G3-08 later interceptor skipped", neverProxy.greet("x"), "stop-result");
        eq("G3-09 later trace", shortTrace.toString(), "[stop]");
        eq("G3-10 short target count unchanged", shortTarget.greetCalls, 0);
    }

    // ==================== 组 4：Object 方法与实参（10） ====================
    private static void group4ObjectAndArguments() {
        AopApi.GreetingTarget target = new AopApi.GreetingTarget();
        final int[] businessCalls = {0};
        MiniAop.MethodInterceptor interceptor = inv -> {
            businessCalls[0]++;
            return inv.proceed();
        };
        AopApi.Greeting proxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.singletonList(interceptor));

        eq("G4-01 toString", proxy.toString(), "GreetingTarget");
        check("G4-02 identity hash", proxy.hashCode()
                == System.identityHashCode(proxy));
        check("G4-03 equals self", proxy.equals(proxy));
        check("G4-04 not equal target", !proxy.equals(target));
        check("G4-05 not equal null", !proxy.equals(null));
        check("G4-06 not equal unrelated", !proxy.equals("other"));
        eq("G4-07 object methods bypass chain", businessCalls[0], 0);

        proxy.ping();
        eq("G4-08 no-arg target called", target.pingCalls, 1);
        eq("G4-09 no-arg entered chain", businessCalls[0], 1);

        final boolean[] argChecks = {false, false};
        MiniAop.MethodInterceptor argA = inv -> {
            Object[] first = inv.getArguments();
            argChecks[0] = first != inv.getArguments();
            first[0] = "mutated";
            return inv.proceed();
        };
        MiniAop.MethodInterceptor argB = inv -> {
            argChecks[1] = "original".equals(inv.getArguments()[0]);
            return inv.proceed();
        };
        AopApi.Greeting argProxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Arrays.asList(argA, argB));
        String snapshotResult = argProxy.greet("original");
        check("G4-10 defensive args and result",
                "hello:original".equals(snapshotResult) && argChecks[0] && argChecks[1]);
    }

    // ==================== 组 5：异常与状态（10） ====================
    private static void group5ExceptionsAndState() {
        AopApi.GreetingTarget target = new AopApi.GreetingTarget();
        AopApi.Greeting proxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.emptyList());
        Throwable arithmetic = thrown(() -> proxy.divide(1, 0));
        check("G5-01 arithmetic type", arithmetic instanceof ArithmeticException);
        check("G5-02 no reflection wrapper", !(arithmetic instanceof InvocationTargetException));
        eq("G5-03 arithmetic message",
                arithmetic == null ? null : arithmetic.getMessage(), "/ by zero");

        AopApi.FailingTarget failingTarget = new AopApi.FailingTarget();
        AopApi.Failing failingProxy = MiniAop.proxy(
                AopApi.Failing.class, failingTarget, Collections.emptyList());
        Throwable targetFailure = thrown(failingProxy::explode);
        check("G5-04 same target exception", targetFailure == failingTarget.failure);

        final RuntimeException interceptorFailure =
                new IllegalStateException("interceptor-failure");
        MiniAop.MethodInterceptor badInterceptor = inv -> {
            throw interceptorFailure;
        };
        AopApi.Greeting badProxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.singletonList(badInterceptor));
        Throwable fromInterceptor = thrown(() -> badProxy.greet("x"));
        check("G5-05 interceptor exception preserved", fromInterceptor == interceptorFailure);

        MiniAop.MethodInterceptor twice = inv -> {
            inv.proceed();
            return inv.proceed();
        };
        AopApi.Greeting twiceProxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.singletonList(twice));
        Throwable twiceFailure = thrown(() -> twiceProxy.greet("twice"));
        check("G5-06 second proceed rejected", twiceFailure instanceof IllegalStateException);

        eq("G5-07 state through proxy", proxy.greet("state"), "hello:state");
        eq("G5-08 target state changed", target.lastName, "state");
        proxy.ping();
        eq("G5-09 void method state", target.pingCalls, 1);

        final List<String> after = new ArrayList<>();
        MiniAop.MethodInterceptor noFinally = inv -> {
            Object value = inv.proceed();
            after.add("after");
            return value;
        };
        AopApi.Greeting throwingProxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Collections.singletonList(noFinally));
        thrown(() -> throwingProxy.divide(1, 0));
        eq("G5-10 after skipped on exception", after.size(), 0);
    }

    // ==================== 组 6：综合场景（10） ====================
    private static void group6CombinedScenario() {
        AopApi.GreetingTarget target = new AopApi.GreetingTarget();
        List<String> trace = new ArrayList<>();
        MiniAop.MethodInterceptor log = inv -> {
            trace.add("log-before");
            Object result = inv.proceed();
            trace.add("log-after");
            return result;
        };
        MiniAop.MethodInterceptor timing = inv -> {
            trace.add("timing-before");
            Object result = inv.proceed();
            trace.add("timing-after");
            return result;
        };
        AopApi.Greeting proxy = MiniAop.proxy(
                AopApi.Greeting.class, target, Arrays.asList(log, timing));

        eq("G6-01 combined result", proxy.greet("combined"), "hello:combined");
        eq("G6-02 combined order", trace.toString(),
                "[log-before, timing-before, timing-after, log-after]");
        eq("G6-03 target once", target.greetCalls, 1);

        AopApi.GreetingTarget deniedTarget = new AopApi.GreetingTarget();
        MiniAop.MethodInterceptor deny = inv -> {
            throw new IllegalStateException("denied");
        };
        AopApi.Greeting denied = MiniAop.proxy(
                AopApi.Greeting.class, deniedTarget, Collections.singletonList(deny));
        Throwable deniedFailure = thrown(() -> denied.greet("denied"));
        check("G6-04 permission exception", deniedFailure instanceof IllegalStateException);
        eq("G6-05 denied target not called", deniedTarget.greetCalls, 0);

        MiniAop.MethodInterceptor allow = inv -> inv.proceed();
        AopApi.Greeting allowed = MiniAop.proxy(
                AopApi.Greeting.class, deniedTarget, Collections.singletonList(allow));
        eq("G6-06 allowed result", allowed.greet("allowed"), "hello:allowed");
        eq("G6-07 allowed target called", deniedTarget.greetCalls, 1);

        eq("G6-08 divide through combined proxy", proxy.divide(20, 4), 5);
        check("G6-09 combined trace contains target window",
                trace.toString().contains("timing-before, timing-after"));
        eq("G6-10 final target state", target.lastName, "combined");
    }
}
