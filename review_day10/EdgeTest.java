import src.day10.PoolLab;
import src.day10.JucLab;

public class EdgeTest {
    interface A { void run(); }
    static int pass, fail;
    static void eq(String name, Object actual, Object expect) {
        boolean ok = expect == null ? actual == null : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + " actual=" + actual + " expect=" + expect);
    }
    static String ex(A a) {
        try { a.run(); return "NONE"; } catch (Exception e) { return e.getClass().getSimpleName(); }
    }
    public static void main(String[] args) {
        eq("E01 callerRuns(2,0)", PoolLab.callerRunsPolicy(2, 0), 0);
        eq("E02 callerRuns(0,0)", PoolLab.callerRunsPolicy(0, 0), 0);
        eq("E03 callerRuns(2,1)", PoolLab.callerRunsPolicy(2, 1), 1);
        eq("E04 abort(2,0)", PoolLab.abortPolicy(2, 0), 0);
        eq("E05 abort(0,1)", PoolLab.abortPolicy(0, 1), 0);
        eq("E06 abort(-1,1) IAE", ex(() -> PoolLab.abortPolicy(-1, 1)), "IllegalArgumentException");
        eq("E07 abort(1,-1) IAE", ex(() -> PoolLab.abortPolicy(1, -1)), "IllegalArgumentException");
        eq("E08 fixed(2,-1) IAE", ex(() -> PoolLab.fixedPoolSum(2, -1)), "IllegalArgumentException");
        eq("E09 cached(-1) IAE", ex(() -> PoolLab.cachedPoolSum(-1)), "IllegalArgumentException");
        eq("E10 single(-1) IAE", ex(() -> PoolLab.singlePoolSum(-1)), "IllegalArgumentException");
        eq("E11 getAndInc(5,-1) IAE", ex(() -> JucLab.atomicGetAndIncrement(5, -1)), "IllegalArgumentException");
        eq("E12 semaphore(1,-1) IAE", ex(() -> JucLab.semaphoreLimit(1, -1)), "IllegalArgumentException");
        eq("E13 semaphore(0,0) IAE", ex(() -> JucLab.semaphoreLimit(0, 0)), "IllegalArgumentException");
        eq("E14 poolParams(2,1) IAE", ex(() -> PoolLab.poolParams(2, 1)), "IllegalArgumentException");
        eq("E15 atomicSum(-1,0) IAE", ex(() -> JucLab.atomicSum(-1, 0)), "IllegalArgumentException");
        eq("E16 latchGate(0,0)", JucLab.latchGate(0, 0), 0);
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }
}
