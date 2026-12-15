package cl.duoc.socketcero.model;

import java.util.ArrayList;
import java.util.List;

public class Proveedor {
    private String rut;
    private String razonSocial;
    private int telefono;
    private List<Componente> componentes = new ArrayList<>();

    public Proveedor() {
    }

    public Proveedor(String rut, String razonSocial, int telefono) {
        setRut(rut);
        setRazonSocial(razonSocial);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        rut = rut.trim();
        if (rut.length() > 16) {
            throw new IllegalArgumentException("El RUT no puede superar las 16 palabras.");
        }
        this.rut = rut;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social no puede estar vacía.");
        }
        razonSocial = razonSocial.trim();
        if (razonSocial.length() > 80) {
            throw new IllegalArgumentException("La razón social no puede superar las 80 palabras.");
        }
        this.razonSocial = razonSocial;
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        if (telefono < 100000000 || telefono > 999999999) {
            throw new IllegalArgumentException("El teléfono debe ser un número de 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public List<Componente> getComponentes() {
        return componentes;
    }

    public void agregarComponente(Componente componente) {
        componentes.add(componente);
        componente.setProveedor(this);
    }

    public void eliminarComponente(Componente componente) {
        componentes.remove(componente);
    }

    public double calcularValorTotal() {
        double total = 0;
        for (Componente c : componentes) {
            total += c.calcularPrecioFinal();
        }
        return total;
    }

    @Override
    public String toString() {
        return "Proveedor{" +
                "rut='" + rut + '\'' +
                ", razonSocial='" + razonSocial + '\'' +
                ", telefono=" + telefono +
                '}';
    }
}