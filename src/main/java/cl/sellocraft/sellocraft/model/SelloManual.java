package cl.sellocraft.sellocraft.model;

public class SelloManual extends OrdenSello{
    private static final int TARIFA_GOMA = 50;
    private static final int TARIFA_POLIMERO = 150;

    private int caracteres;
    private String material;

    public SelloManual() {
    }

    public SelloManual(String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador, int caracteres, String material) {
        super(codigo, descripcion, cantidadUnidades, estado, comprador);
        setCaracteres(caracteres);
        setMaterial(material);
    }


    public int getCaracteres() {
        return caracteres;
    }

    public void setCaracteres(int caracteres) {
        if (caracteres < 1 || caracteres > 500) {
            throw new IllegalArgumentException("La cantidad de caracteres debe estar entre 1 y 500.");
        }
        this.caracteres = caracteres;
    }


    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material == null) {
            throw new IllegalArgumentException("Debe seleccionar un material (goma o polímero).");
        }
        String m = material.trim().toLowerCase();
        if (!m.equals("goma") && !m.equals("polímero") && !m.equals("polimero")) {
            throw new IllegalArgumentException("El material debe ser goma o polímero.");
        }
        this.material = m.equals("polimero") ? "polímero" : m;
    }

    //metodos de la clase abstracta
    @Override
    public int calcularValor() {
        int tarifa = material.equals("goma") ? TARIFA_GOMA : TARIFA_POLIMERO;//pregunta si es goma o polimero, luego de eso le agrega el precio
        return getCantidadUnidades() * caracteres * tarifa;//lo multiplica por los caracteres
    }

    //usaremos para el dao
    @Override
    public String getTipo() {
        return "SelloManual";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | SelloManual: " + getCantidadUnidades() + " unid., " + caracteres + " caracteres, material " + material + " -> Total $" + calcularValor();
    }
}
