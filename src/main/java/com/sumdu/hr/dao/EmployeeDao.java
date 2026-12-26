package com.sumdu.hr.dao;

import com.sumdu.hr.config.DbConfig;
import com.sumdu.hr.model.Employee;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmployeeDao {
    private final DbConfig dbConfig;

    public EmployeeDao(DbConfig dbConfig) {
        this.dbConfig = dbConfig;
    }

    public List<Employee> findFiltered(String positionQuery, Integer departmentId, boolean ascendingByHireDate)
            throws SQLException {
        String orderDir = ascendingByHireDate ? "ASC" : "DESC";
        String sql = """
                SELECT e.id, e.full_name, e.position, e.hire_date, e.salary,
                       e.department_id, d.name AS department_name
                FROM employees e
                JOIN departments d ON d.id = e.department_id
                WHERE (? = '' OR e.position ILIKE ? ESCAPE '\\')
                  AND (? IS NULL OR e.department_id = ?)
                ORDER BY e.hire_date %s, e.id ASC
                """.formatted(orderDir);

        String trimmed = positionQuery == null ? "" : positionQuery.trim();
        String escapedLike = "%" + escapeLike(trimmed) + "%";

        List<Employee> list = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trimmed);
            ps.setString(2, escapedLike);
            if (departmentId == null) {
                ps.setNull(3, Types.INTEGER);
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(3, departmentId);
                ps.setInt(4, departmentId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(Employee emp) throws SQLException {
        String sql = """
                INSERT INTO employees (full_name, position, hire_date, salary, department_id)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getFullName());
            ps.setString(2, emp.getPosition());
            ps.setDate(3, Date.valueOf(emp.getHireDate()));
            ps.setBigDecimal(4, emp.getSalary());
            ps.setInt(5, emp.getDepartmentId());
            ps.executeUpdate();
        }
    }

    public void update(Employee emp) throws SQLException {
        String sql = """
                UPDATE employees
                SET full_name = ?, position = ?, hire_date = ?, salary = ?, department_id = ?
                WHERE id = ?
                """;
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getFullName());
            ps.setString(2, emp.getPosition());
            ps.setDate(3, Date.valueOf(emp.getHireDate()));
            ps.setBigDecimal(4, emp.getSalary());
            ps.setInt(5, emp.getDepartmentId());
            ps.setInt(6, emp.getId());
            ps.executeUpdate();
        }
    }

    public void deleteById(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int raiseSalaryByCutoffDate(LocalDate cutoffDate, double percent) throws SQLException {
        String sql = """
                UPDATE employees
                SET salary = ROUND(salary * (1 + ? / 100.0), 2)
                WHERE hire_date <= ?
                """;
        try (Connection conn = dbConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, percent);
                ps.setDate(2, Date.valueOf(cutoffDate));
                int updated = ps.executeUpdate();
                conn.commit();
                return updated;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Optional<Employee> findLongestTenureByDepartment(int departmentId) throws SQLException {
        String sql = """
                SELECT e.id, e.full_name, e.position, e.hire_date, e.salary,
                       e.department_id, d.name AS department_name
                FROM employees e
                JOIN departments d ON d.id = e.department_id
                WHERE e.department_id = ?
                ORDER BY e.hire_date ASC, e.id ASC
                LIMIT 1
                """;
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("position"),
                rs.getDate("hire_date").toLocalDate(),
                rs.getBigDecimal("salary"),
                rs.getInt("department_id"),
                rs.getString("department_name")
        );
    }

    private String escapeLike(String s) {
        return s.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
