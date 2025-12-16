package com.student.dao;

import com.student.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StudentDAO {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/student_management?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Ngao:8751";

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found", e);
        }
    }

    // ---------- CRUD ----------
    public List<Student> getAllStudents() {
        return getStudentsFiltered(null, null, "id", "desc", 0, 0);
    }

    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (student_code, full_name, email, major) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentCode());
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getMajor());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // duplicate student_code -> SQLIntegrityConstraintViolationException (MySQL)
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET full_name = ?, email = ?, major = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getFullName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getMajor());
            ps.setInt(4, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------- Homework: Search (Ex5) ----------
    // Search across student_code, full_name, email with LIKE, PreparedStatement, ordered by id desc.
    public List<Student> searchStudents(String keyword) {
        return getStudentsFiltered(keyword, null, "id", "desc", 0, 0);
    }

    // ---------- Homework: Sorting & Filtering (Ex7) ----------
    public List<Student> getStudentsSorted(String sortBy, String order) {
        return getStudentsFiltered(null, null, sortBy, order, 0, 0);
    }

    public List<Student> getStudentsByMajor(String major) {
        return getStudentsFiltered(null, major, "id", "desc", 0, 0);
    }

    // ---------- Homework: Pagination (Ex8) ----------
    public int getTotalStudents(String keyword, String major) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM students WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (student_code LIKE ? OR full_name LIKE ? OR email LIKE ?)");
            String p = "%" + keyword.trim() + "%";
            params.add(p); params.add(p); params.add(p);
        }
        if (major != null && !major.trim().isEmpty()) {
            sql.append(" AND major = ?");
            params.add(major.trim());
        }

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Combined method (recommended): keyword + major + sortBy + order + pagination
     * offset=0, limit=0 => no pagination
     */
    public List<Student> getStudentsFiltered(String keyword, String major, String sortBy, String order, int offset, int limit) {
        String safeSortBy = validateSortBy(sortBy);
        String safeOrder = validateOrder(order);

        StringBuilder sql = new StringBuilder("SELECT * FROM students WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (student_code LIKE ? OR full_name LIKE ? OR email LIKE ?)");
            String p = "%" + keyword.trim() + "%";
            params.add(p); params.add(p); params.add(p);
        }

        if (major != null && !major.trim().isEmpty()) {
            sql.append(" AND major = ?");
            params.add(major.trim());
        }

        sql.append(" ORDER BY ").append(safeSortBy).append(" ").append(safeOrder);

        if (limit > 0) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(limit);
            params.add(offset);
        }

        List<Student> students = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            bindParams(ps, params);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    // ---------- Helpers ----------
    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentCode(rs.getString("student_code"));
        s.setFullName(rs.getString("full_name"));
        s.setEmail(rs.getString("email"));
        s.setMajor(rs.getString("major"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }

    private void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object v = params.get(i);
            int idx = i + 1;
            if (v instanceof Integer) ps.setInt(idx, (Integer) v);
            else ps.setString(idx, String.valueOf(v));
        }
    }

    private String validateSortBy(String sortBy) {
        Set<String> valid = new HashSet<>(Arrays.asList("id", "student_code", "full_name", "email", "major", "created_at"));
        if (sortBy == null) return "id";
        String s = sortBy.trim().toLowerCase();
        return valid.contains(s) ? s : "id";
    }

    private String validateOrder(String order) {
        if (order != null && "desc".equalsIgnoreCase(order.trim())) return "DESC";
        return "ASC";
    }

    public int getTotalStudents() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
