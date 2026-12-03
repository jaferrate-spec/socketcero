package cl.duoc.socketcero.model;

import java.time.LocalDate;

public class TarjetaGrafica extends Componente {
    private double vram;
    private double consumo;
    private String interfaz;

    public TarjetaGrafica() {
    }

    public TarjetaGrafica(String codigo, String nombre, String marca, double precio, int stock, LocalDate fechaLanzamiento, String estado, Proveedor proveedor, double vram, double consumo, String interfaz) {
        super(codigo, nombre, marca, precio, stock, fechaLanzamiento, estado, proveedor);
        setVram(vram);
        setConsumo(consumo);
        setInterfaz(interfaz);
    }

    public double getVram() {
        return vram;
    }

    public void setVram(double vram) {
        if (vram <= 0) {
            throw new IllegalArgumentException("La vram debe ser mayor a 0.");
        }
        this.vram = vram;
    }

    public double getConsumo() {
        return consumo;
    }

    public void setConsumo(double consumo) {
        if (consumo <= 0) {
            throw new IllegalArgumentException("El consumo debe ser mayor a 0.");
        }
        this.consumo = consumo;
    }

    public String getInterfaz() {
        return interfaz;
    }

    public void setInterfaz(String interfaz) {
        if (interfaz == null || interfaz.isBlank()) {
            throw new IllegalArgumentException("La interfaz no puede estar vacia.");
        }
        interfaz = interfaz.trim();
        if (!interfaz.equals("PCIe 3.0 x16") && !interfaz.equals("PCIe 4.0 x16") && !interfaz.equals("PCIe 5.0 x16")) {
            throw new IllegalArgumentException("Interfaz invalida use PCIe 3.0 x16, PCIe 4.0 x16 o PCIe 5.0 x16.");
        }
        this.interfaz = interfaz;
    }

    @Override
    public String toString() {
        return super.toString() + "TarjetaGrafica{" +
                "vram=" + vram +
                ", consumo=" + consumo +
                ", interfaz='" + interfaz + '\'' +
                '}';
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecio();
        if (vram == 16) {
            total += 25000;
        }
        return total;
    }
}