package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.conexion.ConexionBD;
import cl.duoc.maquinaria.model.CargadorFrontal;
import cl.duoc.maquinaria.model.Excavadora;
import cl.duoc.maquinaria.model.Maquina;

import java.sql.*;

import java.util.ArrayList;
import java.util.List;

public class MaquinaMysqlDAO implements MaquinaDAO {

    private static final int EXCAVADORA = 1;
    private static final int CARGADOR_FRONTAL = 2;


    @Override
    public List<Maquina> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, id_tipo, codigo, horas_uso, potencia, peso_toneladas,
                       mantencion_al_dia, certificacion, capacidad_balde
                FROM maquina ORDER BY id
                """;

        List<Maquina> maquinas = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                maquinas.add(leerMaquina(filas));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar las máquinas", e);
        }
        return maquinas;
    }

    @Override
    public void insertar(Maquina maquina) throws PersistenciaException {

        String sql = """                
                INSERT INTO maquina(id_tipo,codigo,horas_uso,potencia,peso_toneladas,
                                    mantencion_al_dia,certificacion,capacidad_balde)
                VALUES (?,?,?,?,?,?,?,?)   
                """;

        try(
                Connection conexion = ConexionBD.getConnection();
                PreparedStatement sentencia = conexion.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
                ){
                asignarDatos(sentencia, maquina);
                sentencia.executeUpdate();
                try(ResultSet claves = sentencia.getGeneratedKeys()) {
                    if(!claves.next()) {
                        throw new PersistenciaException("No se ha encontrado ningun maquina");
                    }
                    maquina.setId(claves.getInt(1));
                }

        }catch (SQLException e){
            throw error("Insertar maquina",e);
        }

    }


    @Override
    public void actualizar(Maquina maquina) throws PersistenciaException {
        String sql = """
                UPDATE maquina
                SET id_tipo = ? , codigo = ?, horas_uso = ? , potencia = ? , peso_toneladas = ? ,
                    mantencion_al_dia = ? , certificacion = ? , capacidad_balde = ?
                WHERE id = ?
                """;

        try(
                Connection conexion = ConexionBD.getConnection();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ){

            asignarDatos(sentencia, maquina);
            sentencia.setInt(9, maquina.getId());

            if(sentencia.executeUpdate() == 0){
                throw new PersistenciaException("No se ha encontrado la maquina");
            }

        }catch (SQLException e){
            throw error("Actualizar maquina",e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM maquina WHERE id = ?";
        try(
                Connection conexion = ConexionBD.getConnection();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ){
            sentencia.setInt(1, id);
            if(sentencia.executeUpdate() == 0){
                throw new PersistenciaException("No se ha encontrado la maquina");
            }

        }catch (SQLException e){
            throw error("Eliminar maquina",e);
        }
    }

    private PersistenciaException error(String operacion,Exception causa){
        String ayuda = "Ayuda en los datos y configuracion de MySQl";
        if(causa instanceof SQLException sql && sql.getSQLState() != null){
            ayuda = "No hay conexion con MySql. Verifica que este iniciadop en Laragon";
        }
        return new PersistenciaException("No se pudo " + operacion + ". " + ayuda, causa);
    }

    private Maquina leerMaquina(ResultSet fila) throws SQLException{
        String codigo = fila.getString("codigo");
        int horas = fila.getInt("horas_uso");
        double potencia = fila.getDouble("potencia");
        Maquina maquina = switch (fila.getInt("id_tipo")) {
            case EXCAVADORA -> new Excavadora(codigo, horas, potencia, fila.getDouble("peso_toneladas"),
                    fila.getBoolean("mantencion_al_dia"), fila.getBoolean("certificacion"));
            case CARGADOR_FRONTAL -> new CargadorFrontal(codigo, horas, potencia,
                    fila.getDouble("capacidad_balde"));
            default -> throw new SQLException("Tipo de máquina fuera del catálogo esperado.");
        };
        maquina.setId(fila.getInt("id"));
        return maquina;
    }


    private void asignarDatos(PreparedStatement sentencia,Maquina maquina) throws SQLException{
        sentencia.setString(2, maquina.getCodigo());
        sentencia.setInt(3,maquina.getHorasUso());
        sentencia.setDouble(4,maquina.getPotencia());

        if(maquina instanceof Excavadora excavadora){
            sentencia.setInt(1,EXCAVADORA);
            sentencia.setDouble(5,excavadora.getPesoToneladas());
            sentencia.setBoolean(6,excavadora.isMantencionAlDia());
            sentencia.setBoolean(7,excavadora.isCertificacion());
            sentencia.setNull(8,Types.DECIMAL);
        }else if(maquina instanceof CargadorFrontal cargador){
            sentencia.setInt(1,CARGADOR_FRONTAL);
            sentencia.setNull(5,Types.DECIMAL);
            sentencia.setNull(6,Types.BOOLEAN);
            sentencia.setNull(7,Types.BOOLEAN);
            sentencia.setDouble(8,cargador.getCapacidadBalde());
        }else{
            throw new SQLException("Tipo de maquina fuera del catalogo esperado");
        }

    }

}
