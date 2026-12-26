package com.sumdu.hr.service;

import com.sumdu.hr.dao.DepartmentDao;
import com.sumdu.hr.dao.EmployeeDao;
import com.sumdu.hr.model.Department;
import com.sumdu.hr.model.Employee;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

public class HrService {
    private final DepartmentDao departmentDao;
    private final EmployeeDao employeeDao;

    public HrService(DepartmentDao departmentDao, EmployeeDao employeeDao) {
        this.departmentDao = departmentDao;
        this.employeeDao = employeeDao;
    }

    public List<Department> getDepartments() throws SQLException {
        return departmentDao.findAll();
    }

    public List<Employee> searchEmployees(String position, Integer departmentId, boolean ascByDate) throws SQLException {
        return employeeDao.findFiltered(position, departmentId, ascByDate);
    }

    public void validateEmployee(String fullName, String position, LocalDate hireDate, BigDecimal salary, Department dept) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("ПІБ працівника не може бути порожнім.");
        }
        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("Посада не може бути порожньою.");
        }
        if (hireDate == null || hireDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Дата прийняття на роботу має бути коректною (не в майбутньому).");
        }
        if (salary == null || salary.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Заробітна плата має бути більшою за 0.");
        }
        if (dept == null) {
            throw new IllegalArgumentException("Оберіть підрозділ.");
        }
    }

    public void addEmployee(Employee emp) throws SQLException {
        employeeDao.insert(emp);
    }

    public void updateEmployee(Employee emp) throws SQLException {
        employeeDao.update(emp);
    }

    public void deleteEmployee(int id) throws SQLException {
        employeeDao.deleteById(id);
    }

    public int raiseSalaryByTenureYears(int minYears, double percent) throws SQLException {
        if (minYears < 0) {
            throw new IllegalArgumentException("Стаж не може бути від'ємним.");
        }
        if (percent <= 0 || percent > 500) {
            throw new IllegalArgumentException("Відсоток підвищення має бути в межах (0; 500].");
        }
        LocalDate cutoff = LocalDate.now().minusYears(minYears);
        return employeeDao.raiseSalaryByCutoffDate(cutoff, percent);
    }

    public Optional<Employee> findLongestTenureEmployee(int departmentId) throws SQLException {
        return employeeDao.findLongestTenureByDepartment(departmentId);
    }

    public static String formatTenure(LocalDate hireDate) {
        Period p = Period.between(hireDate, LocalDate.now());
        return p.getYears() + " р. " + p.getMonths() + " міс.";
    }
}
