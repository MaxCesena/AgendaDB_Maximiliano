package org.example.agendadb;

import javafx.beans.property.*;

public class Persona {
    private final IntegerProperty id;
    private final StringProperty nombre;
    private final StringProperty direccion;
    private final StringProperty telefonos; // 👈 nuevo campo

    public Persona(int id, String nombre, String direccion, String telefonos) {
        this.id = new SimpleIntegerProperty(id);
        this.nombre = new SimpleStringProperty(nombre);
        this.direccion = new SimpleStringProperty(direccion);
        this.telefonos = new SimpleStringProperty(telefonos);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getNombre() { return nombre.get(); }
    public StringProperty nombreProperty() { return nombre; }

    public String getDireccion() { return direccion.get(); }
    public StringProperty direccionProperty() { return direccion; }

    public String getTelefonos() { return telefonos.get(); }
    public StringProperty telefonosProperty() { return telefonos; }
}
