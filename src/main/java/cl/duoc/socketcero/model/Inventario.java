package cl.duoc.socketcero.model;

public interface Inventario {
    public boolean vendible(int cantidad);
    public double calcularPrecioFinal();
}
