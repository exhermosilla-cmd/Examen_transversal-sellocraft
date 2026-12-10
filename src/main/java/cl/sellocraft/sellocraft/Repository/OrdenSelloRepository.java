package cl.sellocraft.sellocraft.Repository;

import cl.sellocraft.sellocraft.dao.IntSello;
import cl.sellocraft.sellocraft.model.Comprador;
import cl.sellocraft.sellocraft.model.OrdenSello;

import java.util.List;

public class OrdenSelloRepository {

    private IntSello dao;

    public OrdenSelloRepository(IntSello dao) {
        this.dao = dao;
    }

    // Solicitudes

    public List<OrdenSello> listar() {
        return dao.listar();
    }

    public OrdenSello buscar(String codigo) {
        return dao.buscar(codigo);
    }

    public List<OrdenSello> buscar(Comprador comprador) {
        return dao.buscar(comprador);
    }

    public boolean agregar(OrdenSello orden) {
        return dao.agregar(orden);
    }

    public boolean actualizar(OrdenSello orden) {
        return dao.actualizar(orden);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    //  Compradores

    public List<Comprador> listarCompradores() {
        return dao.listarCompradores();
    }

    public Comprador buscarComprador(String codigo) {
        return dao.buscarComprador(codigo);
    }

    public Comprador agregarComprador(Comprador comprador) {
        return dao.agregarComprador(comprador);
    }


    //conexion
    public void cerrarConexion() {
        dao.cerrarConexion();
    }
}
