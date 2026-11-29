package src.day08;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * ============================================================
 *  Day 8 验收测试：Lambda / Stream / Optional（65 条断言，6 组）
 * ============================================================
 * 运行方式（在 java_test 目录下，加 -Dfile.encoding=UTF-8 防中文乱码）：
 *     javac -encoding UTF-8 -d out src/day08/*.java
 *     java -Dfile.encoding=UTF-8 -cp out src.day08.LambdaStreamTest
 * 交卷标准：最后一行输出 ===== 通过 65 / 失败 0 =====
 * 空壳基线（导师已实跑）：===== 通过 13 / 失败 52 =====（不崩）
 *
 * 本文件由导师提供，冻结，不许修改（记 md5，改断言 = 作弊）。
 * 你要写的文件：StreamUtil.java / LambdaLab.java / Demo08.java
 * 规格见 02-每日代码实战/D008-Lambda与Stream实战/TASK.md 第 3 步。
 */
public class LambdaStreamTest {

    private static int pass = 0;
    private static int fail = 0;

    // ==================== 断言工具 ====================

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    interface Action { void run() throws Exception; }

    /** 返回抛出的异常简单类名；没抛则返回「没抛异常」 */
    private static String exceptionOf(Action a) {
        try { a.run(); return "没抛异常"; }
        catch (Exception e) { return e.getClass().getSimpleName(); }
    }

    /** 防 NPE：学员返回 null 时算 ❌，不让测试崩掉 */
    private static int sizeOf(List<?> l) { return l == null ? -1 : l.size(); }
    private static int sizeOf(Map<?, ?> m) { return m == null ? -1 : m.size(); }
    private static Object mapGet(Map<?, ?> m, Object k) {
        return m == null ? "map为null" : m.get(k);
    }
    private static int listSize(Object o) {
        return (o instanceof List) ? ((List<?>) o).size() : -1;
    }
    private static Object safeTest(Predicate<String> p, String s) {
        return p == null ? "predicate为null" : p.test(s);
    }
    private static Object safeSort(Comparator<String> c, List<String> src) {
        if (c == null) return "comparator为null";
        List<String> copy = new ArrayList<String>(src);
        Collections.sort(copy, c);
        return copy;
    }

    // ==================== 测试数据 ====================

    private static List<Person> people() {
        return new ArrayList<Person>(Arrays.asList(
                new Person("张三", 20, "上海"),
                new Person("李四", 17, "北京"),
                new Person("王五", 18, "上海"),
                new Person("赵六", 16, "深圳")));
    }

    private static List<Person> single(int age) {
        return new ArrayList<Person>(Arrays.asList(new Person("A", age, "X")));
    }

    private static Map<String, List<Person>> expectedGroups() {
        Map<String, List<Person>> m = new HashMap<String, List<Person>>();
        m.put("上海", Arrays.asList(new Person("张三", 20, "上海"), new Person("王五", 18, "上海")));
        m.put("北京", Arrays.asList(new Person("李四", 17, "北京")));
        m.put("深圳", Arrays.asList(new Person("赵六", 16, "深圳")));
        return m;
    }

    // ==================== 主流程 ====================

    public static void main(String[] args) {
        g1();
        g2();
        g3();
        g4();
        g5();
        g6();
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
        if (fail == 0) {
            System.out.println("全绿，可以交卷。记得把这一行发给我。");
        } else {
            System.out.println("还有 ❌，按组修完再交卷。");
        }
    }

    /** 组 1：filter / map / distinct / joining */
    private static void g1() {
        System.out.println("\n【组 1】filter / map / distinct / joining");
        List<Person> ps = people();
        check("G1-1 成年人姓名", StreamUtil.namesOfAdults(ps), Arrays.asList("张三", "王五"));
        check("G1-2 空列表", StreamUtil.namesOfAdults(new ArrayList<Person>()), new ArrayList<String>());
        check("G1-3 null 抛 IAE", exceptionOf(() -> StreamUtil.namesOfAdults(null)), "IllegalArgumentException");
        check("G1-4 不改源集合", ps.size(), 4);
        check("G1-5 边界 age=18 算成年", StreamUtil.namesOfAdults(single(18)), Arrays.asList("A"));
        check("G1-6 边界 age=17 不算", StreamUtil.namesOfAdults(single(17)), new ArrayList<String>());
        List<String> raw = new ArrayList<String>(Arrays.asList("b", "a", "b", "c"));
        check("G1-7 distinct+sorted", StreamUtil.distinctSorted(raw), Arrays.asList("a", "b", "c"));
        check("G1-8 distinctSorted 空", StreamUtil.distinctSorted(new ArrayList<String>()), new ArrayList<String>());
        check("G1-9 distinctSorted null 抛 IAE", exceptionOf(() -> StreamUtil.distinctSorted(null)), "IllegalArgumentException");
        check("G1-10 distinctSorted 不改源", raw, Arrays.asList("b", "a", "b", "c"));
        check("G1-11 joinNames", StreamUtil.joinNames(people()), "张三, 李四, 王五, 赵六");
        check("G1-12 joinNames 空", StreamUtil.joinNames(new ArrayList<Person>()), "");
        check("G1-13 joinNames 单个无分隔符", StreamUtil.joinNames(single(20)), "A");
        check("G1-14 joinNames null 抛 IAE", exceptionOf(() -> StreamUtil.joinNames(null)), "IllegalArgumentException");
    }

    /** 组 2：数值统计 + 边界 0 */
    private static void g2() {
        System.out.println("\n【组 2】数值统计 / 边界 0");
        check("G2-1 countFailed 混合", StreamUtil.countFailed(Arrays.asList(59, 60, 61, 0, 100)), 2L);
        check("G2-2 60 分及格不算", StreamUtil.countFailed(Arrays.asList(60)), 0L);
        check("G2-3 0 分算不及格", StreamUtil.countFailed(Arrays.asList(0)), 1L);
        check("G2-4 countFailed 空", StreamUtil.countFailed(new ArrayList<Integer>()), 0L);
        check("G2-5 countFailed null 抛 IAE", exceptionOf(() -> StreamUtil.countFailed(null)), "IllegalArgumentException");
        check("G2-6 sumPositive 混合", StreamUtil.sumPositive(Arrays.asList(1, -2, 3, 0, 4)), 8);
        check("G2-7 sumPositive 空", StreamUtil.sumPositive(new ArrayList<Integer>()), 0);
        check("G2-8 sumPositive null 抛 IAE", exceptionOf(() -> StreamUtil.sumPositive(null)), "IllegalArgumentException");
        check("G2-9 sumPositive 全 0", StreamUtil.sumPositive(Arrays.asList(0, 0)), 0);
        check("G2-10 reduceSum", StreamUtil.reduceSum(Arrays.asList(1, 2, 3)), 6);
        check("G2-11 reduceSum 空（identity 0）", StreamUtil.reduceSum(new ArrayList<Integer>()), 0);
        check("G2-12 reduceSum null 抛 IAE", exceptionOf(() -> StreamUtil.reduceSum(null)), "IllegalArgumentException");
    }

    /** 组 3：topN —— 边界 0 惯性重点盯防 */
    private static void g3() {
        System.out.println("\n【组 3】topN / sorted + limit（边界 0）");
        List<Integer> nums = new ArrayList<Integer>(Arrays.asList(5, 1, 9, 3));
        check("G3-1 topN 2", StreamUtil.topN(nums, 2), Arrays.asList(9, 5));
        check("G3-2 topN 0 返回空", StreamUtil.topN(nums, 0), new ArrayList<Integer>());
        check("G3-3 topN 负数返回空", StreamUtil.topN(nums, -1), new ArrayList<Integer>());
        check("G3-4 topN n 超长返回全部", StreamUtil.topN(nums, 10), Arrays.asList(9, 5, 3, 1));
        check("G3-5 topN 空列表", StreamUtil.topN(new ArrayList<Integer>(), 3), new ArrayList<Integer>());
        check("G3-6 topN null 抛 IAE", exceptionOf(() -> StreamUtil.topN(null, 2)), "IllegalArgumentException");
        check("G3-7 topN 不改源集合", nums, Arrays.asList(5, 1, 9, 3));
    }

    /** 组 4：Collectors.groupingBy / findFirst */
    private static void g4() {
        System.out.println("\n【组 4】Collectors 分组 / findFirst");
        check("G4-1 groupByCity", StreamUtil.groupByCity(people()), expectedGroups());
        check("G4-2 groupByCity 空", StreamUtil.groupByCity(new ArrayList<Person>()), new HashMap<String, List<Person>>());
        check("G4-3 groupByCity null 抛 IAE", exceptionOf(() -> StreamUtil.groupByCity(null)), "IllegalArgumentException");
        Map<String, List<Person>> g = StreamUtil.groupByCity(people());
        check("G4-4 城市数", sizeOf(g), 3);
        check("G4-5 上海人数", listSize(mapGet(g, "上海")), 2);
        check("G4-6 findFirst 上海", StreamUtil.findFirstByCity(people(), "上海"),
                Optional.of(new Person("张三", 20, "上海")));
        check("G4-7 findFirst 找不到返回 empty", StreamUtil.findFirstByCity(people(), "广州"), Optional.empty());
        check("G4-8 findFirst 空列表", StreamUtil.findFirstByCity(new ArrayList<Person>(), "上海"), Optional.empty());
        check("G4-9 findFirst null 抛 IAE", exceptionOf(() -> StreamUtil.findFirstByCity(null, "上海")), "IllegalArgumentException");
    }

    /** 组 5：Optional —— orElse vs orElseGet 的惰性差异 */
    private static void g5() {
        System.out.println("\n【组 5】Optional / 惰性兜底");
        check("G5-1 maxOrEmpty", StreamUtil.maxOrEmpty(Arrays.asList(1, 5, 3)), Optional.of(5));
        check("G5-2 maxOrEmpty 空列表", StreamUtil.maxOrEmpty(new ArrayList<Integer>()), Optional.empty());
        check("G5-3 maxOrEmpty null 抛 IAE", exceptionOf(() -> StreamUtil.maxOrEmpty(null)), "IllegalArgumentException");
        check("G5-4 maxOrEmpty 单个 0（边界 0）", StreamUtil.maxOrEmpty(Arrays.asList(0)), Optional.of(0));
        check("G5-5 defaultIfNull null", StreamUtil.defaultIfNull(null, "fallback"), "fallback");
        check("G5-6 defaultIfNull 有值", StreamUtil.defaultIfNull("real", "fallback"), "real");
        AtomicInteger c = new AtomicInteger(0);
        check("G5-7 lazyFallback 有值不触发兜底", StreamUtil.lazyFallback("real", c), "real");
        check("G5-8 计数器未增（orElseGet 惰性）", c.get(), 0);
        check("G5-9 lazyFallback 空值触发兜底", StreamUtil.lazyFallback(null, c), "computed");
        check("G5-10 计数器只增 1", c.get(), 1);
    }

    /** 组 6：Lambda / 函数式接口 / 方法引用 / 变量捕获 */
    private static void g6() {
        System.out.println("\n【组 6】Lambda / 方法引用 / 变量捕获");
        check("G6-1 longerThan(3) 对 abcd", safeTest(LambdaLab.longerThan(3), "abcd"), true);
        check("G6-2 longerThan(3) 对 abc（边界）", safeTest(LambdaLab.longerThan(3), "abc"), false);
        check("G6-3 longerThan(0) 对空串（边界 0）", safeTest(LambdaLab.longerThan(0), ""), false);
        check("G6-4 lengthThenAlpha 排序", safeSort(LambdaLab.lengthThenAlpha(),
                new ArrayList<String>(Arrays.asList("bbb", "a", "cc", "aa"))),
                Arrays.asList("a", "aa", "cc", "bbb"));
        check("G6-5 lengthThenAlpha 同长按字母", safeSort(LambdaLab.lengthThenAlpha(),
                new ArrayList<String>(Arrays.asList("ba", "ab"))), Arrays.asList("ab", "ba"));
        check("G6-6 mapWithMethodRef 去空格", LambdaLab.mapWithMethodRef(Arrays.asList(" a ", " b ")), Arrays.asList("a", "b"));
        check("G6-7 mapWithMethodRef 空", LambdaLab.mapWithMethodRef(new ArrayList<String>()), new ArrayList<String>());
        check("G6-8 mapWithMethodRef null 抛 IAE", exceptionOf(() -> LambdaLab.mapWithMethodRef(null)), "IllegalArgumentException");
        Function<String, String> upper = s -> s.toUpperCase();
        List<String> src = new ArrayList<String>(Arrays.asList("a", "b"));
        check("G6-9 applyFunction 转大写", LambdaLab.applyFunction(src, upper), Arrays.asList("A", "B"));
        check("G6-10 applyFunction 空", LambdaLab.applyFunction(new ArrayList<String>(), upper), new ArrayList<String>());
        check("G6-11 applyFunction null 源抛 IAE", exceptionOf(() -> LambdaLab.applyFunction(null, upper)), "IllegalArgumentException");
        check("G6-12 applyFunction null 函数抛 IAE", exceptionOf(() -> LambdaLab.applyFunction(src, null)), "IllegalArgumentException");
        check("G6-13 applyFunction 不改源集合", src, Arrays.asList("a", "b"));
    }
}
