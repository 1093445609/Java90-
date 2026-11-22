package src.day06;

import java.util.*;
import java.util.stream.Collectors;

public class ScoreManager {

    /** 按录入顺序保存学生，保证遍历顺序稳定  key:学号 value：学生*/
    private final Map<String, Student> students = new LinkedHashMap<>();

    public ScoreManager() {
    }

    @Override
    public String toString() {
        return "ScoreManager{students=" + students.values() + "}";
    }

    /** 录入学生 */
    public void addStudent(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id 不能为空");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name 不能为空");
        }
        if (students.containsKey(id)) {
            throw new IllegalArgumentException("id 已存在: " + id);
        }
        students.put(id, new Student(id, name));
    }

    /** 录成绩：同一学生同一科目重复录入会覆盖 */
    public void addScore(String id, String subject, int score) {
        Student s = students.get(id);
        if (s == null) {
            throw new NoSuchElementException("学生不存在: " + id);
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("分数不合法: " + score);
        }
        s.getScores().put(subject, score);
    }

    /** 某学生的平均分 */
    public double average(String id) {
        Student s = students.get(id);
        if (s == null) {
            throw new NoSuchElementException("学生不存在: " + id);
        }
        if (s.getScores().isEmpty()) {
            throw new IllegalStateException("学生 " + id + " 没有成绩");
        }
        double sum = 0;
        for (int v : s.getScores().values()) sum += v;
        return sum / s.getScores().size();
    }

    /** 某科目的平均分 */
    public double subjectAverage(String subject) {
        double sum = 0;
        int count = 0;
        for (Student s : students.values()) {
            if (s.getScores().containsKey(subject)) {
                sum += s.getScores().get(subject);
                count++;
            }
        }
        if (count == 0) {
            throw new IllegalStateException("没有人选这门课: " + subject);
        }
        return sum / count;
    }

    /** 取前 n 名：总分降序，同分按 id 升序 */
    public List<Student> topStudents(int n) {
        if (n <= 0) return new ArrayList<>();

        List<Student> list = new ArrayList<>(students.values());
        list.sort((a, b) -> {
            int cmp = Double.compare(b.totalScore(), a.totalScore()); // 降序
            if (cmp != 0) return cmp;
            return a.getId().compareTo(b.getId()); // 同分按 id 升序
        });

        return list.subList(0, Math.min(n, list.size()));
    }

    /** 不及格名单：平均分严格小于 60，按 id 升序 */
    public List<String> failedStudents() {
        return students.values().stream()
                .filter(s -> !s.getScores().isEmpty())
                .filter(s -> s.average() < 60)
                .map(s -> s.getId())
                .sorted()
                .collect(Collectors.toList());
    }

    /** 按平均分分档 */
    public Map<String, List<String>> groupByLevel() {
        Map<String, List<String>> map = new LinkedHashMap<>();

        for (Student s : students.values()) {
            if (s.getScores().isEmpty()) continue;
            double avg = s.average();
            String level;
            if (avg >= 90)      level = "优秀";
            else if (avg >= 80) level = "良好";
            else if (avg >= 60) level = "及格";
            else                level = "不及格";

            map.computeIfAbsent(level, k -> new ArrayList<>()).add(s.getId());
        }

        // 每档内部按 id 升序
        map.values().forEach(Collections::sort);
        return map;
    }

    public int size() {
        return students.size();
    }

    public Object getStudentCount() {
        return size();
    }

}