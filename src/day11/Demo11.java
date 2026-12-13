package src.day11;

/**
 * ============================================================
 *  Demo11：自己写 2 条业务场景用例（最小测试训练，导师不代写）
 * ============================================================
 *  这是「你自己设计断言」的练习：骨架已建好，你只做两件事
 *    ① 在下面 4 个 TODO 处各写 1 条 check（共 4 条断言）
 *    ② 在头部 3 个【答】后填业务理解（不要写说明行、不要复述题目）
 *
 *  业务 3 问（直接在【答】后写，答不出就写「不会」）：
 *    ① 为什么 Spring 里 Bean 默认单例，而不是每个请求都 new 一个？
 *       【答】减少对象创建和GC开销，提升性能；无状态 Service 可安全复用，有状态需隔离/同步，单例本身不保证线程安全。
 *
 *    ② 循环依赖为什么不能靠「先 new A 再填 B」解决？Spring 三级缓存主要解决哪一层问题？
 *       【答】因为A未初始化完成，直接引用会导致使用半成品对象；三级缓存解决单例Setter注入循环依赖，通过早期引用暴露Bean。
 *    ③ @Autowired 按类型找到多个实现时，Spring 怎么消歧？我们手写版是怎么做的？
 *       【答】@Qualifier 先限定 → 剩余多个时 @Primary → byName」；
 *       手写版明确「byType 唯一直接注入，多候选只按字段名，仍不唯一抛 IAE。
 *
 *  交卷标准：最后一行 ===== 通过 4 / 失败 0 =====
 * ============================================================
 */
public class Demo11 {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    public static void main(String[] args) throws NoSuchFieldException, IllegalAccessException {

        // ========== 用例 ①：下单服务依赖问候语，验证注入生效 + 单例复用（2 条 check） ==========
        MiniIoc c = new MiniIoc();
        c.register(BeanLab.CnGreeting.class);
        c.register(BeanLab.UserService.class);
        BeanLab.UserService us = c.getBean(BeanLab.UserService.class);

        // TODO 在这里写用例 ① 的两条 check
        //   提示：一条验 us.welcome()，一条验注入进来的 greeting 与 c.getBean("cnGreeting", ...) 是同一对象
        check("Demo1-01 UserService welcome", us.welcome(), "你好:user");
        java.lang.reflect.Field field = BeanLab.UserService.class.getDeclaredField("cnGreeting");
        field.setAccessible(true);
        Object injectedGreeting = field.get(us);
        BeanLab.CnGreeting greetingFromContainer = c.getBean("cnGreeting", BeanLab.CnGreeting.class);
        check("Demo1-02 Injected bean is singleton instance", injectedGreeting == greetingFromContainer, true);
        // ========== 用例 ②：原型每次新建 + 销毁回调，验证 scope 与生命周期（2 条 check） ==========
        MiniIoc c2 = new MiniIoc();
        c2.register(BeanLab.PrototypeBean.class);
        c2.register(BeanLab.LifecycleBean.class);
        Object p1 = c2.getBean("prototypeBean", BeanLab.PrototypeBean.class);
        Object p2 = c2.getBean("prototypeBean", BeanLab.PrototypeBean.class);
        BeanLab.LifecycleBean lb = c2.getBean("lifecycleBean", BeanLab.LifecycleBean.class);
        c2.destroy();

        // TODO 在这里写用例 ② 的两条 check
        //   提示：一条验 p1 != p2，一条验 destroy 之后 lb.destroyCalls
        // 1. 验证原型模式：两次获取的 PrototypeBean 应该是不同的实例
        check("Demo2-01 Prototype beans are different", p1 != p2, true);

        // 2. 验证生命周期：销毁容器后，LifecycleBean 的 destroy 方法应被调用
        check("Demo2-02 Destroy callback executed", lb.destroyCalls, 1);
        System.out.println();
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }
}
