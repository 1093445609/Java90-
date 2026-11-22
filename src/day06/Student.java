package src.day06;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 学生数据类 —— 这个文件由导师提供完整实现，你不用改它。
 *
 * 故意用 LinkedHashMap 存成绩：按录入顺序遍历，输出/分组时顺序稳定，
 * 不会像 HashMap 那样每次跑出来的顺序都可能不一样（这会让测试结果飘）。
 */
public class Student {
    /****/
    private final String id;
    private final String name;
    /** 科目 → 分数。一个学生同一科目只会有一条成绩（重复录入覆盖） */
    private final Map<String, Integer> scores = new LinkedHashMap<>();

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** 直接返回内部 Map —— 本练习图省事，真实项目应返回只读副本 */
    public Map<String, Integer> getScores() {
        return scores;
    }

    /** 记一科成绩，同科目重复调用就是覆盖 */
    public void putScore(String subject, int score) {
        scores.put(subject, score);
    }

    /** 总分：所有科目分数相加；一科都没有返回 0 */
    public int total() {
        int sum = 0;
        for (int v : scores.values()) {
            sum += v;
        }
        return sum;
    }

    @Override
    public String toString() {
        return id + "(" + name + ")";
    }

    public int average() {
        return total() / scores.size();
    }

    public double totalScore() {
        return scores.values().stream().mapToInt(v -> v).sum();
    }
}
