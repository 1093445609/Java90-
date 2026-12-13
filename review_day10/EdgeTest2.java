import src.day10.PoolLab;

public class EdgeTest2 {
    static int pass, fail;
    static void eq(String name, Object actual, Object expect) {
        boolean ok = expect == null ? actual == null : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + " actual=" + actual + " expect=" + expect);
    }
    static String ex(Runnable a) {
        try { a.run(); return "NONE"; } catch (Exception e) { return e.getClass().getSimpleName(); }
    }
    public static void main(String[] args) {
        eq("E17 callerRuns(-1,0) IAE",
            ex(() -> PoolLab.callerRunsPolicy(-1, 0)), "IllegalArgumentException");
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }
}
