package src.day06;

import java.util.*;

/**
 * ============================================================
 *  Demo06：Day 6 业务用例（2 条）+ 业务 3 问
 * ============================================================
 *  骨架由导师预建（check / 汇总行已写好），你只做两件事：
 *    1. 在 main 里按 TODO 注释补 2 条用例的代码
 *    2. 在下面的【答】后面填业务 3 问
 *  运行 Demo06，交卷标准：===== 通过 2 / 失败 0 =====
 *
 * ------------------------------------------------------------
 * 业务 3 问（各写 2—3 行，不会写「不会」）：
 *
 * ① 批量导入 1000 条学生数据，导到第 500 条发现学号重复。应该整批回滚，
 *    还是跳过这条继续导入？说出你的判断和理由。
 * 【答】跳过继续导入， 非系统性异常不抛出回滚因为一笔数据而回滚整批，结果返回一个提示就行了
 *
 * ② 存学生名单，用 List<Student> 还是 Map<String, Student>？分别说出好处和代价。
 * 【答】
 * List<Student>
 * 好处
 * 保持插入顺序，适合按名单顺序展示、导出、遍历。
 * 允许重复学生对象，语义上更像“名单”。
 * 内存开销相对小，ArrayList 底层是数组，空间利用率更高。
 * 代价
 * 如果按学号查找学生，通常需要遍历，时间复杂度接近 O(n)。
 * 在中间位置频繁插入、删除时，ArrayList 需要移动后续元素，效率较低。
 * Map<String, Student>
 * 好处
 * 以学号为 key，根据学号查询、修改、删除学生信息很快，平均时间复杂度为 O(1)。
 * 天然保证学号唯一，不容易出现重复 key。
 * 代价
 * 不保证插入顺序，不能直接按名单顺序遍历（除非用 LinkedHashMap）。
 * 内存开销更大，因为要额外存储键值对关系。
 * 如果业务经常需要“按姓名查找”或“按成绩排序”，Map 并不方便
 *
 * ③ groupByLevel() 里的 Map 如果改用 HashMap，跑起来会有什么现象？为什么必须用有序的 Map？
 * 【答】会无序 按照key的顺序排列而不是插入顺序  使用有序的map更适合按照顺序排列，符合查看 按照优秀，良好，及格，不及格查看成绩单
 * ------------------------------------------------------------
 */
public class Demo06 {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String caseName, Object actual, Object expect) {
        boolean ok = (expect == null) ? (actual == null) : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "✅ " : "❌ ") + caseName
                + "    实际=" + actual + "  期望=" + expect);
    }

    public static void main(String[] args) {

        // ========== 用例 ①：批量导入，重复学号要跳过而不是整批崩 ==========
        // 背景：名单里有 4 条数据，其中 "S02" 和第一条重复。
        //       逐条 addStudent，用 try-catch 抓住 IllegalArgumentException 记为「跳过」，
        //       其他异常不许吞（让它抛出去）。
        // 断言：成功导入 3 条（ok == 3），跳过 1 条（skip == 1），最终 size == 3。
        //
        // 提示：写成
        //   int ok = 0, skip = 0;
        //   String[][] rows = { ... };
        //   for (String[] row : rows) { try { m.addStudent(row[0], row[1]); ok++; }
        //                               catch (IllegalArgumentException e) { skip++; } }
        //
        // TODO 在这里写用例 ①
        int ok = 0, skip = 0;
        ScoreManager m = new ScoreManager();
        // 准备测试数据：4条记录，其中 "S02" 出现了两次
        String[][] rows = {
                {"S01", "张三"},
                {"S02", "李四"},
                {"S02", "王五"}, // 重复学号，预期会被跳过
                {"S03", "赵六"}
        };

        for (String[] row : rows) {
            try {
                m.addStudent(row[0], row[1]);
                ok++;
            } catch (IllegalArgumentException e) {
                // 捕获重复学号抛出的异常，记为跳过，不中断循环
                skip++;
            }
        }
        check("用例①-成功导入数量", ok, 3);
        check("用例①-跳过数量", skip, 1);
        check("用例①-最终集合大小", m.getStudentCount(), 3);
        // ========== 用例 ②：导出不及格名单 ==========
        // 背景：4 个学生 —— A(90) B(55) C(60) D(30)，都只录数学一科。
        // 断言：failedStudents() 等于 [B, D]（B 55 分不及格、C 60 分及格算通过，边界别错）。
        //
        // TODO 在这里写用例 ②

        // 录入4个学生及其数学成绩
        m = new ScoreManager();
        m.addStudent("A","张三");
        m.addStudent("B","李四");
        m.addStudent("C","王五");
        m.addStudent("D","马六");

       m.addScore("A","数学",90);
        m.addScore("B","数学",55);
        m.addScore("C","数学",60);
        m.addScore("D","数学",30);

        // 获取不及格名单（预期：55分的B和30分的D，60分及格）
        List<String> failedList = m.failedStudents();
        check("用例②-不及格名单", failedList, Arrays.asList("B", "D"));


        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
        if (pass == 0) {
            System.out.println("还是空壳——两条用例都还没写。写完再交。");
        } else if (fail > 0) {
            System.out.println("还有 ❌，先修完再交卷。");
        } else {
            System.out.println("全绿，可以交卷。记得把这一行发给我。");
        }
    }


}
