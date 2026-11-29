package src.day08;

/**
 * 数据类：导师给全实现，不需要你改，也不需要交。
 * 只用来给 Stream 当数据源（equals/hashCode 已写好，方便测试比较）。
 */
public class Person {
    private final String name;
    private final int age;
    private final String city;

    public Person(String name, int age, String city) {
        this.name = name;
        this.age = age;
        this.city = city;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getCity() { return city; }

    @Override
    public String toString() {
        return name + "(" + age + "," + city + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person p = (Person) o;
        return age == p.age
                && (name == null ? p.name == null : name.equals(p.name))
                && (city == null ? p.city == null : city.equals(p.city));
    }

    @Override
    public int hashCode() {
        int r = (name == null) ? 0 : name.hashCode();
        r = 31 * r + age;
        r = 31 * r + (city == null ? 0 : city.hashCode());
        return r;
    }
}
