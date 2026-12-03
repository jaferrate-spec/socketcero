package cl.duoc.socketcero.model;

import java.time.LocalDate;

public class Procesador extends Componente {
    private double frecuencia;
    private int cantidadNucleos;
    private String socket;

    public Procesador() {
    }

    public Procesador(String codigo, String nombre, String marca, double precio, int stock, LocalDate fechaLanzamiento, String estado, Proveedor proveedor, double frecuencia, int cantidadNucleos, String socket) {
        super(codigo, nombre, marca, precio, stock, fechaLanzamiento, estado, proveedor);
        setFrecuencia(frecuencia);
        setCantidadNucleos(cantidadNucleos);
        setSocket(socket);
    }

    public double getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(double frecuencia) {
        if (frecuencia < 512) {
            throw new IllegalArgumentException("La frecuecia debe ser mayor o igual a 512 MHz.");
        }
        this.frecuencia = frecuencia;
    }

    public int getCantidadNucleos() {
        return cantidadNucleos;
    }

    public void setCantidadNucleos(int cantidadNucleos) {
        if (cantidadNucleos <= 0) {
            throw new IllegalArgumentException("La cantidad de núcleos debe ser mayor a 0.");
        }
        this.cantidadNucleos = cantidadNucleos;
    }

    public String getSocket() {
        return socket;
    }

    public void setSocket(String socket) {
        if (socket == null || socket.isBlank()) {
            throw new IllegalArgumentException("El socket no puede estar vacío.");
        }
        socket = socket.trim().toUpperCase();
        if (!socket.matches("[A-Z0-9+]{2,20}")) {
            throw new IllegalArgumentException("Formato de socket inválido. Ejemplo: AM4, AM5, LGA1700).");
        }
        this.socket = socket;
    }

    @Override
    public String toString() {
        return super.toString() + " Procesador{" +
                "frecuencia=" + frecuencia +
                ", cantidadNucleos=" + cantidadNucleos +
                ", socket='" + socket + '\'' +
                '}';
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecio();
        if (cantidadNucleos == 8) {
            total += 15000;
        } else if (cantidadNucleos == 6) {
            total += 10000;
        }
        return total;
    }
}