package src.day12;

/**
 * Day12 冻结 API 与测试靶子。
 * 本文件由导师提供，学员不许修改。
 */
public final class AopApi {

    private AopApi() {
    }

    public interface Greeting {
        String greet(String name);

        void ping();

        int divide(int a, int b);
    }

    public interface Failing {
        String explode();
    }

    public static final class GreetingTarget implements Greeting {
        public int greetCalls;
        public int pingCalls;
        public String lastName;

        @Override
        public String greet(String name) {
            greetCalls++;
            lastName = name;
            return "hello:" + name;
        }

        @Override
        public void ping() {
            pingCalls++;
        }

        @Override
        public int divide(int a, int b) {
            return a / b;
        }

        @Override
        public String toString() {
            return "GreetingTarget";
        }
    }

    public static final class FailingTarget implements Failing {
        public final RuntimeException failure =
                new IllegalArgumentException("target-failure");

        @Override
        public String explode() {
            throw failure;
        }
    }
}
