package cl.sellocraft.sellocraft.model;

public class SelloAutomatico extends OrdenSello {
    private static final int TARIFA_PEQUENO = 2000;
    private static final int TARIFA_GRANDE = 3500;
    private static final int RECARGO_NEGRA = 0;
    private static final int RECARGO_COLOR = 500;


    private String tamano;
    private String tinta;

    public SelloAutomatico() {
    }

    @Override
    public int calcularValor() {
        return 0;
    }

    @Override
    public String getTipo() {
        return "";
    }

    public SelloAutomatico(String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador, String tamano, String tinta) {
        super(codigo, descripcion, cantidadUnidades, estado, comprador);
        this.tamano = tamano;
        this.tinta = tinta;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano == null) {
            throw new IllegalArgumentException("Debe seleccionar un tamaño (pequeño o grande).");
        }
        String t = tamano.trim().toLowerCase();
        if (!t.equals("pequeño") && !t.equals("pequeno") && !t.equals("grande")) {
            throw new IllegalArgumentException("El tamaño debe ser pequeño o grande.");
        }
        this.tamano = t.equals("pequeno") ? "pequeño" : t;
    }

    public String getTinta() {
        return tinta;
    }

    public void setTinta(String tinta) {
        if (tinta == null) {
            throw new IllegalArgumentException("Debe seleccionar una tinta (negra o color).");
        }
        String ti = tinta.trim().toLowerCase();
        if (!ti.equals("negra") && !ti.equals("color")) {
            throw new IllegalArgumentException("La tinta debe ser negra o color.");
        }
        this.tinta = ti;
    }

    @Override
    public String obtenerResumen() {
        return "";
    }
}
