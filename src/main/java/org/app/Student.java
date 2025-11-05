package org.app;

import java.util.Objects;

public class Student {
    private String id;
    private String name;
    private int yearOfBirth;
    private String major;

    public Student() {}
    public Student(String id, String name, int yearOfBirth, String major) {
        this.id = id == null ? null : id.trim();
        this.name = name == null ? null : name.trim();
        this.yearOfBirth = yearOfBirth;
        this.major = major == null ? null : major.trim();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id == null ? null : id.trim(); }
    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? null : name.trim(); }
    public int getYearOfBirth() { return yearOfBirth; }
    public void setYearOfBirth(int yearOfBirth) { this.yearOfBirth = yearOfBirth; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major == null ? null : major.trim(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student s)) return false;
        return Objects.equals(id, s.id);
    }
    @Override
    public int hashCode() { return Objects.hash(id); }
}