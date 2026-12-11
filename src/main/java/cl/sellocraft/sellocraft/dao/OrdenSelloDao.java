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
            try ( PreparedStatement pstm=cone.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);){//con esto podemos podemos asegurar que la llave sea
                                                                                                        // unica ya que se incrementa automaticamente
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


    //buscar por comprador
    @Override
    public List<OrdenSello> buscar(Comprador comprador) {
        List<OrdenSello>lista=new ArrayList<>();
        try {
            String sql="SELECT * FROM orden_sello WHERE id_comprador=? ORDER BY id_orden";
            try (PreparedStatement pstm= cone.prepareStatement(sql)){
                pstm.setInt(1, comprador.getId());
                try (ResultSet rs=pstm.executeQuery()){
                    while (rs.next()){
                        int id=rs.getInt(1);
                        String codigo=rs.getString(2);
                        String tipo = rs.getString(3);
                        String descripcion=rs.getString(4);
                        int cantidadUnidades=rs.getInt(5);
                        String estado=rs.getString(6);

                        if (tipo.equals("SelloAutomatico")){
                            SelloAutomatico sa=buscarSelloAutomatico(id,codigo,descripcion,cantidadUnidades,estado,comprador);
                            lista.add(sa);
                        } else if (tipo.equals("SelloManual")) {
                            SelloManual sm=buscarSelloManual(id,codigo,descripcion,cantidadUnidades,estado,comprador);
                            lista.add(sm);
                        }
                    }
                }
            }
            return lista;
        }catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }



    @Override
    public boolean actualizar(OrdenSello nvo_orden) {
        try {
            String sql = "UPDATE orden_sello SET descripcion = ?, cantidad_unidades = ?, estado = ?, id_comprador = ? WHERE id_orden = ?";
            try (PreparedStatement pstm= cone.prepareStatement(sql)){
                pstm.setString(1,nvo_orden.getDescripcion());
                pstm.setInt(2,nvo_orden.getCantidadUnidades());
                pstm.setString(3,nvo_orden.getEstado());
                pstm.setInt(4,nvo_orden.getComprador().getId());
                pstm.setInt(5,nvo_orden.getId());
                cone.setAutoCommit(false);
                int cantidad_filas= pstm.executeUpdate();
                if (nvo_orden instanceof SelloAutomatico){
                    String sqlSA="UPDATE sello_automatico SET tamano=?, tinta=? WHERE id_orden=? ";
                    try (PreparedStatement pstmSA=cone.prepareStatement(sqlSA)){
                        pstmSA.setString(1,((SelloAutomatico)nvo_orden).getTamano());
                        pstmSA.setString(2,((SelloAutomatico)nvo_orden).getTinta());
                        pstmSA.setInt(3,nvo_orden.getId());
                        pstmSA.executeUpdate();
                    }
                } else if (nvo_orden instanceof  SelloManual) {
                    String sqlSM="UPDATE sello_manual SET caracteres=?, material=? WHERE id_orden=?";
                    try (PreparedStatement pstmSM=cone.prepareStatement(sqlSM)){
                        pstmSM.setInt(1,((SelloManual)nvo_orden).getCaracteres());
                        pstmSM.setString(2,((SelloManual)nvo_orden).getMaterial());
                        pstmSM.setInt(3,nvo_orden.getId());
                        pstmSM.executeUpdate();
                    }
                }
                cone.commit();
                cone.setAutoCommit(true);
                return  cantidad_filas>0;
            }
        }catch (SQLException e) {
            try {
                cone.rollback();//deshacer los cambios de una transacción en la base de datos cuando ocurre un error
                cone.setAutoCommit(true);
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql ="DELETE FROM orden_sello WHERE id_orden=?";
        try(PreparedStatement pstm= cone.prepareStatement(sql)){
            pstm.setInt(1,id);
            int filasBorradas= pstm.executeUpdate();
            return filasBorradas>0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Comprador> listarCompradores() {
        List<Comprador> listaComprador=new ArrayList<>();
        String sql="SELECT * FROM comprador ORDER BY codigo";
        try(PreparedStatement pstm=cone.prepareStatement(sql);ResultSet rs=pstm.executeQuery()) {
            while (rs.next()){
                int id_comp=rs.getInt(1);
                String codigo=rs.getString(2);
                String nombre=rs.getString(3);
                String correo=rs.getString(4);
                Comprador co=new Comprador(id_comp,codigo,nombre,correo);
                co.setId(id_comp);
                listaComprador.add(co);
            }
            return listaComprador;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Comprador buscarComprador(String codigo) {
        String sqlCO="SELECT * FROM comprador WHERE codigo=?";
        try(PreparedStatement pstmCO=cone.prepareStatement(sqlCO)) {
            pstmCO.setString(1,codigo);
            try (ResultSet rs=pstmCO.executeQuery()){
                if (rs.next()){
                    int idComprador=rs.getInt(1);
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
    public Comprador agregarComprador(Comprador comprador) {
        String sql="INSERT INTO comprador (codigo, nombre, correo) VALUES (?,?,?)";
        try (PreparedStatement pstm=cone.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            pstm.setString(1,comprador.getCodigo());
            pstm.setString(2,comprador.getNombre());
            pstm.setString(3,comprador.getCorreo());
            pstm.executeUpdate();
            try (ResultSet rs=pstm.getGeneratedKeys()){
                if (rs.next()){
                    int idGenerado=rs.getInt(1);
                    comprador.setId(idGenerado);
                    return comprador;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public void cerrarConexion() {
        ConexionBDD.cerrar(cone);
        cone = null;
    }
}
