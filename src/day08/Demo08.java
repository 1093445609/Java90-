package src.day08;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 *  Demo08：Day 8 业务用例（2 条，共 4 条断言）+ 业务 3 问
 * ============================================================
 *  骨架由导师预建（check / 汇总行已写好），你只做两件事：
 *    1. 在 main 里按 TODO 注释补 2 条用例的代码，每条用例写 2 条 check，共 4 条
 *    2. 在下面的【答】后面填业务 3 问
 *  运行 Demo08，交卷标准：===== 通过 4 / 失败 0 =====
 *
 * ------------------------------------------------------------
 * 业务 3 问（各写 2—3 行，不会就写「不会」）：
 *
 * ① 线上接口要返回「某部门下所有在职员工姓名」。你用 Stream 一行链写完，
 *    还是老老实实写 for 循环？说出你选哪个、以及判断依据（至少 2 条）。
 * 【答】
 *
 * ② Stream 里写 filter 时踩过「只写中间操作没接终止操作」的坑，
 *    按「谁 / 什么时候 / 会怎样 / 怎么修」四格说清这个坑。
 * 【答】
 *
 * ③ Optional 是不是应该把代码里所有可能为 null 的地方都包起来？
 *    说出至少 2 个「不该用 Optional」的位置。
 * 【答】
 * ------------------------------------------------------------
 */
public class Demo08 {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    public static void main(String[] args) {

        // ========== 用例 ①：按城市分组，统计各城市人数（2 条 check） ==========
        List<Person> ps = Arrays.asList(
                new Person("张三", 20, "上海"),
                new Person("李四", 17, "北京"),
                new Person("王五", 18, "上海"),
                new Person("赵六", 16, "深圳")
        );
        Map<String, List<Person>> g = StreamUtil.groupByCity(ps);
        check("用例①-城市数", g.size(), 3);
        check("用例①-上海人数", g.get("上海").size(), 2);

        // ========== 用例 ②：兜底逻辑只在真缺值时才执行（2 条 check） ==========
        AtomicInteger c = new AtomicInteger(0);
        String result = StreamUtil.lazyFallback("real", c);
        check("用例②-返回正确值", result, "real");
        check("用例②-计数器未触发", c.get(), 0);

        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
        if (pass == 0) {
            System.out.println("还是空壳——两条用例都还没写。写完再交。");
        } else if (fail > 0) {
            System.out.println("还有 ❌，先修完再交卷。");
        } else {
            System.out.println("全绿，可以交卷。记得把这一行发给我。");
        }
    }

    // 业务3问
    /*
    ① 线上接口要返回「某部门下所有在职员工姓名」。你用 Stream 一行链写完，
       还是老老实实写 for 循环？说出你选哪个、以及判断依据（至少 2 条）。
    【答】
    我会优先选择用Stream链式写法实现。第一，Stream的代码更简洁，filter+map的组合能直接表达“过滤在职员工、提取姓名”的业务语义，可读性远高于嵌套的for循环，后续维护时一眼就能看懂逻辑。第二，Stream天然不会修改原集合，不需要手动维护临时列表的添加逻辑，能减少手动操作集合带来的低级bug。只有当数据量极大且需要极致手动优化性能的场景下，才会考虑用普通for循环。

    ② Stream 里写 filter 时踩过「只写中间操作没接终止操作」的坑，
       按「谁 / 什么时候 / 会怎样 / 怎么修」四格说清这个坑。
    【答】
    【谁】只声明了filter、map这类中间操作，没有调用终止操作的Stream代码行。
    【什么时候】写完中间操作后没有链式接上collect、forEach、count这类终止方法，也没有把Stream赋值给变量后续使用。
    【会怎样】所有中间操作的逻辑完全不会执行，没有任何数据处理结果，代码看起来没报错但业务逻辑完全失效，很难排查。
    【怎么修】在中间操作的末尾补上对应的终止操作，比如把结果收集成List返回，或者用forEach执行遍历逻辑，触发流的实际执行。

    ③ Optional 是不是应该把代码里所有可能为 null 的地方都包起来？
       说出至少 2 个「不该用 Optional」的位置。
    【答】
    不应该把所有可能为null的地方都用Optional包装，过度使用反而会让代码变得冗余复杂。第一个不该用的位置是方法的入参，给入参套Optional会让调用方的代码变得繁琐，直接在方法开头做空指针校验抛出异常，比用Optional包装更清晰高效。第二个不该用的位置是类的成员变量，用Optional做成员变量会增加序列化的复杂度，还会让类的内存占用变高，直接用null表示未赋值的状态，在使用前做空校验就足够了。
    */
}
