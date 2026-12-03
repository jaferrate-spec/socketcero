package cl.duoc.socketcero.model;

import java.time.LocalDate;

public class PlacaMadre extends Componente {
    private String socket;
    private String tipoMemoria;
    private String tamanio;

    public PlacaMadre() {
    }

    public PlacaMadre(String codigo, String nombre, String marca, double precio, int stock, LocalDate fechaLanzamiento, String estado, Proveedor proveedor, String socket, String tipoMemoria, String tamanio) {
        super(codigo, nombre, marca, precio, stock, fechaLanzamiento, estado, proveedor);
        setSocket(socket);
        setTipoMemoria(tipoMemoria);
        setTamanio(tamanio);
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
            throw new IllegalArgumentException("Formato de socket inválido. ejemplo: AM4, AM5, LGA1700).");
        }
        this.socket = socket;
    }

    public String getTipoMemoria() {
        return tipoMemoria;
    }

    public void setTipoMemoria(String tipoMemoria) {
        if (tipoMemoria == null || tipoMemoria.isBlank()) {
            throw new IllegalArgumentException("El tipo de memoria no puede estar vacío.");
        }
        tipoMemoria = tipoMemoria.trim().toUpperCase();
        if (!tipoMemoria.equals("DDR1") && !tipoMemoria.equals("DDR2") && !tipoMemoria.equals("DDR3") && !tipoMemoria.equals("DDR4") && !tipoMemoria.equals("DDR5")) {
            throw new IllegalArgumentException("Tipo de memoria inválido. Debe usar DDR1, DDR2, DDR3, DDR4 o DDR5.");
        }
        this.tipoMemoria = tipoMemoria;
    }

    public String getTamanio() {
        return tamanio;
    }

    public void setTamanio(String tamanio) {
        if (tamanio == null || tamanio.isBlank()) {
            throw new IllegalArgumentException("El tamaño de la placa no puede estar vacío.");
        }
        tamanio = tamanio.trim().toUpperCase();
        if (!tamanio.equals("ATX") && !tamanio.equals("MICRO-ATX") && !tamanio.equals("MINI-ITX") && !tamanio.equals("E-ATX")) {
            throw new IllegalArgumentException("Tamaño invalido. Debe tener ATX, MICRO-ATX, MINI-ITX o E-ATX.");
        }
        this.tamanio = tamanio;
    }

    @Override
    public String toString() {
        return super.toString() + " PlacaMadre{" +
                "socket='" + socket + '\'' +
                ", tipoMemoria='" + tipoMemoria + '\'' +
                ", tamanio='" + tamanio + '\'' +
                '}';
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecio();
        if ("DDR5".equalsIgnoreCase(tipoMemoria)) {
            total += 10000;
        }
        return total;
    }
}