package src.day11;

import java.util.List;

/**
 * ============================================================
 *  Day 11 验收测试：Spring IOC / DI 与手写迷你 IOC 容器
 * ============================================================
 * 运行方式（在 java_test 目录下，加 -Dfile.encoding=UTF-8 防中文乱码）：
 *     javac -encoding UTF-8 -d out src/day11/*.java
 *     java -Dfile.encoding=UTF-8 -cp out src.day11.IocTest
 * 交卷标准：最后一行输出 ===== 通过 70 / 失败 0 =====（共 70 条断言，6 组）
 *
 * 【本文件由导师提供，冻结，不许修改】（md5 记在 TASK.md，改断言 = 作弊）
 * 【BeanLab.java 同样由导师冻结，不许修改】
 *
 * 你要写的文件：MiniIoc.java / Demo11.java
 * 规格见 02-每日代码实战/D011-手写迷你IOC容器/TASK.md 第 3 步。
 *
 * ------------------------------------------------------------
 * 第一原则：确定性。全部断言只看「容器状态 / 实例身份 / 调用次数 / 顺序」，
 *   不依赖线程调度，不依赖 Spring jar（纯 JDK8 反射 + 自定义注解）。
 * 空壳防护：getBean 返回 null 时用 eval() 收口成一条 ❌，不会 NPE 中断，
 *   保证 70 条断言永远能完整打完（和 D10 的 parts() 同思路）。
 * ------------------------------------------------------------
 */
public class IocTest {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    interface Action { void run() throws Exception; }
    interface Value { Object get() throws Exception; }

    /** 返回抛出的异常简单类名；没抛则返回「没抛异常」 */
    private static String exceptionOf(Action a) {
        try { a.run(); return "没抛异常"; }
        catch (Exception e) { return e.getClass().getSimpleName(); }
    }

    /** 防空壳 getBean 返回 null 造成 NPE 中断，让每条断言都能打完 */
    private static Object eval(Value v) {
        try { return v.get(); }
        catch (Exception e) { return "异常:" + e.getClass().getSimpleName(); }
    }

    private static void group(String title) {
        System.out.println();
        System.out.println("---------- " + title + " ----------");
    }

    // ==================== 组 1：注册与定义查询（12 条） ====================

    private static void group1() {
        group("组 1 · 注册 / beanName / definitionCount");

        MiniIoc c = new MiniIoc();
        check("G1-01 definitionCount 初始 0", c.definitionCount(), 0);
        c.register(BeanLab.CnGreeting.class);
        check("G1-02 contains cnGreeting", c.contains("cnGreeting"), true);
        check("G1-03 definitionCount 1", c.definitionCount(), 1);
        check("G1-04 beanNameOf 真实采集", c.beanNameOf(BeanLab.CnGreeting.class), "cnGreeting");

        c.register(BeanLab.UserService.class);
        check("G1-05 默认名 userService", c.contains("userService"), true);
        check("G1-06 beanNameOf UserService", c.beanNameOf(BeanLab.UserService.class), "userService");
        check("G1-07 definitionCount 2", c.definitionCount(), 2);

        c.register("customName", BeanLab.OrderService.class);
        check("G1-08 指定名注册", c.contains("customName"), true);
        check("G1-09 指定名 beanNameOf", c.beanNameOf(BeanLab.OrderService.class), "customName");

        check("G1-10 register(null) → IAE", exceptionOf(new Action() {
            public void run() { c.register((Class<?>) null); }
        }), "IllegalArgumentException");
        check("G1-11 无 @Component 类 → IAE", exceptionOf(new Action() {
            public void run() { c.register(BeanLab.MissingDep.class); }
        }), "IllegalArgumentException");
        check("G1-12 重名注册 → IAE", exceptionOf(new Action() {
            public void run() { c.register("cnGreeting", BeanLab.EnGreeting.class); }
        }), "IllegalArgumentException");
    }

    // ==================== 组 2：参数校验与命名规则（10 条） ====================

    private static void group2() {
        group("组 2 · 参数校验 / decapitalize / 边界 0");

        MiniIoc c = new MiniIoc();
        check("G2-01 register(\"\",type) → IAE", exceptionOf(new Action() {
            public void run() { c.register("", BeanLab.CnGreeting.class); }
        }), "IllegalArgumentException");
        check("G2-02 register(\"   \",type) → IAE", exceptionOf(new Action() {
            public void run() { c.register("   ", BeanLab.CnGreeting.class); }
        }), "IllegalArgumentException");
        check("G2-03 register(name,null) → IAE", exceptionOf(new Action() {
            public void run() { c.register("x", null); }
        }), "IllegalArgumentException");
        check("G2-04 非法 @Scope 值 → IAE", exceptionOf(new Action() {
            public void run() { c.register(BeanLab.BadScopeBean.class); }
        }), "IllegalArgumentException");

        check("G2-05 decapitalize(UserService)", eval(new Value() {
            public Object get() { return MiniIoc.decapitalize("UserService"); }
        }), "userService");
        check("G2-06 decapitalize(URLParser) 双大写不变", eval(new Value() {
            public Object get() { return MiniIoc.decapitalize("URLParser"); }
        }), "URLParser");
        check("G2-07 decapitalize(\"\") 边界 0", eval(new Value() {
            public Object get() { return MiniIoc.decapitalize(""); }
        }), "");
        check("G2-08 decapitalize(null) → IAE", exceptionOf(new Action() {
            public void run() { MiniIoc.decapitalize(null); }
        }), "IllegalArgumentException");
        check("G2-09 beanNameOf 未注册 → null", c.beanNameOf(BeanLab.CnGreeting.class), null);
        check("G2-10 contains 不存在 → false", c.contains("nope"), false);
    }

    // ==================== 组 3：单例 / 原型 / 实例计数（12 条） ====================

    private static void group3() {
        group("组 3 · singleton / prototype / instanceCount");

        MiniIoc c = new MiniIoc();
        c.register(BeanLab.CnGreeting.class);
        c.register(BeanLab.UserService.class);
        c.register(BeanLab.PrototypeBean.class);
        c.register(BeanLab.OrderService.class);

        check("G3-01 isSingleton cnGreeting", c.isSingleton("cnGreeting"), true);
        check("G3-02 默认 scope 是 singleton", c.isSingleton("userService"), true);
        check("G3-03 @Scope(prototype)", c.isSingleton("prototypeBean"), false);
        check("G3-04 isSingleton 未注册 → IAE", exceptionOf(new Action() {
            public void run() { c.isSingleton("nope"); }
        }), "IllegalArgumentException");
        check("G3-05 instanceCount 初始 0", c.instanceCount(), 0);

        final Object a = c.getBean("cnGreeting", BeanLab.CnGreeting.class);
        final Object b = c.getBean("cnGreeting", BeanLab.CnGreeting.class);
        check("G3-06 单例返回同一实例", a == b, true);
        check("G3-07 单例只创建一次", c.instanceCount(), 1);

        final Object p1 = c.getBean("prototypeBean", BeanLab.PrototypeBean.class);
        final Object p2 = c.getBean("prototypeBean", BeanLab.PrototypeBean.class);
        check("G3-08 原型返回不同实例", p1 != p2, true);
        check("G3-09 原型每次都创建", c.instanceCount(), 3);

        final BeanLab.UserService u = c.getBean("userService", BeanLab.UserService.class);
        check("G3-10 注入的是同一单例", eval(new Value() {
            public Object get() { return u.getGreeting() == a; }
        }), true);
        check("G3-11 依赖命中缓存不重复创建", c.instanceCount(), 4);
        check("G3-12 definitionCount 不随实例变化", c.definitionCount(), 4);
    }

    // ==================== 组 4：依赖注入 / 生命周期（14 条） ====================

    private static void group4() {
        group("组 4 · @Autowired / 多候选消歧 / @Init");

        final MiniIoc c = new MiniIoc();
        c.register(BeanLab.CnGreeting.class);
        c.register(BeanLab.EnGreeting.class);
        c.register(BeanLab.UserService.class);
        c.register(BeanLab.Alpha.class);
        c.register(BeanLab.Beta.class);
        c.register(BeanLab.Gamma.class);
        c.register(BeanLab.LifecycleBean.class);
        c.register(BeanLab.PlainBean.class);

        final BeanLab.UserService us = c.getBean(BeanLab.UserService.class);
        check("G4-01 按类型唯一获取", eval(new Value() {
            public Object get() { return us.welcome(); }
        }), "你好:user");
        check("G4-02 多候选按字段名消歧", eval(new Value() {
            public Object get() { return us.getGreeting() instanceof BeanLab.CnGreeting; }
        }), true);
        check("G4-03 无 @Autowired 字段保持 null", eval(new Value() {
            public Object get() { return us.getNotInjected(); }
        }), null);
        check("G4-04 getBean(Greeting.class) 多候选 → IAE", exceptionOf(new Action() {
            public void run() { c.getBean(BeanLab.Greeting.class); }
        }), "IllegalArgumentException");
        check("G4-05 getBean 未注册类型 → IAE", exceptionOf(new Action() {
            public void run() { c.getBean(BeanLab.MissingDep.class); }
        }), "IllegalArgumentException");
        check("G4-06 getBean((Class)null) → IAE", exceptionOf(new Action() {
            public void run() { c.getBean((Class<?>) null); }
        }), "IllegalArgumentException");
        check("G4-07 名字存在但类型不匹配 → IAE", exceptionOf(new Action() {
            public void run() { c.getBean("cnGreeting", BeanLab.EnGreeting.class); }
        }), "IllegalArgumentException");
        check("G4-08 名字不存在 → IAE", exceptionOf(new Action() {
            public void run() { c.getBean("nope", BeanLab.PlainBean.class); }
        }), "IllegalArgumentException");
        check("G4-09 name=null → IAE", exceptionOf(new Action() {
            public void run() { c.getBean(null, BeanLab.PlainBean.class); }
        }), "IllegalArgumentException");

        final BeanLab.Alpha alpha = c.getBean("alpha", BeanLab.Alpha.class);
        check("G4-10 三层依赖注入成功", eval(new Value() {
            public Object get() { return alpha.getBeta().getGamma() != null; }
        }), true);
        final List<String> order = c.initOrder();
        check("G4-11 gamma 先于 beta", eval(new Value() {
            public Object get() { return order.indexOf("gamma") < order.indexOf("beta"); }
        }), true);
        check("G4-12 beta 先于 alpha", eval(new Value() {
            public Object get() { return order.indexOf("beta") < order.indexOf("alpha"); }
        }), true);
        check("G4-13 @Init 只调一次", eval(new Value() {
            public Object get() { return alpha.initCalls; }
        }), 1);
        final BeanLab.LifecycleBean lb = c.getBean("lifecycleBean", BeanLab.LifecycleBean.class);
        check("G4-14 @Init 生效", eval(new Value() {
            public Object get() { return lb.initCalls; }
        }), 1);
    }

    // ==================== 组 5：销毁 / 循环依赖 / 异常恢复（12 条） ====================

    private static void group5() {
        group("组 5 · destroy / CyclicDependencyException / 状态恢复");

        final MiniIoc c = new MiniIoc();
        c.register(BeanLab.LifecycleBean.class);
        c.register(BeanLab.PrototypeBean.class);
        c.register(BeanLab.CycleA.class);
        c.register(BeanLab.CycleB.class);
        c.register(BeanLab.SelfCycle.class);
        c.register(BeanLab.Orphan.class);
        c.register(BeanLab.OrderService.class);

        final BeanLab.LifecycleBean lb = c.getBean("lifecycleBean", BeanLab.LifecycleBean.class);
        c.getBean("prototypeBean", BeanLab.PrototypeBean.class);
        check("G5-01 destroyedCount 初始 0", c.destroyedCount(), 0);
        check("G5-02 互相循环 → CyclicDependencyException", exceptionOf(new Action() {
            public void run() { c.getBean("cycleA", BeanLab.CycleA.class); }
        }), "CyclicDependencyException");
        check("G5-03 自循环 → CyclicDependencyException", exceptionOf(new Action() {
            public void run() { c.getBean("selfCycle", BeanLab.SelfCycle.class); }
        }), "CyclicDependencyException");
        check("G5-04 依赖缺失 → IAE", exceptionOf(new Action() {
            public void run() { c.getBean("orphan", BeanLab.Orphan.class); }
        }), "IllegalArgumentException");
        check("G5-05 异常后容器仍可用", eval(new Value() {
            public Object get() { return c.getBean("orderService", BeanLab.OrderService.class).code(); }
        }), "ORDER");

        c.destroy();
        check("G5-06 @Destroy 生效", eval(new Value() {
            public Object get() { return lb.destroyCalls; }
        }), 1);
        check("G5-07 destroyedCount", c.destroyedCount(), 1);
        c.destroy();
        check("G5-08 重复 destroy 不重复调用", eval(new Value() {
            public Object get() { return lb.destroyCalls; }
        }), 1);
        check("G5-09 重复 destroy 不重复计数", c.destroyedCount(), 1);
        final BeanLab.LifecycleBean lb2 = c.getBean("lifecycleBean", BeanLab.LifecycleBean.class);
        check("G5-10 destroy 后单例重建", lb2 != lb, true);
        check("G5-11 重建后 @Init 重新调用", eval(new Value() {
            public Object get() { return lb2.initCalls; }
        }), 1);
        check("G5-12 instanceCount 累计不重置", c.instanceCount(), 8);
    }

    // ==================== 组 6：真实采集 / 防硬编码 / 容器隔离（10 条） ====================

    private static void group6() {
        group("组 6 · 真实采集 / 换名防硬编码 / 容器隔离");

        final MiniIoc c1 = new MiniIoc();
        final MiniIoc c2 = new MiniIoc();
        c1.register(BeanLab.CnGreeting.class);
        check("G6-01 c1 容器独立", c1.definitionCount(), 1);
        check("G6-02 c2 容器独立", c2.definitionCount(), 0);

        c2.register("renamed", BeanLab.CnGreeting.class);
        check("G6-03 换名后 beanNameOf", c2.beanNameOf(BeanLab.CnGreeting.class), "renamed");
        check("G6-04 换名后旧名不存在", c2.contains("cnGreeting"), false);
        check("G6-05 换名后新名可用", eval(new Value() {
            public Object get() { return c2.getBean("renamed", BeanLab.CnGreeting.class).greet(); }
        }), "你好");
        check("G6-06 c1 不受影响", eval(new Value() {
            public Object get() { return c1.getBean("cnGreeting", BeanLab.CnGreeting.class).greet(); }
        }), "你好");

        c1.register(BeanLab.URLParser.class);
        check("G6-07 双大写类名默认名可用", eval(new Value() {
            public Object get() { return c1.getBean("URLParser", BeanLab.URLParser.class).parse(); }
        }), "url");
        check("G6-08 decapitalize(OrderService)", eval(new Value() {
            public Object get() { return MiniIoc.decapitalize("OrderService"); }
        }), "orderService");
        c1.register(BeanLab.PlainBean.class);
        check("G6-09 零依赖 Bean 正常创建", eval(new Value() {
            public Object get() { return c1.getBean("plain", BeanLab.PlainBean.class).tag; }
        }), "default");
        check("G6-10 initOrder 记录真实创建顺序", eval(new Value() {
            public Object get() { return c1.initOrder().size(); }
        }), 3);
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
