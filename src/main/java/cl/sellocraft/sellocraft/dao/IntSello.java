package cl.sellocraft.sellocraft.dao;

import cl.sellocraft.sellocraft.model.Comprador;
import cl.sellocraft.sellocraft.model.OrdenSello;

import java.util.List;

public interface IntSello {
    //implementacion para sello
    List<OrdenSello> listar();
    OrdenSello buscar (String codigo);

    //permite obtener todas las solicitudes de sellos que pertenecen a un comprador específico
    List<OrdenSello>buscar(Comprador comprador);//sobrecarga pertinente

    boolean agregar(OrdenSello orden);
    boolean actualizar (OrdenSello nvo_orden);
    boolean eliminar(int id);

    //implementacion para comprador

    List<Comprador>listarCompradores();//lista para compradores
    Comprador buscarComprador(String codigo);
    Comprador agregarComprador(Comprador comprador);

    //cierre de conexion
    void cerrarConexion();
}
