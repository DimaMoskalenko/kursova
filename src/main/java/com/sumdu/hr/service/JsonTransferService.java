package com.sumdu.hr.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sumdu.hr.dao.DepartmentDao;
import com.sumdu.hr.dao.EmployeeDao;
import com.sumdu.hr.io.JsonBundle;
import com.sumdu.hr.model.Department;
import com.sumdu.hr.model.Employee;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonTransferService {
    private final DepartmentDao departmentDao;
    private final EmployeeDao employeeDao;
    private final ObjectMapper mapper;

    public JsonTransferService(DepartmentDao departmentDao, EmployeeDao employeeDao) {
        this.departmentDao = departmentDao;
        this.employeeDao = employeeDao;
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void exportToJson(Path targetFile) throws SQLException, IOException {
        JsonBundle bundle = new JsonBundle();
        bundle.setDepartments(departmentDao.findAll());
        bundle.setEmployees(employeeDao.findFiltered("", null, true));
        mapper.writeValue(targetFile.toFile(), bundle);
    }

    public int importFromJson(Path sourceFile) throws SQLException, IOException {
        JsonBundle bundle = mapper.readValue(sourceFile.toFile(), JsonBundle.class);
        if (bundle == null) {
            throw new IllegalArgumentException("JSON-файл порожній або пошкоджений.");
        }

        List<Department> departments = bundle.getDepartments();
        Map<Integer, Integer> oldToNewDeptId = new HashMap<>();

        for (Department d : departments) {
            if (d.getName() == null || d.getName().isBlank()) continue;
            int newId = departmentDao.insertOrGetId(d);
            oldToNewDeptId.put(d.getId(), newId);
        }

        List<Department> currentDepts = departmentDao.findAll();
        int fallbackDeptId = currentDepts.isEmpty() ? 0 : currentDepts.get(0).getId();

        int importedEmployees = 0;
        for (Employee e : bundle.getEmployees()) {
            if (e.getFullName() == null || e.getFullName().isBlank()) continue;
            int targetDeptId = oldToNewDeptId.getOrDefault(e.getDepartmentId(), fallbackDeptId);
            if (targetDeptId == 0) continue;

            Employee copy = new Employee(
                    0,
                    e.getFullName().trim(),
                    e.getPosition() == null ? "Не вказано" : e.getPosition().trim(),
                    e.getHireDate(),
                    e.getSalary(),
                    targetDeptId,
                    null
            );
            employeeDao.insert(copy);
            importedEmployees++;
        }
        return importedEmployees;
    }
}
