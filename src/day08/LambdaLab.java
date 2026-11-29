package src.day08;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * ============================================================
 *  LambdaLab：Day 8 函数式接口 / 方法引用 / 变量捕获（4 个方法）
 * ============================================================
 *  骨架由导师预建，可编译可运行。下面每个 return 都是占位实现，
 *  跑测试会 ❌，全部要换成你自己写的 lambda。
 *
 *  ⚠️ 签名一个字都不能改。规格见 D008/TASK.md 第 3 步。
 */
public class LambdaLab {

    public static Predicate<String> longerThan(int n) {
        // 捕获局部变量n，实现字符串长度大于n的判断
        final int capN = n;
        return s -> s.length() > capN;
    }

    public static Comparator<String> lengthThenAlpha() {
        // 先按字符串长度升序，长度相同再按自然字典序升序
        return Comparator.comparingInt(String::length)
                .thenComparing(String::compareTo);
    }

    public static List<String> mapWithMethodRef(List<String> src) {
        // 空校验，为null时抛出IllegalArgumentException
        if (src == null) {
            throw new IllegalArgumentException();
        }
        // 使用方法引用调用String.trim()，生成新的处理后列表
        return src.stream()
                .map(String::trim)
                .collect(Collectors.toList());
    }

    public static List<String> applyFunction(List<String> src, Function<String, String> f) {
        // 双重空校验，源列表和函数任意一个为null都抛异常
        if (src == null || f == null) {
            throw new IllegalArgumentException();
        }
        // 使用传入的Function逐个转换元素，不修改原列表
        return src.stream()
                .map(f)
                .collect(Collectors.toList());
    }
}
