
package schoolmanagementapp;


import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SchoolManagementApp extends Application {

    private static final String BG_HEX = "#F3ECFF";
    private static final String PANEL_HEX = "#E7DAFC";
    private static final String CARD_HEX = "#FFFFFF";
    private static final String ACCENT_HEX = "#9D72F0";
    private static final String SOFT_BTN_HEX = "#D6C3F8";
    private static final String TEXT_HEX = "#38245C";
    private static final String MUTED_HEX = "#765CA0";

    private final ObservableList<Student> students = FXCollections.observableArrayList(
        new Student("ST-001", "Bensebaa malika cerine", "MI 2", "cerine@ensta.edu.dz"),
        new Student("ST-002", "Yacine youbi", "MI 2", "yacine@ensta.edu.dz")
    );

    private final ObservableList<Teacher> teachers = FXCollections.observableArrayList(
        new Teacher("TR-001", "Dr. Senhadji", "OOP Java", "senhadji@ensta.edu.dz"),
        new Teacher("TR-002", "Dr. Mansour", "analyse", "mansour@ensta.edu.dz")
    );

    private final ObservableList<GradeRecord> grades = FXCollections.observableArrayList(
        new GradeRecord("ST-001", "Amina Benali", "OOP Java", 16.5),
        new GradeRecord("ST-002", "Yacine youbi", "OOP Java", 14.0)
    );

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("School Management System - Login");
        stage.setScene(buildLoginScene());
        stage.show();
    }

    // Login Interface
    private Scene buildLoginScene() {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(26));
        card.setMaxWidth(360);
        card.setStyle("-fx-background-color: " + CARD_HEX + ";" +"-fx-background-radius: 16;" +"-fx-border-color: " + SOFT_BTN_HEX + ";" +"-fx-border-radius: 16;");
        Label title = new Label("School Management");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_HEX + ";");

        Label subtitle = new Label("Connectez-vous (admin / 1234)");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED_HEX + ";");

        TextField userField = styledTextField("Username");
        userField.setText("admin");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.setText("1234");
        passField.setStyle(inputStyle());

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #B00040; -fx-font-size: 12px;");

        Button loginBtn = accentButton("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> {
            String u = userField.getText().trim();
            String p = passField.getText();
            if (u.equals("admin") && p.equals("1234")) {
                primaryStage.setTitle("School Management System");
                primaryStage.setScene(buildDashboardScene());
                primaryStage.centerOnScreen();
            } else {
                errorLabel.setText("Identifiants incorrects (admin / 1234).");
            }
        });

        card.getChildren().addAll(
            title, subtitle,
            fieldLabel("Username"), userField,
            fieldLabel("Password"), passField,
            errorLabel, loginBtn
        );

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: " + BG_HEX + ";");
        return new Scene(root, 460, 400);
    }

    // Tableau de bord principal 
    private Scene buildDashboardScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(14));
        root.setStyle("-fx-background-color: " + BG_HEX + ";");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 16, 12, 16));
        header.setStyle("-fx-background-color: " + PANEL_HEX + "; -fx-background-radius: 14;");

        Label title = new Label("School Management System");
        title.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_HEX + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = softButton("Logout");
        logoutBtn.setOnAction(e -> {
            primaryStage.setTitle("School Management System - Login");
            primaryStage.setScene(buildLoginScene());
            primaryStage.centerOnScreen();
        });

        header.getChildren().addAll(title, spacer, logoutBtn);
        root.setTop(header);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setPadding(new Insets(10, 0, 0, 0));

        tabs.getTabs().addAll(
            new Tab("Students", buildStudentsPane()),
            new Tab("Teachers", buildTeachersPane()),
            new Tab("Grades", buildGradesPane())
        );

        root.setCenter(tabs);
        return new Scene(root, 920, 580);
    }

    // 2. Student Registration 
    private Pane buildStudentsPane() {
        TextField idField = styledTextField("ID (ex: ST-003)");
        TextField nameField = styledTextField("Full Name");
        TextField groupField = styledTextField("Group (ex: MI 2)");
        TextField emailField = styledTextField("Email");

        TableView<Student> table = new TableView<>(students);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
            textColumn("ID", "id"),
            textColumn("Full Name", "name"),
            textColumn("Group", "group"),
            textColumn("Email", "email")
        );

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, s) -> {
            if (s != null) {
                idField.setText(s.getId());
                nameField.setText(s.getName());
                groupField.setText(s.getGroup());
                emailField.setText(s.getEmail());
            }
        });

        Button addBtn = accentButton("Add");
        addBtn.setOnAction(e -> {
            if (isBlank(idField, nameField, groupField, emailField)) {
                showAlert("Remplis tous les champs de l'étudiant.");
                return;
            }
            students.add(new Student(
                idField.getText().trim(),
                nameField.getText().trim(),
                groupField.getText().trim(),
                emailField.getText().trim()
            ));
            clearFields(idField, nameField, groupField, emailField);
        });

        Button updateBtn = softButton("Update");
        updateBtn.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Sélectionne un étudiant dans le tableau.");
                return;
            }
            selected.setId(idField.getText().trim());
            selected.setName(nameField.getText().trim());
            selected.setGroup(groupField.getText().trim());
            selected.setEmail(emailField.getText().trim());
            table.refresh();
        });

        Button deleteBtn = softButton("Delete");
        deleteBtn.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                students.remove(selected);
                clearFields(idField, nameField, groupField, emailField);
            }
        });

        Button clearBtn = softButton("Clear");
        clearBtn.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            clearFields(idField, nameField, groupField, emailField);
        });

        VBox form = buildFormCard(
            "Student Registration",
            new Label[]{fieldLabel("Student ID"), fieldLabel("Full Name"), fieldLabel("Group"), fieldLabel("Email")},
            new Control[]{idField, nameField, groupField, emailField},
            addBtn, updateBtn, deleteBtn, clearBtn
        );

        return wrapSplit(form, table);
    }

    // 3. Teacher Management 
    private Pane buildTeachersPane() {
        TextField idField = styledTextField("ID (ex: TR-003)");
        TextField nameField = styledTextField("Full Name");
        TextField subjectField = styledTextField("Subject");
        TextField emailField = styledTextField("Email");

        TableView<Teacher> table = new TableView<>(teachers);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
            textColumn("ID", "id"),
            textColumn("Full Name", "name"),
            textColumn("Subject", "subject"),
            textColumn("Email", "email")
        );

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, t) -> {
            if (t != null) {
                idField.setText(t.getId());
                nameField.setText(t.getName());
                subjectField.setText(t.getSubject());
                emailField.setText(t.getEmail());
            }
        });

        Button addBtn = accentButton("Add");
        addBtn.setOnAction(e -> {
            if (isBlank(idField, nameField, subjectField, emailField)) {
                showAlert("Remplis tous les champs de l'enseignant.");
                return;
            }
            teachers.add(new Teacher(
                    idField.getText().trim(),
                    nameField.getText().trim(),
                    subjectField.getText().trim(),
                    emailField.getText().trim()
            ));
            clearFields(idField, nameField, subjectField, emailField);
        });
        Button updateBtn = softButton("Update");
        updateBtn.setOnAction(e -> {
        Teacher selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélectionne un enseignant dans le tableau.");
            return;
        }
        selected.setId(idField.getText().trim());
        selected.setName(nameField.getText().trim());
        selected.setSubject(subjectField.getText().trim());
        selected.setEmail(emailField.getText().trim());
        table.refresh();
        });
        Button deleteBtn = softButton("Delete");
        deleteBtn.setOnAction(e -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                teachers.remove(selected);
                clearFields(idField, nameField, subjectField, emailField);
            }
        });
        Button clearBtn = softButton("Clear");
        clearBtn.setOnAction(e -> {
   
            table.getSelectionModel().clearSelection();
            clearFields(idField, nameField, subjectField, emailField);
        });
        VBox form = buildFormCard("Teacher Management",
                new Label[]{fieldLabel("Teacher ID"), fieldLabel("Full Name"), fieldLabel("Subject"), fieldLabel("Email")},
                new Control[]{idField, nameField, subjectField, emailField},addBtn, updateBtn, deleteBtn, clearBtn); 
        return wrapSplit(form, table);
    }
// 4. Grade Management 
    private Pane buildGradesPane() {
        TextField studentIdField = styledTextField("Student ID (ex: ST-001)");
        TextField studentNameField = styledTextField("Student Name");
        TextField moduleField = styledTextField("Module (ex: OOP Java)");
        TextField scoreField = styledTextField("Grade / 20");
        TableView table = new TableView<>(grades);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<GradeRecord, Number> scoreCol = new TableColumn<>("Grade / 20");
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("score"));
        table.getColumns().addAll(
                textColumn("Student ID", "studentId"),
                textColumn("Student Name", "studentName"),
                textColumn("Module", "module"),
                scoreCol);
        table.setOnMouseClicked(e -> {
            GradeRecord g = (GradeRecord) table.getSelectionModel().getSelectedItem();
            if (g != null) {
                studentIdField.setText(g.getStudentId());
                studentNameField.setText(g.getStudentName());
                moduleField.setText(g.getModule());
                scoreField.setText(String.valueOf(g.getScore()));
            }
        });
        Button addBtn = accentButton("Add");
        addBtn.setOnAction(e -> {
            if (isBlank(studentIdField, studentNameField, moduleField, scoreField)) {
                showAlert("Remplis tous les champs de la note.");
                return;
            }
            Double score = parseGrade(scoreField.getText().trim());
            if (score == null) {
   
                showAlert("Saisis une note valide entre 0 et 20.");
                return;
            }
            grades.add(new GradeRecord(studentIdField.getText().trim(),studentNameField.getText().trim(),moduleField.getText().trim(),score));
            clearFields(studentIdField, studentNameField, moduleField, scoreField);
        });
        Button updateBtn = softButton("Update");
        updateBtn.setOnAction(e -> {
            GradeRecord selected = (GradeRecord) table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Sélectionne une note dans le tableau.");
                return;
            }
            Double score = parseGrade(scoreField.getText().trim());
            if (score == null) {
                showAlert("Saisis une note valide entre 0 et 20.");
                return;
            }
            selected.setStudentId(studentIdField.getText().trim());
            selected.setStudentName(studentNameField.getText().trim());
            selected.setModule(moduleField.getText().trim());
            selected.setScore(score);
            table.refresh();
        });
        Button deleteBtn = softButton("Delete");
        deleteBtn.setOnAction(e -> {
            GradeRecord selected = (GradeRecord) table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                grades.remove(selected);
                clearFields(studentIdField, studentNameField, moduleField, scoreField);
            }
        });
        Button clearBtn = softButton("Clear");
        clearBtn.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            clearFields(studentIdField, studentNameField, moduleField, scoreField);
        });
        VBox form = buildFormCard("Grade Management",
                new Label[]{fieldLabel("Student ID"), fieldLabel("Student Name"), fieldLabel("Module"), fieldLabel("Grade (0-20)")},
                new Control[]{studentIdField, studentNameField, moduleField, scoreField},addBtn, updateBtn, deleteBtn, clearBtn);
        return wrapSplit(form, table);
    }
    
    private HBox wrapSplit(VBox form, TableView<?> table) {
        HBox box = new HBox(14, form, table);
        box.setPadding(new Insets(12, 0, 0, 0));
        box.setStyle("-fx-background-color: " + BG_HEX + ";");
        HBox.setHgrow(table, Priority.ALWAYS);
        table.setStyle("-fx-background-color: " + CARD_HEX + ";" +"-fx-border-color: " + SOFT_BTN_HEX + ";" +"-fx-border-radius: 10;" +"-fx-background-radius: 10;");
        return box;
    }
    private VBox buildFormCard(String heading,Label[] labels,Control[] controls,Button addBtn,Button updateBtn,Button deleteBtn,Button clearBtn) {
        VBox card = new VBox(8);
        card.setPrefWidth(275);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: " + PANEL_HEX + ";" +"-fx-background-radius: 14;");
        Label title = new Label(heading);
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_HEX + ";");
        card.getChildren().add(title);
        for (int i = 0; i < labels.length; i++) {
            card.getChildren().addAll(labels[i], controls[i]);
        }
        GridPane btnGrid = new GridPane();
        btnGrid.setHgap(8);
        btnGrid.setVgap(8);
        btnGrid.setPadding(new Insets(8, 0, 0, 0));
        addBtn.setMaxWidth(Double.MAX_VALUE);
        updateBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(50);
        btnGrid.getColumnConstraints().addAll(col, col);
        btnGrid.add(addBtn, 0, 0);
        btnGrid.add(updateBtn, 1, 0);
        btnGrid.add(deleteBtn, 0, 1);
        btnGrid.add(clearBtn, 1, 1);
        return card;
    }
    
    private <T> TableColumn<T, String> textColumn(String title, String property) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        return col;
    }

    private TextField styledTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(inputStyle());
        return tf;
    }
    
    private String inputStyle() {
        return "-fx-background-color: " + CARD_HEX + ";" +"-fx-text-fill: " + TEXT_HEX + ";" +"-fx-prompt-text-fill: " + MUTED_HEX + ";" +"-fx-background-radius: 10;" +"-fx-border-color: " + SOFT_BTN_HEX + ";" +"-fx-border-radius: 10;" +"-fx-padding: 7 10 7 10;";
    }
    private Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_HEX + ";");
        return l;
    }
    
    private Button accentButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + ACCENT_HEX + ";" +"-fx-text-fill: white;" +"-fx-font-weight: bold;" +"-fx-background-radius: 18;" +"-fx-padding: 8 16 8 16;" +"-fx-cursor: hand;");
        return b;
    }
    
    private Button softButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + SOFT_BTN_HEX + ";" +"-fx-text-fill: " + TEXT_HEX + ";" +"-fx-font-weight: bold;" +"-fx-background-radius: 18;" +"-fx-padding: 8 16 8 16;" +"-fx-cursor: hand;");
        return b;
    }
    
    private boolean isBlank(TextField... fields) {
        for (TextField f : fields) {
            if (f.getText().trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void clearFields(TextField... fields) {
        for (TextField f : fields) {
            f.clear();
        }
    }
    
    private Double parseGrade(String raw) {
        try {
            double v = Double.parseDouble(raw);
            return (v >= 0 && v <= 20) ? v : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validation");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Student {
        private final SimpleStringProperty id;
        private final SimpleStringProperty name;
        private final SimpleStringProperty group;
        private final SimpleStringProperty email;
        public Student(String id, String name, String group, String email) {
            this.id = new SimpleStringProperty(id);
            this.name = new SimpleStringProperty(name);
            this.group = new SimpleStringProperty(group);
            this.email = new SimpleStringProperty(email);
        }
        public String getId() { return id.get(); }
        public void setId(String v) { id.set(v); }
        public String getName() { return name.get(); }
        public void setName(String v) { name.set(v); }
        public String getGroup() { return group.get(); }
        public void setGroup(String v) { group.set(v); }
        public String getEmail() { return email.get(); }
        public void setEmail(String v) { email.set(v); }
    }
    
    public static class Teacher {
        private final SimpleStringProperty id;
        private final SimpleStringProperty name;
        private final SimpleStringProperty subject;
        private final SimpleStringProperty email;
        public Teacher(String id, String name, String subject, String email) {
            this.id = new SimpleStringProperty(id);
            this.name = new SimpleStringProperty(name);
            this.subject = new SimpleStringProperty(subject);
            this.email = new SimpleStringProperty(email);
        }
        public String getId() { return id.get(); }
        public void setId(String v) { id.set(v); }
        public String getName() { return name.get(); }
        public void setName(String v) { name.set(v); }
        public String getSubject() { return subject.get(); }
        public void setSubject(String v) { subject.set(v); }
        public String getEmail() { return email.get(); }
        public void setEmail(String v) { email.set(v); }
    }
    
    public static class GradeRecord {
        private final SimpleStringProperty studentId;
        private final SimpleStringProperty studentName;
        private final SimpleStringProperty module;
        private final SimpleDoubleProperty score;
        public GradeRecord(String studentId, String studentName, String module, double score) {
            this.studentId = new SimpleStringProperty(studentId);
            this.studentName = new SimpleStringProperty(studentName);
            this.module = new SimpleStringProperty(module);
            this.score = new SimpleDoubleProperty(score);
        }
        
        public String getStudentId() { return studentId.get(); }
        public void setStudentId(String v) { studentId.set(v); }
        public String getStudentName() { return studentName.get(); }
        public void setStudentName(String v) { studentName.set(v); }
        public String getModule() { return module.get(); }
        public void setModule(String v) { module.set(v); }
        public double getScore() { return score.get(); }
       public void setScore(double v) { score.set(v); }

    }
    public static void main(String[] args) {
        launch(args);
    }
}

