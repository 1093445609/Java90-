package src.day12;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * MiniAop：Day12 手写 JDK 动态代理与拦截器链（骨架）
 *
 * 你只实现标了 TODO 的逻辑。public API 已冻结，不许改签名。
 * 当前空壳只会返回默认值，保证测试能完整跑完；它不是参考实现。
 *
 * 必读规格：02-每日代码实战/D012-SpringAOP与动态代理/TASK.md
 */
public class MiniAop {

    public interface MethodInterceptor {
        Object invoke(MethodInvocation invocation) throws Throwable;
    }

    public static final class MethodInvocation {
        private final Method method;
        private final Object[] arguments;
        private final Object target;
        private final List<MethodInterceptor> interceptors;
        private final int index;
        private boolean proceeded;

        private MethodInvocation(Method method, Object[] arguments, Object target,
                                 List<MethodInterceptor> interceptors, int index) {
            this.method = method;
            this.arguments = arguments == null ? new Object[0] : arguments.clone();
            this.target = target;
            this.interceptors = interceptors;
            this.index = index;
        }

        public Method getMethod() {
            // TODO 返回当前调用的接口方法
            return method;
        }

        public Object[] getArguments() {
            // TODO 返回实参数组副本；无参方法返回长度 0 的数组
            return arguments.clone();
        }

        public Object getTarget() {
            // TODO 返回真实目标对象
            return target;
        }

        public Object proceed() throws Throwable {
            // TODO 1. proceed 只能调用一次，重复调用抛 IllegalStateException
            // TODO 2. 若还有下一个拦截器，调用它并传入 index + 1 的新 MethodInvocation
            // TODO 3. 否则反射调用 target；解包 InvocationTargetException
            // TODO 4. IllegalAccessException 包装为 IllegalStateException 并保留 cause
            return skeletonDefaultValue(method == null ? null : method.getReturnType());
        }

        private static Object skeletonDefaultValue(Class<?> type) {
            if (type == null || type == void.class) {
                return null;
            }
            if (type == boolean.class) {
                return false;
            }
            if (type == char.class) {
                return '\0';
            }
            if (type == byte.class) {
                return (byte) 0;
            }
            if (type == short.class) {
                return (short) 0;
            }
            if (type == int.class) {
                return 0;
            }
            if (type == long.class) {
                return 0L;
            }
            if (type == float.class) {
                return 0F;
            }
            if (type == double.class) {
                return 0D;
            }
            return null;
        }
    }

    public static <T> T proxy(Class<T> interfaceType, T target,
                              List<MethodInterceptor> interceptors) {
        // TODO 1. 按规格校验六个非法条件，全部抛 IllegalArgumentException
        // TODO 2. 复制拦截器列表，外部后续修改不能影响代理
        // TODO 3. 用 Proxy.newProxyInstance 创建代理
        // TODO 4. Object 的 toString/hashCode/equals 走专门逻辑，不进业务链
        // TODO 5. 普通方法创建 MethodInvocation(index=0) 并 proceed
        if (interfaceType == null || !interfaceType.isInterface()) {
            return null;
        }
        Object proxy = Proxy.newProxyInstance(
                interfaceType.getClassLoader(),
                new Class<?>[]{interfaceType},
                (p, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        if ("toString".equals(method.getName())) {
                            return "MiniAopSkeleton";
                        }
                        if ("hashCode".equals(method.getName())) {
                            return 0;
                        }
                        if ("equals".equals(method.getName())) {
                            return false;
                        }
                    }
                    return new MethodInvocation(
                            method, args, target,
                            interceptors == null ? new ArrayList<>() : interceptors,
                            0).proceed();
                });
        return interfaceType.cast(proxy);
    }
}
