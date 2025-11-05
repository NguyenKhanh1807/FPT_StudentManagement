package org.app;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class StudentRepository {
    private final Map<String, Student> byId = new ConcurrentHashMap<>();

    public boolean existsId(String id) {
        return id != null && byId.containsKey(id.trim());
    }

    public synchronized Student insert(Student s) {
        if (s == null || s.getId() == null || s.getId().isBlank())
            throw new IllegalArgumentException("ID không được trống");
        if (existsId(s.getId()))
            throw new IllegalArgumentException("ID đã tồn tại");
        validateYear(s.getYearOfBirth());
        byId.put(s.getId().trim(), s);
        return s;
    }

    public synchronized Optional<Student> update(String id, String newName, Integer newYear) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID không hợp lệ");
        Student s = byId.get(id.trim());
        if (s == null) return Optional.empty();
        if (newName != null && !newName.isBlank()) s.setName(newName.trim());
        if (newYear != null) { validateYear(newYear); s.setYearOfBirth(newYear); }
        return Optional.of(s);
    }

    public Optional<Student> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(byId.get(id.trim()));
    }

    private void validateYear(int y) {
        if (y < 1900 || y > 2100) throw new IllegalArgumentException("Năm sinh không hợp lệ");
    }
}