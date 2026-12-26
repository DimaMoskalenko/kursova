package com.sumdu.hr.io;

import com.sumdu.hr.model.Department;
import com.sumdu.hr.model.Employee;

import java.util.ArrayList;
import java.util.List;

public class JsonBundle {
    private List<Department> departments = new ArrayList<>();
    private List<Employee> employees = new ArrayList<>();

    public List<Department> getDepartments() { return departments; }
    public void setDepartments(List<Department> departments) { this.departments = departments; }

    public List<Employee> getEmployees() { return employees; }
    public void setEmployees(List<Employee> employees) { this.employees = employees; }
}
