package org.example.agendadb;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.*;


public class HelloController {
    @FXML private Label welcomeText;

    @FXML private TextField txtNombre;
    @FXML private TextField txtDireccion;

    @FXML private TableView<Persona> tablaPersonas;
    @FXML private TableColumn<Persona, Integer> colId;
    @FXML private TableColumn<Persona, String> colNombre;
    @FXML private TableColumn<Persona, String> colDireccion;
    @FXML private TableColumn<Persona, String> colTelefonos;
    @FXML private TextField txtTelefono;



    private static final String URL = "jdbc:mariadb://localhost:3307/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";

    private ObservableList<Persona> listaPersonas = FXCollections.observableArrayList();

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    // === MÉTODO PARA AGREGAR PERSONA ===
    @FXML
    private void agregarPersona() {
        String nombre = txtNombre.getText();
        String direccion = txtDireccion.getText();
        String telefono = txtTelefono.getText();

        if (nombre.isEmpty()) {
            mostrarAlerta("Error", "El nombre no puede estar vacío", Alert.AlertType.ERROR);
            return;
        }

        String sqlPersona = "INSERT INTO Personas(nombre, direccion) VALUES (?, ?)";
        String sqlTelefono = "INSERT INTO Telefonos(personaId, telefono) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmtPersona = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement stmtTelefono = conn.prepareStatement(sqlTelefono)) {

            // Insertar persona
            stmtPersona.setString(1, nombre);
            stmtPersona.setString(2, direccion);
            stmtPersona.executeUpdate();

            // Obtener el id generado
            ResultSet rs = stmtPersona.getGeneratedKeys();
            int personaId = 0;
            if (rs.next()) {
                personaId = rs.getInt(1);
            }

            // Insertar teléfono si no está vacío
            if (!telefono.isEmpty()) {
                stmtTelefono.setInt(1, personaId);
                stmtTelefono.setString(2, telefono);
                stmtTelefono.executeUpdate();
            }

            mostrarAlerta("Éxito", "Persona agregada correctamente", Alert.AlertType.INFORMATION);

            txtNombre.clear();
            txtDireccion.clear();
            txtTelefono.clear();

            cargarPersonas(); // refrescar tabla

        } catch (SQLException e) {
            mostrarAlerta("Error DB", e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    // === MÉTODO PARA CARGAR PERSONAS ===
    @FXML
    private void cargarPersonas() {
        listaPersonas.clear();

        String sql = "SELECT p.id, p.nombre, p.direccion, " +
                "GROUP_CONCAT(t.telefono SEPARATOR ', ') AS telefonos " +
                "FROM Personas p " +
                "LEFT JOIN Telefonos t ON p.id = t.personaId " +
                "GROUP BY p.id, p.nombre, p.direccion";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String direccion = rs.getString("direccion");
                String telefonos = rs.getString("telefonos");
                if (telefonos == null) telefonos = ""; // si no tiene teléfonos

                listaPersonas.add(new Persona(id, nombre, direccion, telefonos));
            }

            tablaPersonas.setItems(listaPersonas);

        } catch (SQLException e) {
            mostrarAlerta("Error DB", e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    // === INICIALIZACIÓN DE TABLA ===
    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colTelefonos.setCellValueFactory(new PropertyValueFactory<>("telefonos")); // 👈

        cargarPersonas();
    }

    // === MÉTODO AUXILIAR PARA ALERTAS ===
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
