package src.day08;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * ============================================================
 *  StreamUtil：Day 8 主实现文件（12 个方法）
 * ============================================================
 *  骨架由导师预建：package / 类 / 方法签名 / 占位 return 都写好了，
 *  可编译可运行。你只把每个方法体里那行占位 return 换成真实现。
 *
 *  ⚠️ 签名一个字都不能改，改了 LambdaStreamTest 编译不过。
 *  ⚠️ 所有 return null / 0 / "" 都是占位，不是答案，必须全部替换。
 *
 * 规格见 02-每日代码实战/D008-Lambda与Stream实战/TASK.md 第 3 步。
 */
public class StreamUtil {

    public static List<String> namesOfAdults(List<Person> people) {
        if (people == null) {
            throw new IllegalArgumentException();
        }
        // 过滤年龄>=18的成年人，提取姓名，保持原顺序
        return people.stream()
                .filter(p -> p.getAge() >= 18)
                .map(Person::getName)
                .collect(Collectors.toList());
    }

    public static List<String> distinctSorted(List<String> src) {
        if (src == null) {
            throw new IllegalArgumentException();
        }
        // 去重后按自然顺序排序，返回新列表不修改原集合
        return src.stream()
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public static String joinNames(List<Person> people) {
        if (people == null) {
            throw new IllegalArgumentException();
        }
        // 提取所有人名，用", "拼接，空列表返回空字符串
        return people.stream()
                .map(Person::getName)
                .collect(Collectors.joining(", "));
    }

    public static long countFailed(List<Integer> scores) {
        if (scores == null) {
            throw new IllegalArgumentException();
        }
        // 统计严格小于60分的数量，0分算不及格
        return scores.stream()
                .filter(s -> s < 60)
                .count();
    }

    public static int sumPositive(List<Integer> nums) {
        if (nums == null) {
            throw new IllegalArgumentException();
        }
        // 只累加大于0的数字，负数和0跳过
        return nums.stream()
                .filter(n -> n > 0)
                .mapToInt(Integer::intValue)
                .sum();
    }

    public static int reduceSum(List<Integer> nums) {
        if (nums == null) {
            throw new IllegalArgumentException();
        }
        // 使用reduce，以0为初始值求和，空列表直接返回0
        return nums.stream()
                .reduce(0, Integer::sum);
    }

    public static List<Integer> topN(List<Integer> nums, int n) {
        if (nums == null) {
            throw new IllegalArgumentException();
        }
        // n<=0时直接返回空列表，避免limit负数的异常
        if (n <= 0) {
            return new ArrayList<>();
        }
        // 倒序排序后取前n个，原集合不被修改
        return nums.stream()
                .sorted(Comparator.reverseOrder())
                .limit(n)
                .collect(Collectors.toList());
    }

    public static Map<String, List<Person>> groupByCity(List<Person> people) {
        if (people == null) {
            throw new IllegalArgumentException();
        }
        // 按城市字段分组，空列表返回空Map
        return people.stream()
                .collect(Collectors.groupingBy(Person::getCity));
    }

    public static Optional<Person> findFirstByCity(List<Person> people, String city) {
        if (people == null) {
            throw new IllegalArgumentException();
        }
        // 用Objects.equals安全比较城市名，找到第一个匹配的就返回
        return people.stream()
                .filter(p -> Objects.equals(p.getCity(), city))
                .findFirst();
    }

    public static Optional<Integer> maxOrEmpty(List<Integer> nums) {
        if (nums == null) {
            throw new IllegalArgumentException();
        }
        // 取流中的最大值，空列表返回Optional.empty()
        return nums.stream()
                .max(Integer::compareTo);
    }

    public static String defaultIfNull(String input, String fallback) {
        // 用Optional包装，null时返回兜底值，非null直接返回原值
        return Optional.ofNullable(input).orElse(fallback);
    }

    public static String lazyFallback(String input, AtomicInteger counter) {
        // 使用orElseGet实现惰性执行，只有input为null时才执行计数器递增逻辑
        return Optional.ofNullable(input).orElseGet(() -> {
            counter.incrementAndGet();
            return "computed";
        });
    }
}
