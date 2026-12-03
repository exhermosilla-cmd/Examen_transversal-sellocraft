package cl.sellocraft.sellocraft.model;

public abstract class OrdenSello implements Resumible {
    private int id;
    private String codigo;
    private String descripcion;
    private int cantidadUnidades;
    private String estado;
    private Comprador comprador;

    protected OrdenSello() {
    }

    public OrdenSello(String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadUnidades(cantidadUnidades);
        setEstado(estado);
        setComprador(comprador);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().length() != 8 || !codigo.trim().toUpperCase().startsWith("SEL-")) {
            throw new IllegalArgumentException("El código del sello debe tener formato SEL-0001.");
        }
        String limpio = codigo.trim().toUpperCase();
        try {
            if (Integer.parseInt(limpio.substring(4)) < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los últimos 4 caracteres deben ser números (ej: SEL-0001).");
        }
        this.codigo = limpio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public void setCantidadUnidades(int cantidadUnidades) {
        if (cantidadUnidades < 1 || cantidadUnidades > 100) {
            throw new IllegalArgumentException("La cantidad de unidades debe estar entre 1 y 100.");
        }
        this.cantidadUnidades = cantidadUnidades;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || (!estado.equals("Pendiente") && !estado.equals("En proceso") && !estado.equals("Finalizada"))) {
            throw new IllegalArgumentException("El estado debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }


    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) {
        if (comprador == null) {
            throw new IllegalArgumentException("Debe asociar un comprador válido a la solicitud.");
        }
        this.comprador = comprador;
    }


    //creamos los metodos para completarlas en las sublcases (SelloManual/SelloAutomatico)
    public abstract int calcularValor();

    public abstract String getTipo();


    @Override
    public String toString() {
        return codigo + " (" + getTipo() + ") - " + estado;
    }
}