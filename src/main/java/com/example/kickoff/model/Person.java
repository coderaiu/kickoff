package com.example.kickoff.model;

public abstract class Person {
    private Integer id;
    private String name;
    private String phone;

    protected Person() {}

    protected Person(Integer id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public abstract String getRoleLabel();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // Equality is based strictly on persisted primary key (id) so two unsaved entities (id == null or <= 0)
    // are never treated as equal in a HashSet or HashMap. Natural ordering via Comparable<Player> sorts by stats/name.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person other = (Person) o;
        return id != null && id > 0 && id.equals(other.id);
    }

    // Constant per concrete class keeps hash buckets stable across pre-insert and post-insert states.
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", name='" + name + "', phone='" + phone + "'}";
    }
}
