package cl.sellocraft.sellocraft.model;

public class Comprador {
    private int id;
    private String codigo;
    private String nombre;
    private String correo;

    public Comprador() {
    }

    public Comprador(int id, String codigo, String nombre, String correo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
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
        if (codigo == null) {
            throw new IllegalArgumentException("El código del comprador no puede ser nulo.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (limpio.length() != 8 || !limpio.startsWith("ENT-")) {
            throw new IllegalArgumentException("El código del comprador debe tener formato ENT-0001.");
        }
        try {
            int numero = Integer.parseInt(limpio.substring(4));
            if (numero < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los últimos 4 caracteres deben ser números (ej: ENT-0001).");
        }
        this.codigo = limpio;
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del comprador no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }


    //Nadie puede guardar un correo vacio, con espacios o mal escrito
    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty() || correo.contains(" ")) {
            throw new IllegalArgumentException("El correo no puede estar vacío ni tener espacios.");
        }
        String limpio = correo.trim();//borra los espacios en blanco que se hayan colado al principio o al final.
        int arroba = limpio.indexOf('@');//recorre el texto y te entrega el número de posición(int) donde aparece el @
        int punto = limpio.indexOf('.', arroba);//Busca '.' pero empieza a buscar desde la posición (arroba) en adelante


                        //verifica si hay otro arroba || que almenos una letra entre el @ y el '.'|| que el punto no sea el último carcater
        if (arroba <= 0 || arroba != limpio.lastIndexOf('@') || punto <= arroba + 1  || punto == limpio.length() - 1) {
            throw new IllegalArgumentException("El correo debe tener un formato válido (ej: nombre@dominio.cl).");
        }
        this.correo = limpio;
    }


    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}