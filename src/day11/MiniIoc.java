package src.day11;

import java.lang.annotation.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

/**
 * ============================================================
 *  MiniIoc：Day 11 手写迷你 IOC 容器（骨架，由导师预建）
 * ============================================================
 *  你只填下面标了 TODO 的方法体，不要改注解定义、不要改方法签名、
 *  不要改 BeanLab.java 与 IocTest.java。
 *
 *  目标：用纯 JDK8 反射 + 自定义注解，复刻 Spring IOC 的最小闭环：
 *      注册 BeanDefinition → 按名字/类型取 Bean → 依赖注入 → 生命周期 → 销毁。
 *
 *  【你可以自由增删私有字段和私有方法】，public 方法签名一律不许动。
 *  建议先读 02-每日代码实战/D011-手写迷你IOC容器/TASK.md 第 3 步规格表。
 *
 *  推荐先跑一次空壳看满屏 ❌（那就是任务清单），再逐组实现变绿。
 * ============================================================
 */
public class MiniIoc {

    // ============ 自定义注解（已写好，不许改） ============

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface Component { String value() default ""; }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Autowired { }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface Scope { String value() default "singleton"; }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Init { }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Destroy { }

    // BeanDefinition: name -> Class
    private final Map<String, Class<?>> definitions = new LinkedHashMap<>();
    // Singleton Cache: name -> Instance
    private final Map<String, Object> singletons = new HashMap<>();
    // Creating Set: to detect circular dependencies
    private final Set<String> creating = new HashSet<>();
    // Init Order: record the order of bean creation (initialization)
    private final List<String> initOrderList = new ArrayList<>();

    private int instanceCount = 0;
    private int destroyedCount = 0;
    private boolean destroyed = false;
    /** 循环依赖专用异常（已写好，不许改） */
    public static class CyclicDependencyException extends RuntimeException {
        public CyclicDependencyException(String msg) { super(msg); }
    }

    // ============ 内部状态（TODO 自行补全，下面两行只是占位示例） ============

    // TODO 至少要有：Map<String,Class<?>> definitions（BeanDefinition 表）
    //                Map<String,Object> singletons（单例缓存 / 一级缓存）
    //                List<String> initOrder（真实创建顺序，供断言采集）
    //                Set<String> creating（正在创建的 beanName，用于检测循环依赖）
    //                int instanceCount / destroyedCount / boolean destroyed

    // ============================================================
    //  以下 13 个 public 方法 = 你要实现的全部内容
    //  每个方法体目前都是「可编译空壳」，全部换成真实实现即可
    // ============================================================

    /**
     * 【静态方法】Java Beans 的 decapitalize 命名规则。
     * 规格：
     *   - name == null → IllegalArgumentException
     *   - name 长度为 0 → 原样返回 ""
     *   - 前两个字符都是大写（如 "URLParser"）→ 原样返回（这是 JDK Introspector 的规则）
     *   - 其余 → 首字母转小写（"UserService" → "userService"）
     */
    public static String decapitalize(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Name cannot be null");
        }
        if (name.isEmpty()) {
            return "";
        }
        // If the first two characters are both uppercase, leave it as is (e.g., URLParser)
        if (name.length() > 1 && Character.isUpperCase(name.charAt(0)) && Character.isUpperCase(name.charAt(1))) {
            return name;
        }
        // Otherwise, lowercase the first character
        char[] chars = name.toCharArray();
        chars[0] = Character.toLowerCase(chars[0]);
        return new String(chars);
    }

    /**
     * 按类型注册：从 @Component 取 beanName。
     * 规格：
     *   - type == null → IllegalArgumentException
     *   - 类上没有 @Component → IllegalArgumentException
     *   - @Component.value() 非空 → 用它当 beanName
     *   - @Component.value() 为空 → 用 decapitalize(type.getSimpleName())
     *   - 最终委托给 register(String, Class)
     */
    public void register(Class<?> type) {
        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }
        Component component = type.getAnnotation(Component.class);
        if (component == null) {
            throw new IllegalArgumentException("Class must have @Component annotation: " + type.getName());
        }
        String name = component.value();
        if (name == null || name.trim().isEmpty()) {
            name = decapitalize(type.getSimpleName());
        }
        register(name, type);
    }

    /**
     * 按名字注册（真正落 BeanDefinition 的地方）。
     * 规格：
     *   - name == null 或 trim 后为空 → IllegalArgumentException
     *   - type == null → IllegalArgumentException
     *   - 类上没有 @Component → IllegalArgumentException
     *   - @Scope 值不是 "singleton"/"prototype" → IllegalArgumentException
     *   - 同名重复注册 → IllegalArgumentException
     *   - 合法 → 存入 definitions（注意用 LinkedHashMap 保持注册顺序）
     */
    public void register(String name, Class<?> type) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Bean name cannot be null or empty");
        }
        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }

        Component component = type.getAnnotation(Component.class);
        if (component == null) {
            throw new IllegalArgumentException("Class must have @Component annotation: " + type.getName());
        }

        // Check Scope validity
        Scope scope = type.getAnnotation(Scope.class);
        if (scope != null) {
            String scopeValue = scope.value();
            if (!"singleton".equals(scopeValue) && !"prototype".equals(scopeValue)) {
                throw new IllegalArgumentException("Invalid scope: " + scopeValue);
            }
        }

        // Check duplicate registration
        if (definitions.containsKey(name)) {
            throw new IllegalArgumentException("Bean name already exists: " + name);
        }

        definitions.put(name, type);
    }

    /** 已注册的 BeanDefinition 数量 */
    public int definitionCount() {
        return definitions.size();
    }

    /** 是否存在该 beanName（name 为 null 时返回 false，不抛异常） */
    public boolean contains(String name) {
        if (name == null) return false;
        return definitions.containsKey(name);
    }

    /**
     * 反查某个 Class 对应的 beanName（真实采集，不许硬编码）。
     * 规格：type == null → null；遍历 definitions 找到 value.equals(type) 就返回 key；找不到 → null。
     */
    public String beanNameOf(Class<?> type) {
        if (type == null) return null;
        for (Map.Entry<String, Class<?>> entry : definitions.entrySet()) {
            if (entry.getValue().equals(type)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * 该 beanName 是否单例。
     * 规格：未注册 → IllegalArgumentException；没标 @Scope 或 @Scope("singleton") → true；
     *       @Scope("prototype") → false。
     */
    public boolean isSingleton(String name) {
        if (!contains(name)) {
            throw new IllegalArgumentException("Bean not found: " + name);
        }
        Class<?> type = definitions.get(name);
        Scope scope = type.getAnnotation(Scope.class);
        if (scope == null) {
            return true; // Default is singleton
        }
        return "singleton".equals(scope.value());
    }

    /**
     * 按类型取 Bean。
     * 规格：
     *   - type == null → IllegalArgumentException
     *   - 遍历 definitions，收集所有 type.isAssignableFrom(定义类) 的 beanName
     *   - 候选 != 1 个 → IllegalArgumentException（0 个是「未注册类型」，>1 个是「多候选」）
     *   - 唯一 → 走创建流程并 type.cast 返回
     */
    public <T> T getBean(Class<T> type) {
        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }

        List<String> candidates = new ArrayList<>();
        for (Map.Entry<String, Class<?>> entry : definitions.entrySet()) {
            if (type.isAssignableFrom(entry.getValue())) {
                candidates.add(entry.getKey());
            }
        }

        if (candidates.isEmpty()) {
            throw new IllegalArgumentException("No bean found for type: " + type.getName());
        }
        if (candidates.size() > 1) {
            throw new IllegalArgumentException("Multiple beans found for type: " + type.getName() + ": " + candidates);
        }

        String beanName = candidates.get(0);
        return getBean(beanName, type);
    }

    /**
     * 按名字 + 类型取 Bean。
     * 规格：
     *   - name == null/trim 空 → IllegalArgumentException
     *   - type == null → IllegalArgumentException
     *   - 名字未注册 → IllegalArgumentException
     *   - type.isAssignableFrom(定义类) 为 false → IllegalArgumentException（类型不匹配）
     *   - 合法 → 走创建流程并 type.cast 返回
     */
    public <T> T getBean(String name, Class<T> type) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Bean name cannot be null or empty");
        }
        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }

        if (!contains(name)) {
            throw new IllegalArgumentException("Bean not found: " + name);
        }

        Class<?> definedType = definitions.get(name);
        if (!type.isAssignableFrom(definedType)) {
            throw new IllegalArgumentException("Bean name '" + name + "' is not assignable to type: " + type.getName());
        }

        // Delegate to internal create/get logic
        Object bean = doGetBean(name);
        return type.cast(bean);
    }

    /** 累计创建过的实例数（含 prototype 与 destroy 后重建的，只增不减） */
    public int instanceCount() {
        return instanceCount;
    }

    /** 返回真实创建顺序的副本（不许返回内部引用，也不许返回 null） */
    public List<String> initOrder() {
        return new ArrayList<>(initOrderList);
    }

    /** 累计执行过 @Destroy 方法的 bean 数 */
    public int destroyedCount() {
        return destroyedCount;
    }

    /**
     * 销毁容器。
     * 规格：
     *   - 重复调用直接返回（不重复执行 @Destroy、不重复计数）
     *   - 遍历单例缓存，对每个 bean 找无参且标了 @Destroy 的方法，
     *     setAccessible(true) 后 invoke，每成功一个 destroyedCount++
     *   - 清空单例缓存（之后 getBean 单例要能重新创建，@Init 重新调用）
     *   - 反射失败 → IllegalStateException（不要吞异常）
     */
    public void destroy() {
        if (destroyed) {
            return;
        }
        destroyed = true;

        // Iterate over a copy of keys to avoid concurrent modification if we were removing,
        // but here we just clear at the end.
        for (Object bean : singletons.values()) {
            boolean b = invokeDestroyMethod(bean);
            if (b){
               destroyedCount++;
            }
        }

        // Clear singletons so they can be recreated if needed (though typically container is dead)
        // The spec says: "Clear singleton cache (afterwards getBean singleton should be able to recreate, @Init re-called)"
        // And "instanceCount cumulative does not reset"
        singletons.clear();
    }

    // ============================================================
    //  以下私有方法由你自己设计（骨架不预建，避免限制思路）
    //  建议：Object create(String name, Class<?> type) 负责单例缓存 /
    //        循环依赖检测 / 实例化 / 字段注入 / @Init / 记录 initOrder
    //        Object resolveDependency(Class<?> depType, String fieldName)
    //        负责 byType 找候选，多候选时按「字段名 == beanName」消歧
    //  红线：循环依赖用 creating 集合检测，抛 CyclicDependencyException；
    //        检测集合必须在 finally 里清理，异常后容器仍可用。
    // ============================================================
    /**
     * Internal method to get or create a bean by name.
     */
    private Object doGetBean(String name) {
        // 1. Check singleton cache
        if (singletons.containsKey(name)) {
            return singletons.get(name);
        }

        // 2. Check for circular dependency
        if (creating.contains(name)) {
            throw new CyclicDependencyException("Circular dependency detected for bean: " + name);
        }

        Class<?> type = definitions.get(name);
        if (type == null) {
            throw new IllegalArgumentException("Bean definition not found: " + name);
        }

        // 3. Mark as creating
        creating.add(name);

        try {
            Object bean;
            // 4. Instantiate
            try {
                bean = type.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new IllegalStateException("Failed to instantiate bean: " + name, e);
            }

            instanceCount++;

            // 5. Populate fields (Dependency Injection)
            populateFields(bean, type);

            // 6. Initialize (@Init)
            invokeInitMethod(bean, type);

            // 7. Record init order
            initOrderList.add(name);

            // 8. Cache if singleton
            if (isSingleton(name)) {
                singletons.put(name, bean);
            }

            return bean;

        } finally {
            // 9. Remove from creating set (CRITICAL for exception recovery)
            creating.remove(name);
        }
    }

    private void populateFields(Object bean, Class<?> type) {
        Field[] fields = type.getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(Autowired.class)) {
                field.setAccessible(true);
                Class<?> fieldType = field.getType();
                String fieldName = field.getName();

                // Resolve dependency
                Object depBean = resolveDependency(fieldType, fieldName);

                try {
                    field.set(bean, depBean);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Failed to inject field: " + field.getName(), e);
                }
            }
        }
    }

    private Object resolveDependency(Class<?> depType, String fieldName) {
        // Find all candidates by type
        List<String> candidates = new ArrayList<>();
        for (Map.Entry<String, Class<?>> entry : definitions.entrySet()) {
            if (depType.isAssignableFrom(entry.getValue())) {
                candidates.add(entry.getKey());
            }
        }

        if (candidates.isEmpty()) {
            throw new IllegalArgumentException("No bean found for dependency type: " + depType.getName());
        }

        // Disambiguation
        if (candidates.size() == 1) {
            return doGetBean(candidates.get(0));
        } else {
            // Multiple candidates: try to match by field name
            for (String candidateName : candidates) {
                if (candidateName.equals(fieldName)) {
                    return doGetBean(candidateName);
                }
            }
            // If no name match, throw exception (simplified logic compared to Spring's @Primary/@Qualifier)
            // Note: The test G4-02 expects field name disambiguation to work.
            // If still multiple, we could check for @Primary but spec doesn't mention it explicitly for implementation,
            // just says "how we do it". Based on G4-02, field name matching is the key.
            throw new IllegalArgumentException("Multiple beans found for type: " + depType.getName() +
                    ". Candidates: " + candidates + ". No match for field name: " + fieldName);
        }
    }

    private void invokeInitMethod(Object bean, Class<?> type) {
        Method[] methods = type.getDeclaredMethods();
        for (Method method : methods) {
            if (method.isAnnotationPresent(Init.class)) {
                method.setAccessible(true);
                try {
                    method.invoke(bean);
                } catch (Exception e) {
                    throw new IllegalStateException("Failed to invoke @Init method: " + method.getName(), e);
                }
            }
        }
    }

    private boolean invokeDestroyMethod(Object bean) {
        Class<?> type = bean.getClass();
        Method[] methods = type.getDeclaredMethods();

        boolean invoked = false;

        for (Method method : methods) {
            // 只处理无参方法
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            if (!method.isAnnotationPresent(Destroy.class)) {
                continue;
            }

            method.setAccessible(true);
            try {
                method.invoke(bean);
                invoked = true;
            } catch (Exception e) {
                throw new IllegalStateException(
                        "Failed to invoke @Destroy method: " + method.getName(), e);
            }
        }

        return invoked;
    }

}
