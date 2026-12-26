package com.sumdu.hr.dao;

import com.sumdu.hr.config.DbConfig;
import com.sumdu.hr.model.Department;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDao {
    private final DbConfig dbConfig;

    public DepartmentDao(DbConfig dbConfig) {
        this.dbConfig = dbConfig;
    }

    public List<Department> findAll() throws SQLException {
        String sql = "SELECT id, name, description FROM departments ORDER BY name ASC";
        List<Department> list = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Department(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description")
                ));
            }
        }
        return list;
    }

    public int insertOrGetId(Department dept) throws SQLException {
        String selectSql = "SELECT id FROM departments WHERE name = ?";
        String insertSql = "INSERT INTO departments (name, description) VALUES (?, ?) RETURNING id";

        try (Connection conn = dbConfig.getConnection()) {
            try (PreparedStatement sel = conn.prepareStatement(selectSql)) {
                sel.setString(1, dept.getName());
                try (ResultSet rs = sel.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id");
                    }
                }
            }
            try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                ins.setString(1, dept.getName());
                ins.setString(2, dept.getDescription());
                try (ResultSet rs = ins.executeQuery()) {
                    rs.next();
                    return rs.getInt("id");
                }
            }
        }
    }
}
