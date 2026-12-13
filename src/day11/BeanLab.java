package src.day11;

import src.day11.MiniIoc.Autowired;
import src.day11.MiniIoc.Component;
import src.day11.MiniIoc.Destroy;
import src.day11.MiniIoc.Init;
import src.day11.MiniIoc.Scope;

/**
 * ============================================================
 *  BeanLab：Day 11 示例 Bean 类（由导师预建并冻结，学员不许改）
 * ============================================================
 *  这里放的是「被容器管理的类」，用来验证你写的 MiniIoc 是否真的会
 *  注册、创建、注入、走生命周期。
 *
 *  你不需要改本文件，也不需要新建任何 Bean 类。
 *  所有类都是静态内部类，import 的是 MiniIoc 里的自定义注解。
 */
public class BeanLab {

    /** 一个接口，故意配两个实现，用来考「多个候选怎么选」 */
    public interface Greeting {
        String greet();
    }

    @Component("cnGreeting")
    public static class CnGreeting implements Greeting {
        public String greet() { return "你好"; }
    }

    @Component("enGreeting")
    public static class EnGreeting implements Greeting {
        public String greet() { return "hello"; }
    }

    /** 默认 beanName = decapitalize(simpleName) = "userService" */
    @Component
    public static class UserService {
        @Autowired
        private Greeting cnGreeting;          // 字段名与候选 beanName 同名 → 消歧
        private Greeting notInjected;         // 没有 @Autowired，必须保持 null

        public String welcome() { return cnGreeting.greet() + ":user"; }
        public Greeting getGreeting() { return cnGreeting; }
        public Greeting getNotInjected() { return notInjected; }
    }

    /** 零依赖、零 init/destroy —— 边界 0 用 */
    @Component
    public static class OrderService {
        public String code() { return "ORDER"; }
    }

    @Component
    public static class LifecycleBean {
        public int initCalls;
        public int destroyCalls;

        @Init
        public void init() { initCalls++; }

        @Destroy
        public void destroy() { destroyCalls++; }
    }

    @Scope("prototype")
    @Component
    public static class PrototypeBean {
        public String tag() { return "P"; }
    }

    // ---------- 三层依赖：Alpha → Beta → Gamma，用来验「依赖先初始化」 ----------

    @Component("alpha")
    public static class Alpha {
        @Autowired private Beta beta;
        public int initCalls;
        @Init public void init() { initCalls++; }
        public Beta getBeta() { return beta; }
    }

    @Component("beta")
    public static class Beta {
        @Autowired private Gamma gamma;
        public int initCalls;
        @Init public void init() { initCalls++; }
        public Gamma getGamma() { return gamma; }
    }

    @Component("gamma")
    public static class Gamma {
        public int initCalls;
        @Init public void init() { initCalls++; }
    }

    // ---------- 循环依赖 ----------

    @Component("cycleA")
    public static class CycleA {
        @Autowired private CycleB b;
        public CycleB getB() { return b; }
    }

    @Component("cycleB")
    public static class CycleB {
        @Autowired private CycleA a;
        public CycleA getA() { return a; }
    }

    @Component("selfCycle")
    public static class SelfCycle {
        @Autowired private SelfCycle self;
    }

    // ---------- 依赖缺失 / 普通 Bean / 特殊命名 / 非法 scope ----------

    @Component("orphan")
    public static class Orphan {
        @Autowired private MissingDep missing;
    }

    /** 故意不注册 */
    public static class MissingDep { }

    @Component("plain")
    public static class PlainBean {
        public String tag = "default";
    }

    /** 前两个字母都大写 → Java Beans decapitalize 规则保持原样 */
    @Component
    public static class URLParser {
        public String parse() { return "url"; }
    }

    @Scope("session")
    @Component
    public static class BadScopeBean { }
}
