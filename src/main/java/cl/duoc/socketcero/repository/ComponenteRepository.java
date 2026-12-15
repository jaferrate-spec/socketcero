package cl.duoc.socketcero.repository;

import cl.duoc.socketcero.model.*;
import cl.duoc.socketcero.utils.Conexion;


import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

/*
 * El Repository concentra las operaciones de persistencia y sus consultas SQL,
 * tal como se trabajó en la estructura solicitada para este proyecto.
 */
public class ComponenteRepository {
    public ComponenteRepository() {}

    // CRUD de proveedores
    public ArrayList<Proveedor> obtenerProveedores() throws SQLException {
        ArrayList<Proveedor> proveedores = new ArrayList<>();
        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();

            String sql = """
                        SELECT *
                        FROM proveedor
                    """;

            PreparedStatement ps = cone.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Proveedor p;
                String rut_proovedor = rs.getString(1);
                String razon_social = rs.getString(2);
                int telefono_contacto = rs.getInt(3);

                p = new Proveedor(rut_proovedor, razon_social, telefono_contacto);
                proveedores.add(p);
            }
        } catch (Exception ex) {
            throw new SQLException("No se pudo actualizar la información de proveedores, intente nuevamente más tarde (Error de Base de Datos)");
        }

        return proveedores;
    }

    public Proveedor obtenerProveedor(String rut) throws SQLException {
        Proveedor p = null;

        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();
            String sql = """
                        SELECT *
                        FROM proveedor
                        WHERE rut_proveedor = ?
                    """;

            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(1, rut);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String rut_proovedor = rs.getString(1);
                String razon_social = rs.getString(2);
                int telefono_contacto = rs.getInt(3);

                p = new Proveedor(rut_proovedor, razon_social, telefono_contacto);
            }
        } catch (Exception ex) {
            throw new SQLException("No se pudo encontrar al proveedor, intente nuevamente más tarde (Error de Base de Datos)");
        }

        return p;
    }

    public boolean eliminarProveedor(String rut) throws SQLException {
        boolean resp = false;

        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();
            String sql = """
                        DELETE FROM proveedor WHERE rut_proveedor = ?
                    """;
            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(1, rut);
            int respuestaBd = ps.executeUpdate();
            if (respuestaBd == 1) {
                resp = true;
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                throw new SQLException("No se puede eliminar: el proveedor tiene componentes asociados.");
            }
            throw new SQLException("No se ha podido eliminar al proveedor, intente nuevamente más tarde (Error de Base de Datos)");
        }

        return resp;
    }

    public boolean registrarProveedor(Proveedor p) throws SQLException {
        boolean resp = false;

        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();
            String sql = """
                    INSERT INTO proveedor VALUES (?, ?, ?)
                    """;
            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(1, p.getRut());
            ps.setString(2, p.getRazonSocial());
            ps.setInt(3, p.getTelefono());

            int respuestaBd = ps.executeUpdate();
            if (respuestaBd == 1) {
                resp = true;
            }
        } catch (SQLException ex) {
            throw new SQLException("No se ha podido agregar al proveedor, intente más tarde (Error de Base de Datos)");
        }

        return resp;
    }

    public boolean modificarProveedor(Proveedor p) throws SQLException {
        boolean resp = false;
        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();

            String sql = """
                    UPDATE proveedor SET razon_social = ?, telefono_contacto = ? WHERE rut_proveedor = ?
                    """;
            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(3, p.getRut());
            ps.setString(1, p.getRazonSocial());
            ps.setInt(2, p.getTelefono());

            int respuestaBd = ps.executeUpdate();
            if (respuestaBd == 1) {
                resp = true;
            }
        } catch (SQLException ex) {
            throw new SQLException("No se ha podido modificar al proveedor, intente más tarde (Error de Base de Datos)");
        }

        return resp;
    }

    // componentes
    // nota: se investigó con una busqueda en google el manejo de tablas con herencia, agregue comentarios para su explicación
    public boolean eliminarComponente(String codigo) throws SQLException {
        boolean resp = false;
        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();


            String sql = """
                    DELETE FROM componente WHERE codigo_componente = ?
                    """;
            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(1, codigo);
            int filasAfectadas = ps.executeUpdate();
            // nota: al tener "ON DELETE CASCADE" en las foreign key, se elimina automaticamente el registro en la tabla heredera (por ejemplo, si elimino un componente ram se elimna en tabla componentes y en la tabla memoria_ram)
            if (filasAfectadas == 1) {
                resp = true;
            }
        } catch (SQLException ex) {
            throw new SQLException("No se ha podido eliminar el componente, intente nuevamente más tarde (Error de Base de Datos)");
        }

         return resp;
    }

    public boolean agregarComponente(Componente c) throws SQLException {
        // El estado final no consume capacidad R3; los demás estados sí cuentan como activos.
        if (!c.getEstado().equalsIgnoreCase("VENDIDO") && !cumpleRestriccionActivo(c)) {
            throw new SQLException("No se pueden agregar más instancias activas del tipo de componente.");
        }
        boolean resp = false;
        Connection cone = null;
        try (Conexion conexion = new Conexion()) {
            cone = conexion.getCone();
            /*
             * El componente común y sus datos de subtipo viven en tablas distintas,
             * pero para la aplicación forman un solo registro. La transacción evita
             * que quede la fila común guardada si falla la inserción del subtipo.
             */
            cone.setAutoCommit(false);

            // aca se inserta la tabla padre (componente)
            String sql = """
                    INSERT INTO componente VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """;
            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getMarca());
            ps.setDouble(4, c.getPrecio());
            ps.setInt(5, c.getStock());
            ps.setDate(6, Date.valueOf(c.getFechaLanzamiento())); // nota: se transforma el localDate a Date para que jdbc pueda pasar el dato
            ps.setString(7, c.getEstado()); // nota: segun el enunciado del examen, el estado al registrar debe ser el incial(ingresado), esto se maneja en el controller
            ps.setString(8, c.getProveedor().getRut());

            // vemos si se crearon las filas, lo mismo que en el agregar del proveedor
            int filasCreadas = ps.executeUpdate();
            if (filasCreadas != 1) {
                cone.rollback();
                return resp;
            }

            // aca se diferencia entre los tipos de clase, para registrar las tablas herederas o hijas
            if (c instanceof MemoriaRam ram) {
                String sql_ram = """
                        INSERT INTO memoria_ram VALUES (?, ?, ?, ?)
                        """;
                PreparedStatement ps_ram = cone.prepareStatement(sql_ram);
                ps_ram.setString(1, ram.getCodigo());
                ps_ram.setDouble(2, ram.getCapacidad());
                ps_ram.setDouble(3, ram.getVelocidadMhz());
                ps_ram.setString(4, ram.getTipoMemoriaRam());
                int filasCreadas_ram = ps_ram.executeUpdate();
                if (filasCreadas_ram == 1) { // aca si puede ponerse verdadero al completar
                    resp = true;
                }
            } else if (c instanceof Procesador cpu) {
                String sql_cpu = """
                            INSERT INTO procesador VALUES (?, ?, ?, ?)
                        """;
                PreparedStatement ps_cpu = cone.prepareStatement(sql_cpu);
                ps_cpu.setString(1, cpu.getCodigo());
                ps_cpu.setDouble(2, cpu.getFrecuencia());
                ps_cpu.setInt(3, cpu.getCantidadNucleos());
                ps_cpu.setString(4, cpu.getSocket());

                int filasCreadas_cpu = ps_cpu.executeUpdate();
                if (filasCreadas_cpu == 1) {
                    resp = true;
                }
            } else if (c instanceof TarjetaGrafica gpu) {
                String sql_gpu = """
                        INSERT INTO tarjeta_grafica VALUES (?, ?, ?, ?)
                        """;
                PreparedStatement ps_gpu = cone.prepareStatement(sql_gpu);
                ps_gpu.setString(1, gpu.getCodigo());
                ps_gpu.setDouble(2, gpu.getVram());
                ps_gpu.setDouble(3, gpu.getConsumo());
                ps_gpu.setString(4, gpu.getInterfaz());

                int filasCreadas_gpu = ps_gpu.executeUpdate();
                if (filasCreadas_gpu == 1) {
                    resp = true;
                }
            } else if (c instanceof PlacaMadre pm) {
                String sql_placa = """
                        INSERT INTO placa_madre VALUES (?, ?, ?, ?)
                        """;
                PreparedStatement ps_placa = cone.prepareStatement(sql_placa);
                ps_placa.setString(1, pm.getCodigo());
                ps_placa.setString(2, pm.getSocket());
                ps_placa.setString(3, pm.getTipoMemoria());
                ps_placa.setString(4, pm.getTamanio());

                int filasCreadas_placa = ps_placa.executeUpdate();
                if (filasCreadas_placa == 1) {
                    resp = true;
                }
            }
            if (resp) {
                cone.commit();
            } else {
                cone.rollback();
            }
        } catch (SQLException ex) {
            revertirTransaccion(cone, ex);
            throw new SQLException("No se ha podido registrar el componente, intente nuevamente más tarde (Error de Base de Datos)", ex);
        }

        return resp;
    }

    public boolean modificarComponente(Componente c) throws SQLException {
        boolean resp = false;
        // se agrega validacion de stock al modificar componente
        if (!c.getEstado().equalsIgnoreCase("VENDIDO")) {
            if (!cumpleRestriccionActivo(c)) {
                throw new SQLException("No se pueden agregar más instancias activas del tipo de componente.");
            }
        }
        Connection cone = null;
        try (Conexion conexion = new Conexion()) {
            cone = conexion.getCone();
            /*
             * Primero se actualiza la tabla común y luego la tabla del subtipo.
             * Ambas modificaciones deben confirmarse juntas para que nunca quede
             * el modelo con datos comunes nuevos y características antiguas.
             */
            cone.setAutoCommit(false);
            String sql = """
                    UPDATE componente 
                    SET nombre = ?, marca = ?, precio = ?, stock = ?, fecha_lanzamiento = ?, estado = ?, rut_proveedor = ? 
                    WHERE codigo_componente = ?
                    """;
            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(8, c.getCodigo());
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getMarca());
            ps.setDouble(3, c.getPrecio());
            ps.setInt(4, c.getStock());
            ps.setDate(5, Date.valueOf(c.getFechaLanzamiento()));
            ps.setString(6, c.getEstado());
            ps.setString(7, c.getProveedor().getRut());

            int filasModificadas = ps.executeUpdate();
            if (filasModificadas != 1) {
                cone.rollback();
                return resp;
            }

            if (c instanceof MemoriaRam ram) {
                String sql_ram = """
                        UPDATE memoria_ram 
                        SET codigo_componente = ?, capacidad_gb = ?, velocidad_mhz = ?, tipo_memoria = ? 
                        WHERE codigo_componente = ?
                        """;
                PreparedStatement ps_ram = cone.prepareStatement(sql_ram);
                ps_ram.setString(5, ram.getCodigo());
                ps_ram.setString(1, ram.getCodigo());
                ps_ram.setDouble(2, ram.getCapacidad());
                ps_ram.setDouble(3, ram.getVelocidadMhz());
                ps_ram.setString(4, ram.getTipoMemoriaRam());
                int filasModificadas_ram = ps_ram.executeUpdate();
                if (filasModificadas_ram == 1) {
                    resp = true;
                }

            } else if (c instanceof Procesador cpu) {
                String sql_cpu = """
                        UPDATE procesador 
                        SET codigo_componente = ?, frecuencia_mhz = ?, cantidad_nucleos = ?, socket = ? 
                        WHERE codigo_componente = ?
                        """;
                PreparedStatement ps_cpu = cone.prepareStatement(sql_cpu);
                ps_cpu.setString(5, cpu.getCodigo());
                ps_cpu.setString(1, cpu.getCodigo());
                ps_cpu.setDouble(2, cpu.getFrecuencia());
                ps_cpu.setInt(3, cpu.getCantidadNucleos());
                ps_cpu.setString(4, cpu.getSocket());

                int filasModificadas_cpu = ps_cpu.executeUpdate();
                if (filasModificadas_cpu == 1) {
                    resp = true;
                }
            } else if (c instanceof TarjetaGrafica gpu) {
                String sql_gpu = """
                        UPDATE tarjeta_grafica
                        SET codigo_componente = ?, vram = ?, consumo_mw = ?, interfaz = ?
                        WHERE codigo_componente = ?
                        """;
                PreparedStatement ps_gpu = cone.prepareStatement(sql_gpu);
                ps_gpu.setString(5, gpu.getCodigo());
                ps_gpu.setString(1, gpu.getCodigo());
                ps_gpu.setDouble(2, gpu.getVram());
                ps_gpu.setDouble(3, gpu.getConsumo());
                ps_gpu.setString(4, gpu.getInterfaz());

                int filasModificadas_gpu = ps_gpu.executeUpdate();
                if (filasModificadas_gpu == 1) {
                    resp = true;
                }
            } else if (c instanceof PlacaMadre pm) {
                String sql_placa = """
                        UPDATE placa_madre
                        SET codigo_componente = ?, socket = ?, tipo_memoria = ?, tamanio = ?
                        WHERE codigo_componente = ?
                        """;
                PreparedStatement ps_placa = cone.prepareStatement(sql_placa);
                ps_placa.setString(5, pm.getCodigo());
                ps_placa.setString(1, pm.getCodigo());
                ps_placa.setString(2, pm.getSocket());
                ps_placa.setString(3, pm.getTipoMemoria());
                ps_placa.setString(4, pm.getTamanio());

                int filasModificadas_placa = ps_placa.executeUpdate();
                if (filasModificadas_placa == 1) {
                    resp = true;
                }
            }
            if (resp) {
                cone.commit();
            } else {
                cone.rollback();
            }
        } catch (SQLException ex) {
            revertirTransaccion(cone, ex);
            throw new SQLException("No se ha podido modificar el componente, intente nuevamente más tarde (Error de Base de Datos)", ex);
        }

        return resp;
    }

    // el tipo solicitado marca cual tipo de componente quiere, solo funciona con estos valores: "todos", "procesador", "memoria_ram", "placa_madre" y "tarjeta_grafica"
    // lo agregue para no tener que realizar un metodo igual para seleccionar por tipo
    public ArrayList<Componente> obtenerComponentes (String tipo_solicitado ) throws SQLException  {
        // verificar que se haya dado un tipo, si no se obtienen todos los componentes
        if (tipo_solicitado == null || tipo_solicitado.isEmpty()) {
            tipo_solicitado = "todos";
        }
        ArrayList<Componente> componentes = new ArrayList<>();

        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();
            String sql = """
                        SELECT * FROM componente
                    """;

            PreparedStatement ps = cone.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Componente c;
                String codigo = rs.getString(1);
                String nombre = rs.getString(2);
                String marca = rs.getString(3);
                double precio = rs.getDouble(4);
                int stock = rs.getInt(5);
                LocalDate fecha_lanzamiento = rs.getDate(6).toLocalDate();
                String estado = rs.getString(7);
                String rut_proveedor = rs.getString(8);

                /* aca la consulta se complica porque hay que considerar las tablas herederas
                 * no quise realizar esta parte con join para hacerlo en el sql de arriba porque realmente no lo entendí a comparación de esta solución
                 * explicacion consulta: basicamente, vamos a seleccionar un caso donde encontraremos alguna coincidencia del codigo en las 4 tablas distintas
                 * entonces cada WHEN significa en cada caso donde se encuentre uno coincidencia (no sea nulo) llamaremos al resultado como el tipo
                 * utilizamos LEFT JOIN para unir la consulta, buscamos el codigo del componente en cada tabla y verificamos el valor que tiene.
                 * las demas tablas q no tienen una coincidencia quedaran como nulas
                 * el WHEN revisa basicamente cada LEFT JOIN para ver cual no dio nulo y da el tipo
                 *
                 * ejemplo
                 * CPU-001 -> procesador
                 *
                 * resultado SQL visualizado (probado en la consola de intellij)
                 * |  | tipo    |
                 *  1  procesador
                 *  */
                String sql_tipo = """
                            SELECT 
                                CASE 
                                    WHEN procesador.codigo_componente IS NOT NULL THEN 'procesador'
                                    WHEN placa_madre.codigo_componente IS NOT NULL THEN 'placa_madre'
                                    WHEN tarjeta_grafica.codigo_componente IS NOT NULL THEN 'tarjeta_grafica'
                                    WHEN memoria_ram.codigo_componente IS NOT NULL THEN 'memoria_ram'
                                END AS tipo
                            FROM componente
                            LEFT JOIN procesador ON componente.codigo_componente = procesador.codigo_componente
                            LEFT JOIN placa_madre ON componente.codigo_componente = placa_madre.codigo_componente
                            LEFT JOIN tarjeta_grafica ON componente.codigo_componente = tarjeta_grafica.codigo_componente
                            LEFT JOIN memoria_ram ON componente.codigo_componente = memoria_ram.codigo_componente
                            WHERE componente.codigo_componente = ?
                        """;
                PreparedStatement ps_tipo = cone.prepareStatement(sql_tipo);
                ps_tipo.setString(1, codigo); // damos el codigo para comparar
                ResultSet rs_tipo = ps_tipo.executeQuery();
                String tipo = "";// ejecutamos un query al ser una consulta que devuelve un conjunto de datos (solo devuelve la tablita con un valor como se ve arriba)
                if (rs_tipo.next()) {
                    tipo =rs_tipo.getString(1); // conseguimos el tipo, no funciona si no lo hacemos asi
                }
                // comparamos con los resultados y damos valores segun tipo
                if (tipo.equalsIgnoreCase("procesador") && (tipo_solicitado.equalsIgnoreCase("todos") || tipo_solicitado.equalsIgnoreCase("procesador"))) {
                    // nota: no pedimos codigo ya que lo tenemos de todos modos
                    String sql_cpu = """
                                SELECT frecuencia_mhz, cantidad_nucleos, socket
                                FROM procesador
                                WHERE codigo_componente = ?
                            """;
                    PreparedStatement ps_cpu = cone.prepareStatement(sql_cpu);
                    ps_cpu.setString(1, codigo);
                    ResultSet rs_cpu = ps_cpu.executeQuery();
                    // ya aca es lo mismo que siempre hemos hecho de obtener, nada nuevo (uso if porque solo es un resultado y lo entiendo mejor asi)
                    if (rs_cpu.next()) {
                        double frecuencia_mhz = rs_cpu.getDouble(1);
                        int cantidad_nucleos = rs_cpu.getInt(2);
                        String socket = rs_cpu.getString(3);

                        // crear objeto y agregar a lista
                        c = new Procesador(codigo, nombre, marca, precio, stock, fecha_lanzamiento, estado, obtenerProveedor(rut_proveedor), frecuencia_mhz, cantidad_nucleos, socket);
                        componentes.add(c);
                    }
                } else if (tipo.equalsIgnoreCase("placa_madre") && (tipo_solicitado.equalsIgnoreCase("todos") || tipo_solicitado.equalsIgnoreCase("placa_madre"))) {
                    String sql_placa = """
                                SELECT socket, tipo_memoria, tamanio
                                FROM placa_madre
                                WHERE codigo_componente = ?
                            """;

                    PreparedStatement ps_placa = cone.prepareStatement(sql_placa);
                    ps_placa.setString(1, codigo);
                    ResultSet rs_placa = ps_placa.executeQuery();
                    if (rs_placa.next()) {
                        String socket = rs_placa.getString(1);
                        String tipo_memoria = rs_placa.getString(2);
                        String tamanio = rs_placa.getString(3);

                        c = new PlacaMadre(codigo, nombre, marca, precio, stock, fecha_lanzamiento, estado, obtenerProveedor(rut_proveedor), socket, tipo_memoria, tamanio);
                        componentes.add(c);
                    }
                } else if (tipo.equalsIgnoreCase("tarjeta_grafica") && (tipo_solicitado.equalsIgnoreCase("todos") || tipo_solicitado.equalsIgnoreCase("tarjeta_grafica"))) {
                    String sql_gpu = """
                                SELECT vram, consumo_mw, interfaz
                                FROM tarjeta_grafica
                                WHERE codigo_componente = ?
                            """;

                    PreparedStatement ps_gpu = cone.prepareStatement(sql_gpu);
                    ps_gpu.setString(1, codigo);
                    ResultSet rs_gpu = ps_gpu.executeQuery();
                    if (rs_gpu.next()) {
                        double vram = rs_gpu.getDouble(1);
                        double consumo_mw = rs_gpu.getDouble(2);
                        String interfaz = rs_gpu.getString(3);

                        c = new TarjetaGrafica(codigo, nombre, marca, precio, stock, fecha_lanzamiento, estado, obtenerProveedor(rut_proveedor), vram, consumo_mw, interfaz);
                        componentes.add(c);
                    }
                } else if (tipo.equalsIgnoreCase("memoria_ram") && (tipo_solicitado.equalsIgnoreCase("todos") || tipo_solicitado.equalsIgnoreCase("memoria_ram"))) {
                    String sql_ram = """
                            SELECT capacidad_gb, velocidad_mhz, tipo_memoria
                            FROM memoria_ram
                            WHERE codigo_componente = ?
                            """;
                    PreparedStatement ps_ram = cone.prepareStatement(sql_ram);
                    ps_ram.setString(1, codigo);
                    ResultSet rs_ram = ps_ram.executeQuery();
                    if (rs_ram.next()) {
                        double capacidad_gb = rs_ram.getDouble(1);
                        double velocidad_mhz = rs_ram.getDouble(2);
                        String tipo_memoria = rs_ram.getString(3);

                        c = new MemoriaRam(codigo, nombre, marca, precio, stock, fecha_lanzamiento, estado, obtenerProveedor(rut_proveedor), capacidad_gb, velocidad_mhz, tipo_memoria);
                        componentes.add(c);
                    }
                }

            }
        } catch (SQLException ex) {
            throw new SQLException("No se pudo obtener los componentes, intente nuevamente más tarde (Error de Base de Datos)");
        }

        return componentes;
    }

    public Componente obtenerComponente (String codigo) throws SQLException {
        Componente c = null;
        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();

            String sql = """
                        SELECT * FROM componente WHERE codigo_componente = ?
                    """;

            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String nombre = rs.getString(2);
                String marca = rs.getString(3);
                double precio = rs.getDouble(4);
                int stock = rs.getInt(5);
                LocalDate fecha_lanzamiento = rs.getDate(6).toLocalDate();
                String estado = rs.getString(7);
                String rut_proveedor = rs.getString(8);

                /* aca la consulta se complica porque hay que considerar las tablas herederas
                 * no quise realizar esta parte con join para hacerlo en el sql de arriba porque realmente no lo entendí a comparación de esta solución
                 * explicacion consulta: basicamente, vamos a seleccionar un caso donde encontraremos alguna coincidencia del codigo en las 4 tablas distintas
                 * entonces cada WHEN significa en cada caso donde se encuentre uno coincidencia (no sea nulo) llamaremos al resultado como el tipo
                 * utilizamos LEFT JOIN para unir la consulta, buscamos el codigo del componente en cada tabla y verificamos el valor que tiene.
                 * las demas tablas q no tienen una coincidencia quedaran como nulas
                 * el WHEN revisa basicamente cada LEFT JOIN para ver cual no dio nulo y da el tipo
                 *
                 * ejemplo
                 * CPU-001 -> procesador
                 *
                 * resultado SQL visualizado (probado en la consola de intellij)
                 * |  | tipo    |
                 *  1  procesador
                 *  */
                String sql_tipo = """
                            SELECT 
                                CASE 
                                    WHEN procesador.codigo_componente IS NOT NULL THEN 'procesador'
                                    WHEN placa_madre.codigo_componente IS NOT NULL THEN 'placa_madre'
                                    WHEN tarjeta_grafica.codigo_componente IS NOT NULL THEN 'tarjeta_grafica'
                                    WHEN memoria_ram.codigo_componente IS NOT NULL THEN 'memoria_ram'
                                END AS tipo
                            FROM componente
                            LEFT JOIN procesador ON componente.codigo_componente = procesador.codigo_componente
                            LEFT JOIN placa_madre ON componente.codigo_componente = placa_madre.codigo_componente
                            LEFT JOIN tarjeta_grafica ON componente.codigo_componente = tarjeta_grafica.codigo_componente
                            LEFT JOIN memoria_ram ON componente.codigo_componente = memoria_ram.codigo_componente
                            WHERE componente.codigo_componente = ?
                        """;
                PreparedStatement ps_tipo = cone.prepareStatement(sql_tipo);
                ps_tipo.setString(1, codigo); // damos el codigo para comparar
                ResultSet rs_tipo = ps_tipo.executeQuery();
                String tipo = "";// ejecutamos un query al ser una consulta que devuelve un conjunto de datos (solo devuelve la tablita con un valor como se ve arriba)
                if (rs_tipo.next()) {
                    tipo = rs_tipo.getString(1); // conseguimos el tipo, no funciona si no lo hacemos asi
                }
                // comparamos con los resultados y damos valores segun tipo
                if (tipo.equalsIgnoreCase("procesador")) {
                    // nota: no pedimos codigo ya que lo tenemos de todos modos
                    String sql_cpu = """
                                SELECT frecuencia_mhz, cantidad_nucleos, socket
                                FROM procesador
                                WHERE codigo_componente = ?
                            """;
                    PreparedStatement ps_cpu = cone.prepareStatement(sql_cpu);
                    ps_cpu.setString(1, codigo);
                    ResultSet rs_cpu = ps_cpu.executeQuery();
                    // ya aca es lo mismo que siempre hemos hecho de obtener, nada nuevo (uso if porque solo es un resultado y lo entiendo mejor asi)
                    if (rs_cpu.next()) {
                        double frecuencia_mhz = rs_cpu.getDouble(1);
                        int cantidad_nucleos = rs_cpu.getInt(2);
                        String socket = rs_cpu.getString(3);

                        // crear objeto y agregar a lista
                        c = new Procesador(codigo, nombre, marca, precio, stock, fecha_lanzamiento, estado, obtenerProveedor(rut_proveedor), frecuencia_mhz, cantidad_nucleos, socket);
                    }
                } else if (tipo.equalsIgnoreCase("placa_madre")) {
                    String sql_placa = """
                                SELECT socket, tipo_memoria, tamanio
                                FROM placa_madre
                                WHERE codigo_componente = ?
                            """;

                    PreparedStatement ps_placa = cone.prepareStatement(sql_placa);
                    ps_placa.setString(1, codigo);
                    ResultSet rs_placa = ps_placa.executeQuery();
                    if (rs_placa.next()) {
                        String socket = rs_placa.getString(1);
                        String tipo_memoria = rs_placa.getString(2);
                        String tamanio = rs_placa.getString(3);

                        c = new PlacaMadre(codigo, nombre, marca, precio, stock, fecha_lanzamiento, estado, obtenerProveedor(rut_proveedor), socket, tipo_memoria, tamanio);
                    }
                } else if (tipo.equalsIgnoreCase("tarjeta_grafica")) {
                    String sql_gpu = """
                                SELECT vram, consumo_mw, interfaz
                                FROM tarjeta_grafica
                                WHERE codigo_componente = ?
                            """;

                    PreparedStatement ps_gpu = cone.prepareStatement(sql_gpu);
                    ps_gpu.setString(1, codigo);
                    ResultSet rs_gpu = ps_gpu.executeQuery();
                    if (rs_gpu.next()) {
                        double vram = rs_gpu.getDouble(1);
                        double consumo_mw = rs_gpu.getDouble(2);
                        String interfaz = rs_gpu.getString(3);

                        c = new TarjetaGrafica(codigo, nombre, marca, precio, stock, fecha_lanzamiento, estado, obtenerProveedor(rut_proveedor), vram, consumo_mw, interfaz);
                    }
                } else if (tipo.equalsIgnoreCase("memoria_ram")) {
                    String sql_ram = """
                            SELECT capacidad_gb, velocidad_mhz, tipo_memoria
                            FROM memoria_ram
                            WHERE codigo_componente = ?
                            """;
                    PreparedStatement ps_ram = cone.prepareStatement(sql_ram);
                    ps_ram.setString(1, codigo);
                    ResultSet rs_ram = ps_ram.executeQuery();
                    if (rs_ram.next()) {
                        double capacidad_gb = rs_ram.getDouble(1);
                        double velocidad_mhz = rs_ram.getDouble(2);
                        String tipo_memoria = rs_ram.getString(3);

                        c = new MemoriaRam(codigo, nombre, marca, precio, stock, fecha_lanzamiento, estado, obtenerProveedor(rut_proveedor), capacidad_gb, velocidad_mhz, tipo_memoria);
                    }
                }

            }
        } catch (SQLException ex) {
            throw new SQLException("No se pudo obtener los componentes, intente nuevamente más tarde (Error de Base de Datos)");
        }

        return c;
    }

    private void revertirTransaccion(Connection cone, SQLException error) {
        // El rollback se intenta también cuando commit o una escritura fallan, evitando dejar solo parte de la operación.
        if (cone != null) {
            try {
                cone.rollback();
            } catch (SQLException errorReversion) {
                // Se conserva el error original y se adjunta el fallo del rollback sin ocultar la causa inicial.
                error.addSuppressed(errorReversion);
            }
        }
    }


    // validaciones (variante R3)
    // limites por tipo de componente (en ficha): 10 cpu, 10 placas, 10 gpu y 15 ram
    // entiendase activo como ingresado, en revision o disponible. vendido no se considera como un componente activo
    private int contarComponentesActivos(Componente c) throws SQLException {
        int cantidad = 0;

        try (Conexion conexion = new Conexion()) {
            Connection cone = conexion.getCone();
            String tipo = "";

            // aca sacamos el tipo para ver que tabla consultamos
            if (c instanceof Procesador) {
                tipo = "procesador";
            } else if (c instanceof PlacaMadre) {
                tipo = "placa_madre";
            } else if (c instanceof TarjetaGrafica) {
                tipo = "tarjeta_grafica";
            } else if (c instanceof MemoriaRam) {
                tipo = "memoria_ram";
            }

            // la consulta es basicamente, contar los resultados comparando el atributo estado del padre con los descendientes
            // %s tabla es para pasar la tabla con el string format, insertarla en el string y el tabla al lado es para hacerla variable en la misma consulta
            /*
             * R3 limita registros activos por subtipo, no unidades de stock.
             * Al modificar se excluye el mismo código; de lo contrario, al llegar
             * al máximo el componente editado se contaría como si fuera uno nuevo.
             * En una creación, ese código todavía no existe y el conteo no cambia.
             */
            String sql = String.format("""
                SELECT COUNT(*)
                FROM %s tabla
                INNER JOIN componente c ON tabla.codigo_componente = c.codigo_componente
                WHERE c.estado <> 'VENDIDO' AND c.codigo_componente <> ?
            """, tipo);

            PreparedStatement ps = cone.prepareStatement(sql);
            ps.setString(1, c.getCodigo());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                cantidad = rs.getInt(1);
            } //Cambie, debido a que me daba error al intentar agregar, dandome como falla de bases de datos

        } catch (Exception e) {
            throw new SQLException("Hubo un error al revisa los componentes necesarios (Error de base de datos");
        }

        return cantidad;
    }

    // metodo agregado para no tener que escribirlo dos veces en los dos metodos
    private boolean cumpleRestriccionActivo(Componente c) throws SQLException {
        boolean resp = false;

        try {
            int cantidad = contarComponentesActivos(c);

            if (c instanceof Procesador) {
                if (cantidad < 10) {
                    resp = true;
                }
            } else if (c instanceof PlacaMadre) {
                if (cantidad < 10) {
                    resp = true;
                }
            } else if (c instanceof TarjetaGrafica) {
                if (cantidad < 10) {
                    resp = true;
                }
            } else if (c instanceof MemoriaRam) {
                if (cantidad < 15) {
                    resp = true;
                }
            }
        } catch (SQLException ex) {
            throw new SQLException( ex.getMessage() ); // el mensaje se define antes en el metodo de arriba
        }

        return resp;
    }
}