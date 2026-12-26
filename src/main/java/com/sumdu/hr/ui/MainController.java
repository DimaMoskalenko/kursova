package com.sumdu.hr.ui;

import com.sumdu.hr.config.DbConfig;
import com.sumdu.hr.dao.DepartmentDao;
import com.sumdu.hr.dao.EmployeeDao;
import com.sumdu.hr.model.Department;
import com.sumdu.hr.model.Employee;
import com.sumdu.hr.service.HrService;
import com.sumdu.hr.service.JsonTransferService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MainController {
    private final Stage stage;

    private final TextField hostField = new TextField(DbConfig.envOrDefault("DB_HOST", "localhost"));
    private final TextField portField = new TextField(DbConfig.envOrDefault("DB_PORT", "5432"));
    private final TextField dbField = new TextField(DbConfig.envOrDefault("DB_NAME", "hr_coursework"));
    private final TextField userField = new TextField(DbConfig.envOrDefault("DB_USER", "postgres"));
    private final PasswordField passField = new PasswordField();

    private final TextField searchPositionField = new TextField();
    private final ComboBox<Department> filterDeptCombo = new ComboBox<>();
    private final ComboBox<String> sortOrderCombo = new ComboBox<>();

    private final TableView<Employee> table = new TableView<>();

    private final TextField fullNameField = new TextField();
    private final TextField positionField = new TextField();
    private final DatePicker hireDatePicker = new DatePicker(LocalDate.now());
    private final TextField salaryField = new TextField();
    private final ComboBox<Department> formDeptCombo = new ComboBox<>();

    private final TextField minYearsField = new TextField("3");
    private final TextField raisePercentField = new TextField("10");

    private HrService hrService;
    private JsonTransferService jsonService;
    private Integer selectedEmployeeId = null;

    public MainController(Stage stage) {
        this.stage = stage;
    }

    public Parent buildRoot() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        root.setTop(buildTopBar());
        root.setCenter(buildTable());
        root.setRight(buildRightPanel());
        root.setBottom(buildBottomPanel());

        sortOrderCombo.setItems(FXCollections.observableArrayList(
                "Дата прийняття: спочатку давніші (ASC)",
                "Дата прийняття: спочатку новіші (DESC)"
        ));
        sortOrderCombo.getSelectionModel().selectFirst();

        return root;
    }

    private VBox buildTopBar() {
        HBox connBox = new HBox(8,
                new Label("Host:"), hostField,
                new Label("Port:"), portField,
                new Label("DB:"), dbField,
                new Label("User:"), userField,
                new Label("Pass:"), passField
        );
        hostField.setPrefWidth(100);
        portField.setPrefWidth(65);
        dbField.setPrefWidth(110);
        userField.setPrefWidth(95);
        passField.setPrefWidth(100);

        Button connectBtn = new Button("Підключитися");
        connectBtn.setOnAction(e -> connectAndReload());
        connBox.getChildren().add(connectBtn);

        searchPositionField.setPromptText("Пошук за посадою...");
        Button searchBtn = new Button("Застосувати");
        searchBtn.setOnAction(e -> reloadData());

        Button resetBtn = new Button("Скинути");
        resetBtn.setOnAction(e -> {
            searchPositionField.clear();
            filterDeptCombo.setValue(null);
            reloadData();
        });

        HBox filterBox = new HBox(8,
                new Label("Посада:"), searchPositionField,
                new Label("Підрозділ:"), filterDeptCombo,
                new Label("Сортування:"), sortOrderCombo,
                searchBtn, resetBtn
        );

        VBox top = new VBox(8, connBox, filterBox);
        top.setPadding(new Insets(0, 0, 10, 0));
        return top;
    }

    private TableView<Employee> buildTable() {
        TableColumn<Employee, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));

        TableColumn<Employee, String> nameCol = new TableColumn<>("ПІБ");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFullName()));

        TableColumn<Employee, String> posCol = new TableColumn<>("Посада");
        posCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPosition()));

        TableColumn<Employee, LocalDate> dateCol = new TableColumn<>("Дата прийому");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getHireDate()));

        TableColumn<Employee, String> tenureCol = new TableColumn<>("Стаж");
        tenureCol.setCellValueFactory(d -> new SimpleStringProperty(HrService.formatTenure(d.getValue().getHireDate())));

        TableColumn<Employee, BigDecimal> salCol = new TableColumn<>("Зарплата");
        salCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSalary()));

        TableColumn<Employee, String> deptCol = new TableColumn<>("Підрозділ");
        deptCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDepartmentName()));

        table.getColumns().addAll(idCol, nameCol, posCol, dateCol, tenureCol, salCol, deptCol);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, emp) -> {
            if (emp != null) {
                selectedEmployeeId = emp.getId();
                fullNameField.setText(emp.getFullName());
                positionField.setText(emp.getPosition());
                hireDatePicker.setValue(emp.getHireDate());
                salaryField.setText(emp.getSalary().toPlainString());
                selectDepartmentInCombo(formDeptCombo, emp.getDepartmentId());
            }
        });
        return table;
    }

    private VBox buildRightPanel() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(0, 0, 0, 12));
        box.setPrefWidth(300);

        Button addBtn = new Button("Додати");
        addBtn.setOnAction(e -> onAdd());

        Button updateBtn = new Button("Оновити");
        updateBtn.setOnAction(e -> onUpdate());

        Button deleteBtn = new Button("Видалити");
        deleteBtn.setOnAction(e -> onDelete());

        Button clearBtn = new Button("Очистити форму");
        clearBtn.setOnAction(e -> clearForm());

        box.getChildren().addAll(
                new Label("Картка працівника"),
                new Label("ПІБ:"), fullNameField,
                new Label("Посада:"), positionField,
                new Label("Дата прийняття:"), hireDatePicker,
                new Label("Заробітна плата:"), salaryField,
                new Label("Підрозділ:"), formDeptCombo,
                new HBox(6, addBtn, updateBtn, deleteBtn),
                clearBtn
        );
        return box;
    }

    private HBox buildBottomPanel() {
        Button raiseBtn = new Button("Підвищити ЗП");
        raiseBtn.setOnAction(e -> onRaiseSalary());

        Button leaderBtn = new Button("Найбільший стаж у підрозділі");
        leaderBtn.setOnAction(e -> onLongestTenure());

        Button exportBtn = new Button("Експорт JSON");
        exportBtn.setOnAction(e -> onExportJson());

        Button importBtn = new Button("Імпорт JSON");
        importBtn.setOnAction(e -> onImportJson());

        minYearsField.setPrefWidth(55);
        raisePercentField.setPrefWidth(65);

        HBox bar = new HBox(10,
                new Label("Стаж >= (років):"), minYearsField,
                new Label("Підвищення (%):"), raisePercentField,
                raiseBtn,
                new Separator(),
                leaderBtn,
                new Separator(),
                exportBtn, importBtn
        );
        bar.setPadding(new Insets(10, 0, 0, 0));
        return bar;
    }

    private void connectAndReload() {
        DbConfig cfg = new DbConfig(
                hostField.getText(), portField.getText(), dbField.getText(),
                userField.getText(), passField.getText()
        );
        DepartmentDao deptDao = new DepartmentDao(cfg);
        EmployeeDao empDao = new EmployeeDao(cfg);
        this.hrService = new HrService(deptDao, empDao);
        this.jsonService = new JsonTransferService(deptDao, empDao);
        reloadData();
    }

    private void reloadData() {
        if (hrService == null) {
            showError("Спочатку підключіться до бази даних.");
            return;
        }
        try {
            List<Department> depts = hrService.getDepartments();
            Department currentFilter = filterDeptCombo.getValue();
            filterDeptCombo.setItems(FXCollections.observableArrayList(depts));
            filterDeptCombo.setValue(currentFilter);

            Department currentForm = formDeptCombo.getValue();
            formDeptCombo.setItems(FXCollections.observableArrayList(depts));
            if (currentForm == null && !depts.isEmpty()) {
                formDeptCombo.getSelectionModel().selectFirst();
            }

            Integer deptFilterId = filterDeptCombo.getValue() == null ? null : filterDeptCombo.getValue().getId();
            boolean asc = sortOrderCombo.getSelectionModel().getSelectedIndex() != 1;
            List<Employee> employees = hrService.searchEmployees(searchPositionField.getText(), deptFilterId, asc);
            table.setItems(FXCollections.observableArrayList(employees));
        } catch (Exception ex) {
            showError("Помилка роботи з БД: " + ex.getMessage());
        }
    }

    private void onAdd() {
        try {
            Employee emp = readForm(0);
            hrService.addEmployee(emp);
            clearForm();
            reloadData();
            showInfo("Працівника додано.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onUpdate() {
        if (selectedEmployeeId == null) {
            showError("Оберіть запис у таблиці для редагування.");
            return;
        }
        try {
            Employee emp = readForm(selectedEmployeeId);
            hrService.updateEmployee(emp);
            reloadData();
            showInfo("Дані працівника оновлено.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onDelete() {
        if (selectedEmployeeId == null) {
            showError("Оберіть запис у таблиці для видалення.");
            return;
        }
        try {
            hrService.deleteEmployee(selectedEmployeeId);
            clearForm();
            reloadData();
            showInfo("Запис видалено.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onRaiseSalary() {
        if (hrService == null) {
            showError("Спочатку підключіться до бази даних.");
            return;
        }
        try {
            int years = Integer.parseInt(minYearsField.getText().trim());
            double percent = Double.parseDouble(raisePercentField.getText().trim());
            int count = hrService.raiseSalaryByTenureYears(years, percent);
            reloadData();
            showInfo("Оновлено зарплату працівників: " + count);
        } catch (NumberFormatException ex) {
            showError("Некоректні числові параметри стажу або відсотка.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onLongestTenure() {
        Department selected = filterDeptCombo.getValue();
        if (selected == null) {
            showError("Оберіть підрозділ у фільтрі зверху.");
            return;
        }
        try {
            Optional<Employee> leader = hrService.findLongestTenureEmployee(selected.getId());
            if (leader.isEmpty()) {
                showInfo("У вибраному підрозділі немає працівників.");
                return;
            }
            Employee e = leader.get();
            showInfo(String.format(
                    "Найбільший стаж у підрозділі «%s»:\nПІБ: %s\nПосада: %s\nДата прийому: %s (%s)\nЗарплата: %s",
                    selected.getName(), e.getFullName(), e.getPosition(),
                    e.getHireDate(), HrService.formatTenure(e.getHireDate()), e.getSalary()
            ));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onExportJson() {
        if (jsonService == null) {
            showError("Спочатку підключіться до бази даних.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setInitialFileName("hr_export.json");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));
        File file = fc.showSaveDialog(stage);
        if (file == null) return;
        try {
            jsonService.exportToJson(file.toPath());
            showInfo("Експорт виконано: " + file.getName());
        } catch (Exception ex) {
            showError("Помилка експорту: " + ex.getMessage());
        }
    }

    private void onImportJson() {
        if (jsonService == null) {
            showError("Спочатку підключіться до бази даних.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));
        File file = fc.showOpenDialog(stage);
        if (file == null) return;
        try {
            int imported = jsonService.importFromJson(file.toPath());
            reloadData();
            showInfo("Імпортовано працівників: " + imported);
        } catch (Exception ex) {
            showError("Помилка імпорту: " + ex.getMessage());
        }
    }

    private Employee readForm(int id) {
        String name = fullNameField.getText();
        String pos = positionField.getText();
        LocalDate date = hireDatePicker.getValue();
        Department dept = formDeptCombo.getValue();
        BigDecimal salary;
        try {
            salary = new BigDecimal(salaryField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Заробітна плата має бути коректним числом.");
        }
        hrService.validateEmployee(name, pos, date, salary, dept);
        return new Employee(id, name.trim(), pos.trim(), date, salary, dept.getId(), dept.getName());
    }

    private void selectDepartmentInCombo(ComboBox<Department> combo, int deptId) {
        for (Department d : combo.getItems()) {
            if (d.getId() == deptId) {
                combo.setValue(d);
                return;
            }
        }
    }

    private void clearForm() {
        selectedEmployeeId = null;
        fullNameField.clear();
        positionField.clear();
        hireDatePicker.setValue(LocalDate.now());
        salaryField.clear();
        table.getSelectionModel().clearSelection();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText("Помилка");
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText("Інформація");
        alert.showAndWait();
    }
}
