import src.day10.JucLab;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class EdgeTest3 {
    static boolean findAndInterruptBlockedAcquire(Thread caller) {
        for (int i = 0; i < 20000; i++) {
            Map<Thread, StackTraceElement[]> all = Thread.getAllStackTraces();
            for (Map.Entry<Thread, StackTraceElement[]> entry : all.entrySet()) {
                Thread t = entry.getKey();
                if (t == null || t == Thread.currentThread() || t == caller) continue;
                boolean inSemaphoreAcquire = false;
                boolean inJucLab = false;
                for (StackTraceElement e : entry.getValue()) {
                    String cn = e.getClassName();
                    String mn = e.getMethodName();
                    if (cn.equals("java.util.concurrent.Semaphore") && mn.equals("acquire")) {
                        inSemaphoreAcquire = true;
                    }
                    if (cn.startsWith("src.day10.JucLab")) {
                        inJucLab = true;
                    }
                }
                if (inSemaphoreAcquire && inJucLab) {
                    t.interrupt();
                    return true;
                }
            }
            Thread.yield();
        }
        return false;
    }

    static int trial() throws Exception {
        final AtomicInteger result = new AtomicInteger(-1);
        Thread caller = new Thread(() -> result.set(JucLab.semaphoreLimit(1, 2)));
        caller.start();
        boolean interrupted = findAndInterruptBlockedAcquire(caller);
        caller.join(5000);
        return interrupted ? result.get() : -1;
    }

    public static void main(String[] args) throws Exception {
        int interruptedTrials = 0;
        int badPeaks = 0;
        for (int r = 0; r < 20; r++) {
            int peak = trial();
            if (peak >= 0) {
                interruptedTrials++;
                if (peak > 1) badPeaks++;
            }
        }
        System.out.println("interruptedTrials=" + interruptedTrials + " badPeaks(>1)=" + badPeaks);
        System.out.println("===== " + (interruptedTrials > 0 && badPeaks == 0 ? "通过 1 / 失败 0" : "通过 0 / 失败 1") + " =====");
    }
}
