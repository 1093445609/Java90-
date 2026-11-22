package src.day06;

import java.util.*;

/**
 * ============================================================
 *  GenericUtil —— 泛型方法与集合工具类的坑（你要写的文件 1）
 * ============================================================
 * 5 个方法，签名一个字都不能改（ScoreTest 按这个签名调）。
 * 规格见 TASK.md 第 3.1 节。骨架里所有方法都返回 null / -1，
 * 先让 ScoreTest 能编译，跑一次会看到组 1 和组 6 全红。
 *
 * 提醒：本文件里禁止直接 return 常量蒙混（导师会读源码）。
 *       max 必须在方法内真的遍历比较，asListAddTrap 必须真的调 add 然后 catch。
 */
public class GenericUtil {

    /**
     * 返回 list 中最大的元素（按自然顺序）。
     * 注意：有了上界 &lt;T extends Comparable&lt;T&gt;&gt; 才能调 compareTo。
     *
     */
    public static <T extends Comparable<T>> T max(List<T> list) {
        // TODO 1：判 null / 判空 → 抛 IllegalArgumentException
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("list is empty");
        }
        // TODO 2：用 list.get(0) 当初值，遍历剩余元素 compareTo 比较，
        //         > 0 才替换（注意是 > 0，不是 >= 0，想想为什么）

        return list.stream().max(T::compareTo).get();
    }

    /**
     * 反转 Map：原来的 value 变成 key，相同 value 的 key 收进同一个 List。
     * 例：{a=1, b=2, c=1}  →  {1=[a, c], 2=[b]}
     *
     * 要求：① key 列表按原 Map 的遍历顺序（用 Map 自己的顺序即可）
     *      ② 返回的 Map 里不允许有空 List（没有就是没这个 key）
     *      ③ src 为 null → IllegalArgumentException；空 Map → 返回空 Map
     */
    public static <K, V> Map<V, List<K>> invert(Map<K, V> src) {
        // TODO：遍历 src.entrySet()，用 get-or-create 的写法往 Map<V, List<K>> 里塞
        //       提示：putIfAbsent 之后的返回值是「现在的值」，可以省一次 get
        if (src == null) {
            throw new IllegalArgumentException("src 不能为 null");
        }

        Map<V, List<K>> result = new LinkedHashMap<>();

        for (Map.Entry<K, V> entry : src.entrySet()) {
            V value = entry.getValue();
            K key = entry.getKey();

            // get-or-create：如果 value 还没出现过，就新建一个 ArrayList
            result.putIfAbsent(value, new ArrayList<>());

            // putIfAbsent 返回的是「当前已有的值」，所以直接拿回来用即可
            result.get(value).add(key);
        }

        return result;
    }

    /**
     * 演示 Arrays.asList 的定长坑：
     * 对 Arrays.asList("a","b") 调用 add("c")，把抛出的异常类名（简单类名）返回。
     * 例：返回 "UnsupportedOperationException"
     *
     * 必须真的调 add 并 catch（用 try-catch 返回 e.getClass().getSimpleName()）。
     */
    public static String asListAddTrap() {
        // TODO
        try {
            List<String> list = Arrays.asList("a", "b");
            list.add("c");
        } catch (UnsupportedOperationException e) {
            return e.getClass().getSimpleName();
        }
        return null; // 正常情况下不会走到这里
    }

    /**
     * 演示 Arrays.asList 对基本类型数组的坑：
     * 把 Arrays.asList(new int[]{1,2,3}) 的 size() 返回。
     * 真实答案是 1（整条 int[] 被当成一个元素），不是 3。
     *
     * 必须真的写这行代码算出来，不许直接 return 1。
     */
    public static int asListPrimitiveSize() {
        // TODO
        int[] arr = {1, 2, 3};
        List<int[]> list = Arrays.asList(arr);
        return list.size();
    }

    /**
     * 返回 src 的「排序后的副本」，原 src 不许被改动。
     *        src 为 null → IllegalArgumentException；空 / 单元素正常返回。
     * 要求：用 Collections.sort 或 List.sort 排，不要手动写冒泡。
     */
    public static List<String> sortedCopy(List<String> src) {
        // TODO：先复制一份（new ArrayList<>(src)），再排序，返回副本
        if (src == null) {
            throw new IllegalArgumentException("src 不能为 null");
        }

        List<String> copy = new ArrayList<>(src);
        Collections.sort(copy);
        return copy;
    }
}
