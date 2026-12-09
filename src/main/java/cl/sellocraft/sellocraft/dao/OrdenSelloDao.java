package cl.sellocraft.sellocraft.dao;

import cl.sellocraft.sellocraft.config.ConexionBDD;
import cl.sellocraft.sellocraft.model.Comprador;
import cl.sellocraft.sellocraft.model.OrdenSello;
import cl.sellocraft.sellocraft.model.SelloAutomatico;
import cl.sellocraft.sellocraft.model.SelloManual;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenSelloDao implements IntSello{

    private static Connection cone;

    public OrdenSelloDao() {
        cone= ConexionBDD.conectar();
    }

    @Override
    public boolean agregar(OrdenSello orden) {
        try {
            String sql="INSERT INTO orden_sello (codigo,tipo,descripcion,cantidad_unidades,estado,id_comprador) VALUES (?,?,?,?,?,?) ";
            try (PreparedStatement pstm=cone.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);){
                pstm.setString(1, orden.getCodigo());
                pstm.setString(2, orden.getTipo());
                pstm.setString(3, orden.getDescripcion());
                pstm.setInt(4, orden.getCantidadUnidades());
                pstm.setString(5, orden.getEstado());
                pstm.setInt(6,orden.getComprador().getId());

                int filas=pstm.executeUpdate();//filas afectadas/guardadas y si es 0, es porque falla
                try(ResultSet rs=pstm.getGeneratedKeys()) { //con esto todo se cierra automaticamente
                    if (rs.next()){
                        int id=rs.getInt(1);
                        if (orden instanceof SelloAutomatico){
                            String sqlSA="INSERT INTO sello_automatico VALUES (?,?,?)";

                            //asegura que este preparedstatement secundario tambien se cierre solo
                            try (PreparedStatement pstmSA=cone.prepareStatement(sqlSA)){
                                pstmSA.setInt(1,id);
                                pstmSA.setString(2,((SelloAutomatico)orden).getTamano());
                                pstmSA.setString(3,((SelloAutomatico)orden).getTinta());
                                pstmSA.executeUpdate();
                            }
                        } else if (orden instanceof SelloManual) {
                            String sqlMA="INSERT INTO sello_manual VALUES (?,?,?)";
                            try(PreparedStatement pstmMA= cone.prepareStatement(sqlMA);) {
                                pstmMA.setInt(1,id);
                                pstmMA.setInt(2,((SelloManual)orden).getCaracteres());
                                pstmMA.setString(3,((SelloManual)orden).getMaterial());
                                pstmMA.executeUpdate();
                            }
                        }
                        //Confirma true solo si efectivamente se afecto al menos 1 fila en la base de datos
                        return filas>0;
                    }
                    return false;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean actualizar(OrdenSello nvo_orden) {
        return false;
    }

    @Override
    public boolean eliminar(int id) {
        return false;
    }

    @Override
    public List<Comprador> listarCompradores() {
        return List.of();
    }

    @Override
    public Comprador buscarComprador(String codigo) {
        return null;
    }

    @Override
    public Comprador agregarComprador(Comprador comprador) {
        return null;
    }

    @Override
    public void cerrarConexion() {

    }

    private SelloAutomatico buscarSelloAutomatico(int id, String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador){
        String sqlSA="SELECT * FROM sello_automatico WHERE id_orden =?";
        try(PreparedStatement pstmSA=cone.prepareStatement(sqlSA)) {
            pstmSA.setInt(1,id);
            try (ResultSet rs=pstmSA.executeQuery()){
                if (rs.next()){
                    String tamano=rs.getString(2);
                    String tinta=rs.getString(3);
                    SelloAutomatico se=new SelloAutomatico(codigo,descripcion,cantidadUnidades,estado,comprador,tamano,tinta);
                    se.setId(id);
                    return se;
                }

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    private SelloManual buscarSelloManual (int id, String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador){
        String sqlMA="SELECT * FROM sello_manual WHERE id_orden =?";
        try(PreparedStatement pstmMA=cone.prepareStatement(sqlMA)) {
            pstmMA.setInt(1,id);
            try (ResultSet rs=pstmMA.executeQuery()){
                if (rs.next()){
                    int caracter=rs.getInt(2);
                    String material=rs.getString(3);
                    SelloManual ma=new SelloManual(codigo,descripcion,cantidadUnidades,estado,comprador,caracter, material);
                    ma.setId(id);
                    return ma;
                }

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    private Comprador buscarComprador(int idComprador){
        String sqlCO="SELECT * FROM comprador WHERE id_comprador=?";
        try(PreparedStatement pstmCO=cone.prepareStatement(sqlCO)) {
            pstmCO.setInt(1,idComprador);
            try (ResultSet rs=pstmCO.executeQuery()){
                if (rs.next()){
                    String codigo=rs.getString(2);
                    String nombre=rs.getString(3);
                    String correo=rs.getString(4);
                    Comprador co=new Comprador(idComprador,codigo,nombre,correo);
                    co.setId(idComprador);
                    return  co;
                }

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public List<OrdenSello> listar() {
        List<OrdenSello>lista=new ArrayList<>();
        try {
            String sql="SELECT * FROM orden_sello order by id_orden";
            try(PreparedStatement pstm=cone.prepareStatement(sql);ResultSet rs=pstm.executeQuery()) { //garantizar liberación de Connection, PreparedStatement y ResultSet
                while (rs.next()){
                    int id=rs.getInt(1);
                    String codigo=rs.getString(2);
                    String tipo=rs.getString(3);
                    String descripcion=rs.getString(4);
                    int cantidadUnidades=rs.getInt(5);
                    String estado=rs.getString(6);
                    int idComprador=rs.getInt(7);

                    Comprador comprador=buscarComprador(idComprador);//lo que hace esa linea es darle a entender a la maquina que ese id es del objeto comprador

                    if (tipo.equals("SelloAutomatico")){
                        SelloAutomatico sa=buscarSelloAutomatico(id,codigo,descripcion,cantidadUnidades,estado,comprador);
                        lista.add(sa);
                    } else if (tipo.equals("SelloManual")) {
                        SelloManual sm=buscarSelloManual(id,codigo,descripcion,cantidadUnidades,estado,comprador);
                        lista.add(sm);
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    //buscador por código
    @Override
    public OrdenSello buscar(String codigo) {
        OrdenSello ordenSello=null;
        try {
            String sql="SELECT * FROM orden_sello WHERE codigo=?";
            try(PreparedStatement pstm = cone.prepareStatement(sql)) {
                pstm.setString(1,codigo);
                try (ResultSet rs = pstm.executeQuery()){
                    if (rs.next()){
                        int id=rs.getInt(1);
                        String cod=rs.getString(2);
                        String tipo=rs.getString(3);
                        String descripcion=rs.getString(4);
                        int cantidadUnidades=rs.getInt(5);
                        String estado=rs.getString(6);
                        int idComprador=rs.getInt(7);
                        Comprador comprador=buscarComprador(idComprador);
                        if (tipo.equals("SelloAutomatico")){
                            ordenSello=buscarSelloAutomatico(id,codigo,descripcion,cantidadUnidades,estado,comprador);
                        } else if (tipo.equals("SelloManual")) {
                            ordenSello=buscarSelloManual(id,codigo,descripcion,cantidadUnidades,estado,comprador);

                        }
                    }

                }

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return ordenSello;
    }

    @Override
    public List<OrdenSello> buscar(Comprador comprador) {
        return List.of();
    }
}
