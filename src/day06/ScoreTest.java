package src.day06;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ============================================================
 *  Day 6 验收测试：学生成绩管理 + 泛型 + 集合工具类（56 条断言）
 * ============================================================
 * 运行方式（在 java_test 目录下）：
 *     javac -encoding UTF-8 src/day06/*.java
 *     java -cp . src.day06.ScoreTest
 * 交卷标准：最后一行输出 ===== 通过 56 / 失败 0 =====
 *
 * 本文件由导师提供，不许修改（md5 校验，改断言 = 作弊）。
 * 你要写的两个文件：
 *   ScoreManager.java  —— 8 个方法，组 2—5、7 全指着它
 *   GenericUtil.java   —— 5 个泛型/工具方法，组 1、6 指着它
 * 规格细节看 TASK.md 第 3 步。
 */
public class ScoreTest {

    private static int pass = 0;
    private static int fail = 0;

    // ==================== 断言工具 ====================

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    private static void checkNum(String caseName, double actual, double expect) {
        boolean ok = Math.abs(actual - expect) < 1e-6;
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    interface Action { void run() throws Exception; }

    /** 返回抛出的异常简单类名；没抛则返回 "没抛异常" */
    private static String exceptionOf(Action a) {
        try { a.run(); return "没抛异常"; }
        catch (Exception e) { return e.getClass().getSimpleName(); }
    }

    /** 返回异常消息；没抛则返回 "没抛异常" */
    private static String messageOf(Action a) {
        try { a.run(); return "没抛异常"; }
        catch (Exception e) { return String.valueOf(e.getMessage()); }
    }

    /** 防 NPE：学员返回 null 时也算 ❌，而不是让测试崩掉 */
    private static int sizeOf(List<?> l)  { return l == null ? -1 : l.size(); }
    private static int sizeOf(Map<?, ?> m) { return m == null ? -1 : m.size(); }
    private static Object mapGet(Map<?, ?> m, Object k) { return m == null ? "map为null" : m.get(k); }
    private static String idOf(Student s) { return s == null ? "null" : s.getId(); }

    private static String ids(List<Student> list) {
        if (list == null) return "null";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(idOf(list.get(i)));
        }
        return sb.append(']').toString();
    }

    /** 防 NPE + 越界：取第 i 个学生的字段，取不到就返回提示串 */
    private static String idAt(List<Student> list, int i) {
        return (list == null || list.size() <= i) ? "null或越界" : idOf(list.get(i));
    }

    private static String nameAt(List<Student> list, int i) {
        return (list == null || list.size() <= i || list.get(i) == null)
                ? "null或越界" : list.get(i).getName();
    }

    private static Object totalAt(List<Student> list, int i) {
        return (list == null || list.size() <= i || list.get(i) == null)
                ? "null或越界" : (Object) list.get(i).total();
    }

    // ==================== 测试数据 ====================

    /** 3 人只录数学：S01=90  S02=70  S03=60（数学平均 220/3） */
    private static ScoreManager basic() {
        ScoreManager m = new ScoreManager();
        m.addStudent("S01", "张三");
        m.addStudent("S02", "李四");
        m.addStudent("S03", "王五");
        m.addScore("S01", "数学", 90);
        m.addScore("S02", "数学", 70);
        m.addScore("S03", "数学", 60);
        return m;
    }

    /**
     * 5 人真实分布：
     *   S01 170 分 / 平均 85.0 良好      S02 170 分 / 平均 85.0 良好（与 S01 同分）
     *   S03 190 分 / 平均 95.0 优秀      S04  50 分 / 平均 50.0 不及格
     *   S05  60 分 / 平均 60.0 及格（刚好 60，不算不及格）
     */
    private static ScoreManager full() {
        ScoreManager m = new ScoreManager();
        m.addStudent("S01", "张三");
        m.addStudent("S02", "李四");
        m.addStudent("S03", "王五");
        m.addStudent("S04", "赵六");
        m.addStudent("S05", "钱七");
        m.addScore("S01", "数学", 90);
        m.addScore("S01", "语文", 80);
        m.addScore("S02", "数学", 85);
        m.addScore("S02", "语文", 85);
        m.addScore("S03", "数学", 100);
        m.addScore("S03", "语文", 90);
        m.addScore("S04", "数学", 50);
        m.addScore("S05", "数学", 60);
        return m;
    }

    // ==================== 主流程 ====================

    public static void main(String[] args) throws IllegalAccessException {

        // ---------- 组 1：泛型方法 ----------
        System.out.println("===== 组 1：泛型方法（上界 + 反转 Map）=====");
        check("max([3,1,4,1,5]) = 5",
                GenericUtil.max(Arrays.asList(3, 1, 4, 1, 5)), 5);
        check("max([\"b\",\"a\",\"c\"]) = \"c\"",
                GenericUtil.max(Arrays.asList("b", "a", "c")), "c");
        check("max 单元素 = 该元素",
                GenericUtil.max(Arrays.asList(42)), 42);
        check("max 空列表抛 IllegalArgumentException",
                exceptionOf(() -> GenericUtil.<Integer>max(new ArrayList<Integer>())),
                "IllegalArgumentException");
        check("max 传 null 抛 IllegalArgumentException",
                exceptionOf(() -> GenericUtil.<Integer>max(null)),
                "IllegalArgumentException");

        Map<String, Integer> src = new LinkedHashMap<>();
        src.put("a", 1);
        src.put("b", 2);
        src.put("c", 1);
        Map<Integer, List<String>> inverted = GenericUtil.invert(src);
        check("invert 后 key 只有 2 个（1 和 2）", sizeOf(inverted), 2);
        check("invert {a=1,b=2,c=1} 的 1 → [a, c]",
                mapGet(inverted, 1), Arrays.asList("a", "c"));
        check("invert {a=1,b=2,c=1} 的 2 → [b]",
                mapGet(inverted, 2), Arrays.asList("b"));
        check("invert 空 Map → size 0",
                sizeOf(GenericUtil.invert(new LinkedHashMap<String, Integer>())), 0);

        // ---------- 组 2：录入与校验 ----------
        System.out.println("\n===== 组 2：录入与校验（异常是主角）=====");
        check("建 3 个学生后 size = 3", basic().size(), 3);
        check("重复学号 → IllegalArgumentException",
                exceptionOf(() -> basic().addStudent("S01", "另一个人")), "IllegalArgumentException");
        check("重复学号的异常消息含这个 id",
                messageOf(() -> basic().addStudent("S01", "另一个人")).contains("S01"), true);
        check("id 为 null → IllegalArgumentException",
                exceptionOf(() -> new ScoreManager().addStudent(null, "张三")), "IllegalArgumentException");
        check("id 为空白 \"  \" → IllegalArgumentException",
                exceptionOf(() -> new ScoreManager().addStudent("  ", "张三")), "IllegalArgumentException");
        check("name 为 null → IllegalArgumentException",
                exceptionOf(() -> new ScoreManager().addStudent("S09", null)), "IllegalArgumentException");
        check("给不存在的学生录分 → NoSuchElementException",
                exceptionOf(() -> basic().addScore("S99", "数学", 80)), "NoSuchElementException");
        check("分数 -1 → IllegalArgumentException",
                exceptionOf(() -> basic().addScore("S01", "数学", -1)), "IllegalArgumentException");
        check("分数 101 → IllegalArgumentException",
                exceptionOf(() -> basic().addScore("S01", "数学", 101)), "IllegalArgumentException");
        check("分数 0 合法（边界）",
                exceptionOf(() -> basic().addScore("S01", "体育", 0)), "没抛异常");
        check("分数 100 合法（边界）",
                exceptionOf(() -> basic().addScore("S01", "体育", 100)), "没抛异常");

        // ---------- 组 3：平均分 ----------
        System.out.println("\n===== 组 3：平均分 =====");
        checkNum("S01 只有数学 90 → 平均 90.0", basic().average("S01"), 90.0);
        checkNum("S02 只有数学 70 → 平均 70.0", basic().average("S02"), 70.0);

        ScoreManager over = new ScoreManager();
        over.addStudent("A1", "覆盖测试");
        over.addScore("A1", "数学", 90);
        over.addScore("A1", "数学", 100);          // 同科重复录入 = 覆盖
        checkNum("同科重复录入是覆盖不是累加 → 平均 100.0", over.average("A1"), 100.0);

        checkNum("3 人数学平均 220/3", basic().subjectAverage("数学"), 220.0 / 3);

        ScoreManager noScore = new ScoreManager();
        noScore.addStudent("B1", "没成绩的人");
        check("没有成绩的学生求平均 → IllegalStateException",
                exceptionOf(() -> noScore.average("B1")), "IllegalStateException");
        check("不存在的学生求平均 → NoSuchElementException",
                exceptionOf(() -> basic().average("S99")), "NoSuchElementException");
        check("没人选的科目求平均 → IllegalStateException",
                exceptionOf(() -> basic().subjectAverage("语文")), "IllegalStateException");

        // ---------- 组 4：排行 ----------
        System.out.println("\n===== 组 4：排行（排序 + 同分处理 + 边界）=====");
        check("topStudents(2) 返回 2 人", sizeOf(full().topStudents(2)), 2);
        check("第 1 名是总分最高的 S03", idAt(full().topStudents(2), 0), "S03");
        check("第 2 名：S01 与 S02 同分，id 小的在前", idAt(full().topStudents(2), 1), "S01");
        check("topStudents(3) 顺序 = [S03, S01, S02]", ids(full().topStudents(3)), "[S03, S01, S02]");
        check("topStudents(0) → 空列表（不是 null）", sizeOf(full().topStudents(0)), 0);
        check("topStudents(-1) → 空列表", sizeOf(full().topStudents(-1)), 0);
        check("topStudents(100) 超过人数 → 返回全部 5 人", sizeOf(full().topStudents(100)), 5);

        check("不及格名单只有 S04（S05 平均刚好 60 算及格）",
                full().failedStudents(), Arrays.asList("S04"));
        check("没有人不及格 → 空列表", sizeOf(new ScoreManager().failedStudents()), 0);

        ScoreManager two = new ScoreManager();
        two.addStudent("S09", "后加的");
        two.addStudent("S08", "先不及格");
        two.addScore("S09", "数学", 30);
        two.addScore("S08", "数学", 40);
        check("不及格名单按 id 升序 = [S08, S09]",
                two.failedStudents(), Arrays.asList("S08", "S09"));

        // ---------- 组 5：分档 ----------
        System.out.println("\n===== 组 5：按平均分分档 =====");
        check("5 人分档 → 4 个档都有", sizeOf(full().groupByLevel()), 4);
        check("优秀 = [S03]", mapGet(full().groupByLevel(), "优秀"), Arrays.asList("S03"));
        check("良好 = [S01, S02]（同档按 id 升序）",
                mapGet(full().groupByLevel(), "良好"), Arrays.asList("S01", "S02"));
        check("及格 = [S05]", mapGet(full().groupByLevel(), "及格"), Arrays.asList("S05"));
        check("不及格 = [S04]", mapGet(full().groupByLevel(), "不及格"), Arrays.asList("S04"));

        ScoreManager onlyTop = new ScoreManager();
        onlyTop.addStudent("T1", "学霸");
        onlyTop.addScore("T1", "数学", 95);
        check("只有优秀 → Map 里只有 1 个 key", sizeOf(onlyTop.groupByLevel()), 1);
        check("只有优秀 → 没有「良好」这个 key", mapGet(onlyTop.groupByLevel(), "良好"), null);

        ScoreManager edge = new ScoreManager();
        edge.addStudent("E1", "89.5");
        edge.addScore("E1", "数学", 89);
        edge.addScore("E1", "语文", 90);            // 平均 89.5
        check("平均 89.5 算良好而不是优秀",
                mapGet(edge.groupByLevel(), "良好"), Arrays.asList("E1"));

        ScoreManager edge2 = new ScoreManager();
        edge2.addStudent("E2", "59.5");
        edge2.addScore("E2", "数学", 59);
        edge2.addScore("E2", "语文", 60);           // 平均 59.5
        check("平均 59.5 算不及格",
                mapGet(edge2.groupByLevel(), "不及格"), Arrays.asList("E2"));

        // ---------- 组 6：集合工具类的坑 ----------
        System.out.println("\n===== 组 6：Arrays / Collections 的坑 =====");
        check("Arrays.asList 调 add 抛 UnsupportedOperationException",
                GenericUtil.asListAddTrap(), "UnsupportedOperationException");
        check("Arrays.asList(new int[]{1,2,3}) 的 size 是 1 不是 3",
                GenericUtil.asListPrimitiveSize(), 1);

        List<String> names = new ArrayList<>(Arrays.asList("b", "a", "c"));
        check("sortedCopy 排好序 = [a, b, c]", GenericUtil.sortedCopy(names), Arrays.asList("a", "b", "c"));
        check("sortedCopy 不改动原 list（仍是 [b, a, c]）", names, Arrays.asList("b", "a", "c"));
        check("sortedCopy 空列表安全", sizeOf(GenericUtil.sortedCopy(new ArrayList<String>())), 0);
        check("sortedCopy 重复元素稳定 = [alice, bob, bob]",
                GenericUtil.sortedCopy(new ArrayList<>(Arrays.asList("bob", "alice", "bob"))),
                Arrays.asList("alice", "bob", "bob"));
        check("sortedCopy 传 null 抛 IllegalArgumentException",
                exceptionOf(() -> GenericUtil.sortedCopy(null)), "IllegalArgumentException");

        // ---------- 组 7：综合场景 ----------
        System.out.println("\n===== 组 7：综合（把前面拼起来用）=====");
        ScoreManager m = full();
        check("综合：5 个学生", m.size(), 5);
        checkNum("综合：S03 两科平均 95.0", m.average("S03"), 95.0);
        checkNum("综合：语文平均 (80+85+90)/3", m.subjectAverage("语文"), 255.0 / 3);
        check("综合：第一名是王五", nameAt(full().topStudents(1), 0), "王五");
        check("综合：S03 总分 190", totalAt(full().topStudents(1), 0), 190);

        // ---------- 汇总 ----------
        System.out.println();
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
        if (fail > 0) {
            System.out.println("还有 ❌，按组往下修：一组一组变绿，别一次全改。");
        } else {
            System.out.println("全绿！把上面这一行发给我，再交 TASK.md 清单里剩下的项。");
        }
    }
}
