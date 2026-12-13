import src.day11.MiniIoc;
import src.day11.MiniIoc.*;

public class EdgeFinal {
    static int pass, fail;
    static void check(String name, Object actual, Object expect) {
        boolean ok = expect == null ? actual == null : expect.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + " actual=" + actual + " expect=" + expect);
    }
    static String ex(Action a) {
        try { a.run(); return "none"; } catch (Exception e) { return e.getClass().getSimpleName(); }
    }
    interface Action { void run(); }

    @Component
    public static class MultiDestroy {
        int calls;
        @Destroy public void a() { calls++; }
        @Destroy public void b() { calls++; }
        @Destroy public void bad(String x) { throw new RuntimeException("must ignore"); }
    }
    @Component
    public static class NoDestroy { }
    @Component
    public static class BadCtor { public BadCtor(int x) { } }
    @Component
    public static class BadInit { @Init public void init() { throw new RuntimeException("boom"); } }

    public static void main(String[] args) {
        MiniIoc c = new MiniIoc();
        c.register(MultiDestroy.class);
        c.register(NoDestroy.class);
        MultiDestroy bean = c.getBean(MultiDestroy.class);
        c.destroy();
        check("multiple destroy callbacks all run", bean.calls, 2);
        check("destroyedCount counts beans", c.destroyedCount(), 1);
        c.destroy();
        check("destroy idempotent count", c.destroyedCount(), 1);
        check("parameterized destroy ignored", bean.calls, 2);

        MiniIoc bad = new MiniIoc();
        bad.register(BadCtor.class);
        MiniIoc bad2 = new MiniIoc();
        bad2.register(BadCtor.class);
        check("constructor failure ISE real", ex(new Action() { public void run() { bad2.getBean(BadCtor.class); } }), "IllegalStateException");
        MiniIoc bad3 = new MiniIoc();
        bad3.register(BadInit.class);
        check("init failure ISE", ex(new Action() { public void run() { bad3.getBean(BadInit.class); } }), "IllegalStateException");

        check("decapitalize URLParser", MiniIoc.decapitalize("URLParser"), "URLParser");
        check("decapitalize empty", MiniIoc.decapitalize(""), "");
        MiniIoc empty = new MiniIoc();
        check("empty definitionCount", empty.definitionCount(), 0);
        check("empty initOrder", empty.initOrder().toString(), "[]");
        MiniIoc renamed = new MiniIoc();
        renamed.register("renamed", NoDestroy.class);
        check("renamed beanNameOf", renamed.beanNameOf(NoDestroy.class), "renamed");
        check("renamed old absent", renamed.contains("noDestroy"), false);
        check("renamed new present", renamed.contains("renamed"), true);
        System.out.println("===== 通过 " + pass + " / 失败 " + fail + " =====");
    }
}
