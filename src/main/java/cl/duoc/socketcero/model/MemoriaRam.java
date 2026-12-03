package cl.duoc.socketcero.model;

import java.time.LocalDate;

public class MemoriaRam extends Componente {
    private double capacidad;
    private double velocidadMhz;
    private String tipoMemoriaRam;

    public MemoriaRam() {
    }

    public MemoriaRam(String codigo, String nombre, String marca, double precio, int stock, LocalDate fechaLanzamiento, String estado, Proveedor proveedor, double capacidad, double velocidadMhz, String tipoMemoriaRam) {
        super(codigo, nombre, marca, precio, stock, fechaLanzamiento, estado, proveedor);
        setCapacidad(capacidad);
        setVelocidadMhz(velocidadMhz);
        setTipoMemoriaRam(tipoMemoriaRam);
    }

    public double getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(double capacidad) {
        if (capacidad < 1) {
            throw new IllegalArgumentException("La capacidad de la memoria RAM debe ser mayor o igual a 1 gb");
        }
        this.capacidad = capacidad;
    }

    public double getVelocidadMhz() {
        return velocidadMhz;
    }

    public void setVelocidadMhz(double velocidadMhz) {
        if (velocidadMhz < 512) {
            throw new IllegalArgumentException("La velocidad de la memoria ram debe ser mayor o igual a 512 Mhz.");
        }
        this.velocidadMhz = velocidadMhz;
    }

    public String getTipoMemoriaRam() {
        return tipoMemoriaRam;
    }

    public void setTipoMemoriaRam(String tipoMemoriaRam) {
        if (tipoMemoriaRam == null || tipoMemoriaRam.isBlank()) {
            throw new IllegalArgumentException("El tipo de memoria no puede estar vacío.");
        }

        tipoMemoriaRam = tipoMemoriaRam.trim().toUpperCase();
        if (!tipoMemoriaRam.equals("DDR1") && !tipoMemoriaRam.equals("DDR2") && !tipoMemoriaRam.equals("DDR3") && !tipoMemoriaRam.equals("DDR4") && !tipoMemoriaRam.equals("DDR5")) {
            throw new IllegalArgumentException("Tipo de memoria invalido. Debe ser DDR1, DDR2, DDR3, DDR4 o DDR5.");
        }

        this.tipoMemoriaRam = tipoMemoriaRam;
    }

    @Override
    public String toString() {
        return super.toString() + " MemoriaRam{" +
                "capacidad=" + capacidad +
                ", velocidadMhz=" + velocidadMhz +
                ", tipoMemoriaRam='" + tipoMemoriaRam + '\'' +
                '}';
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecio();
        if (velocidadMhz == 4800) {
            total += 10000;
        }
        return total;
    }
}