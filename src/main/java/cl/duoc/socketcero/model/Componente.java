package cl.duoc.socketcero.model;

import java.time.LocalDate;

public abstract class Componente implements Inventario {
    private String codigo;
    private String nombre;
    private String marca;
    private double precio;
    private int stock;
    private LocalDate fechaLanzamiento; //Le pregunte al profe por correo y me confirmo que hay que usar LocalDate
    private String estado; //Lo tuve que añadir a ultima hora cuando estaba revisando las clases y tuve que seguir lo de socketcero_bd.sql
    private Proveedor proveedor; // Esta en una clase en el propio model

    public Componente() {
    }

    public Componente(String codigo, String nombre, String marca, double precio, int stock, LocalDate fechaLanzamiento, String estado, Proveedor proveedor) {
        setCodigo(codigo);
        setNombre(nombre);
        setMarca(marca);
        setPrecio(precio);
        setStock(stock);
        setFechaLanzamiento(fechaLanzamiento);
        setEstado(estado); //Agregado por la rubrica y la r3
        setProveedor(proveedor); //Agregado el proveedor por la rubica y por el r3
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("El componente debe tener un proveedor.");
        }
        this.proveedor = proveedor;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacio.");
        }
        codigo = codigo.trim().toUpperCase();
        if (!codigo.matches("[A-Z]{3}-[0-9]{3}")) {
            throw new IllegalArgumentException("El código debe tener el formato de 3 letras, guion y 3 números. Ejemplo: CPU-123 | GPU-123 | MBD-123 | RAM-123");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
        nombre = nombre.trim();
        if (nombre.length() > 30) {
            throw new IllegalArgumentException("El nombre no puede puede tener más de 30 palabras.");
        }
        this.nombre = nombre;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacia.");
        }
        marca = marca.trim();
        if (marca.length() > 20) {
            throw new IllegalArgumentException("La marca no puede tener más de 20 palabras.");
        }
        this.marca = marca;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser menor a 0.");
        }
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser menor a 0.");
        }
        this.stock = stock;
    }

    public LocalDate getFechaLanzamiento() {
        return fechaLanzamiento;
    }

    public void setFechaLanzamiento(LocalDate fechaLanzamiento) {
        if (fechaLanzamiento == null) {
            throw new IllegalArgumentException("La fecha de lanzamiento no puede estar vacia.");
        }
        int anio = fechaLanzamiento.getYear();
        if (anio < 2000 || anio > 2026) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre 2000 y 2026.");
        }
        this.fechaLanzamiento = fechaLanzamiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        estado = estado.trim().toUpperCase();
        if (!estado.equals("INGRESADO") && !estado.equals("REVISION") && !estado.equals("DISPONIBLE") && !estado.equals("VENDIDO")) {
            throw new IllegalArgumentException("El estado debe ser ingresado, revision, disponible o vendido.");
        }
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Componente{" +
                "codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", marca='" + marca + '\'' +
                ", precio=" + precio +
                ", stock=" + stock +
                ", fechaLanzamiento=" + fechaLanzamiento +
                ", estado=" + estado +
                '}';
    }


    public double calcularPrecioFinal(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        return calcularPrecioFinal() * cantidad;
    }

    @Override
    public boolean vendible(int cantidad) {
        if (cantidad > 0 && cantidad <= stock) {
            return true;
        }
        return false;
    }
}