package cl.sellocraft.sellocraft.controller;

import cl.sellocraft.sellocraft.Repository.OrdenSelloRepository;
import cl.sellocraft.sellocraft.model.Comprador;
import cl.sellocraft.sellocraft.model.OrdenSello;
import cl.sellocraft.sellocraft.model.SelloAutomatico;
import cl.sellocraft.sellocraft.model.SelloManual;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class FormularioController {
    private static final String TIPO_MANUAL = "SelloManual";
    private static final String TIPO_AUTOMATICO = "SelloAutomatico";

    private static final String ESTADO_PENDIENTE = "Pendiente";
    private static final String ESTADO_EN_PROCESO = "En proceso";
    private static final String ESTADO_FINALIZADA = "Finalizada";

    // R3: máximo de solicitudes activas (las Finalizadas no cuentan) por tipo
    private static final int LIMITE_ACTIVAS_MANUAL = 10;
    private static final int LIMITE_ACTIVAS_AUTOMATICO = 8;

    // Datos comunes
    @FXML
    private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbEstado;
    // Campos de SelloManual
    @FXML private TextField txtCaracteres;
    @FXML private ComboBox<String> cmbMaterial;

    // Campos de SelloAutomatico
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbTinta;

    // Comprador
    @FXML private RadioButton rbExistente;
    @FXML private RadioButton rbNuevo;
    @FXML private ComboBox<Comprador> cmbComprador;
    @FXML private TextField txtCompCodigo;
    @FXML private TextField txtCompNombre;
    @FXML private TextField txtCompCorreo;

    // Botones
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    // Acceso a datos que recibe desde el controlador principal
    private OrdenSelloRepository repositorio;

    // Solicitud que se está editando; es null cuando se está registrando una nueva
    private OrdenSello ordenEnEdicion;

    // Resultado que el controlador principal consulta cuando se cierra esta ventana
    private OrdenSello ordenGuardada;
    private boolean guardado;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_MANUAL, TIPO_AUTOMATICO));
        cmbEstado.setItems(FXCollections.observableArrayList(ESTADO_PENDIENTE, ESTADO_EN_PROCESO, ESTADO_FINALIZADA));
        cmbMaterial.setItems(FXCollections.observableArrayList("goma", "polímero"));
        cmbTamano.setItems(FXCollections.observableArrayList("pequeño", "grande"));
        cmbTinta.setItems(FXCollections.observableArrayList("negra", "color"));

        // RF6: al cambiar el tipo se habilitan solo sus campos
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        // Alterna entre comprador existente y comprador nuevo
        rbNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarModoComprador());

        actualizarCamposPorTipo();
        actualizarModoComprador();
    }


    public void configurar(OrdenSelloRepository repositorio, OrdenSello orden) {
        this.repositorio = repositorio;
        this.ordenEnEdicion = orden;

        cargarCompradores();
        if (orden == null) {
            prepararRegistro();
        } else {
            prepararEdicion(orden);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    public OrdenSello getOrdenGuardada() {
        return ordenGuardada;
    }

    // Preparación del formulario

    private void cargarCompradores() {
        try {
            List<Comprador> compradores = repositorio.listarCompradores();
            cmbComprador.setItems(FXCollections.observableArrayList(compradores));
        } catch (RuntimeException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo leer la lista de compradores.\n" + detalle(e));
        }
    }

    private void prepararRegistro() {
        lblTitulo.setText("Registrar solicitud");
        btnGuardar.setText("Registrar");
        cmbEstado.setValue(ESTADO_PENDIENTE); // C6: toda solicitud nueva parte en Pendiente
        cmbEstado.setDisable(true);
    }

    private void prepararEdicion(OrdenSello orden) {
        lblTitulo.setText("Editar solicitud " + orden.getCodigo());
        btnGuardar.setText("Guardar cambios");

        // C5: el código no se puede cambiar. El tipo tampoco, porque cambia las tablas donde se guarda.
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(orden.getTipo());
        cmbTipo.setDisable(true);

        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadUnidades()));
        cmbEstado.setValue(orden.getEstado());

        if (orden instanceof SelloManual manual) {
            txtCaracteres.setText(String.valueOf(manual.getCaracteres()));
            cmbMaterial.setValue(manual.getMaterial());
        } else if (orden instanceof SelloAutomatico automatico) {
            cmbTamano.setValue(automatico.getTamano());
            cmbTinta.setValue(automatico.getTinta());
        }

        // Dejar seleccionado en la lista al comprador que ya tiene la solicitud
        for (Comprador c : cmbComprador.getItems()) {
            if (orden.getComprador() != null && c.getId() == orden.getComprador().getId()) {
                cmbComprador.setValue(c);
            }
        }
    }

    // RF6: habilita solo los campos del tipo seleccionado y limpia los del otro tipo.
    private void actualizarCamposPorTipo() {
        boolean esManual = TIPO_MANUAL.equals(cmbTipo.getValue());
        boolean esAutomatico = TIPO_AUTOMATICO.equals(cmbTipo.getValue());

        txtCaracteres.setDisable(!esManual);
        cmbMaterial.setDisable(!esManual);
        cmbTamano.setDisable(!esAutomatico);
        cmbTinta.setDisable(!esAutomatico);

        if (!esManual) {
            txtCaracteres.clear();
            cmbMaterial.setValue(null);
        }
        if (!esAutomatico) {
            cmbTamano.setValue(null);
            cmbTinta.setValue(null);
        }
    }

    //Con "comprador nuevo" se escriben sus datos; con "existente" se elige de la lista
    private void actualizarModoComprador() {
        boolean nuevo = rbNuevo.isSelected();
        cmbComprador.setDisable(nuevo);
        txtCompCodigo.setDisable(!nuevo);
        txtCompNombre.setDisable(!nuevo);
        txtCompCorreo.setDisable(!nuevo);

        if (!nuevo) {
            txtCompCodigo.clear();
            txtCompNombre.clear();
            txtCompCorreo.clear();
        }
    }

    // Botones

    @FXML
    private void onGuardar() {
        try {
            OrdenSello orden = construirOrden();
            validarDuplicados(orden);
            validarLimiteActivas(orden);
            persistir(orden);
        } catch (IllegalArgumentException e) {
            // datos mal ingresados o regla del negocio incumplida
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (RuntimeException e) {
            // falla de la base de datos
            mostrarAlerta(Alert.AlertType.ERROR, "No se guardaron los cambios.\n" + detalle(e));
        }
    }

    // RF4: cancelar cierra la ventana sin cambiar nada
    @FXML
    private void onCancelar() {
        cerrar();
    }

    // Validación y construcción del objeto

    /*Arma la solicitud del tipo elegido con los datos del formulario. Solo se leen los campos
     del tipo seleccionado (RF6). Los setters del modelo validan y lanzan IllegalArgumentException.*/
    private OrdenSello construirOrden() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: debe seleccionar SelloManual o SelloAutomatico.");
        }

        int cantidad = leerEntero(txtCantidad, "Cantidad de unidades: debe ser un número entero entre 1 y 100.");
        Comprador comprador = obtenerComprador();

        OrdenSello orden;
        if (TIPO_MANUAL.equals(tipo)) {
            SelloManual manual = new SelloManual();
            asignarDatosComunes(manual, cantidad, comprador);
            manual.setCaracteres(leerEntero(txtCaracteres, "Caracteres: debe ser un número entero entre 1 y 500."));
            manual.setMaterial(cmbMaterial.getValue());
            orden = manual;
        } else {
            SelloAutomatico automatico = new SelloAutomatico();
            asignarDatosComunes(automatico, cantidad, comprador);
            automatico.setTamano(cmbTamano.getValue());
            automatico.setTinta(cmbTinta.getValue());
            orden = automatico;
        }

        if (ordenEnEdicion != null) {
            orden.setId(ordenEnEdicion.getId());
        }
        return orden;
    }

    // Asigna a la solicitud los datos que son iguales para los dos tipos
    private void asignarDatosComunes(OrdenSello orden, int cantidad, Comprador comprador) {
        orden.setCodigo(txtCodigo.getText());
        orden.setDescripcion(txtDescripcion.getText());
        orden.setCantidadUnidades(cantidad);
        orden.setEstado(cmbEstado.getValue());
        orden.setComprador(comprador);
    }

    // Retorna el comprador elegido de la lista, o uno nuevo armado con los datos escritos
    private Comprador obtenerComprador() {
        if (rbNuevo.isSelected()) {
            Comprador nuevo = new Comprador();
            nuevo.setCodigo(txtCompCodigo.getText());
            nuevo.setNombre(txtCompNombre.getText());
            nuevo.setCorreo(txtCompCorreo.getText());
            return nuevo; // todavía sin id: la base de datos se lo asigna al guardarlo
        }

        Comprador seleccionado = cmbComprador.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Comprador: debe seleccionar uno existente o registrar uno nuevo.");
        }
        return seleccionado;
    }

    private int leerEntero(TextField campo, String mensajeError) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    // Rechaza códigos de solicitud o de comprador que ya existen.
    private void validarDuplicados(OrdenSello orden) {
        if (ordenEnEdicion == null && repositorio.buscar(orden.getCodigo()) != null) {
            throw new IllegalArgumentException("El código " + orden.getCodigo()
                    + " ya está registrado. Ingrese un código distinto.");
        }
        if (rbNuevo.isSelected() && repositorio.buscarComprador(orden.getComprador().getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un comprador con el código "
                    + orden.getComprador().getCodigo() + ". Use otro código o selecciónelo como existente.");
        }
    }

    /* R3: máximo 10 solicitudes activas de SelloManual y 8 de SelloAutomatico.
    Las Finalizadas no cuentan, y al editar no se cuenta la misma solicitud dos veces*/

    private void validarLimiteActivas(OrdenSello orden) {
        if (orden.getEstado().equals(ESTADO_FINALIZADA)) {
            return; // una solicitud Finalizada no es activa, no puede pasarse del límite
        }

        int limite = orden instanceof SelloManual ? LIMITE_ACTIVAS_MANUAL : LIMITE_ACTIVAS_AUTOMATICO;

        int activas = 0;
        for (OrdenSello existente : repositorio.listar()) {
            if (existente != null
                    && existente.getTipo().equals(orden.getTipo())
                    && !existente.getEstado().equals(ESTADO_FINALIZADA)
                    && existente.getId() != orden.getId()) {
                activas++;
            }
        }

        if (activas >= limite) {
            throw new IllegalArgumentException("No se puede guardar la solicitud " + orden.getCodigo() + ".\n"
                    + "Ya hay " + activas + " solicitudes activas de tipo " + orden.getTipo()
                    + " y el máximo permitido es " + limite + ".\n"
                    + "Las solicitudes Finalizadas no cuentan: finalice alguna para poder continuar.");
        }
    }


    // Guardado


    // Guarda en la base de datos y cierra la ventana solo si la base de datos confirma
    private void persistir(OrdenSello orden) {
        if (rbNuevo.isSelected()) {
            Comprador registrado = repositorio.agregarComprador(orden.getComprador());
            if (registrado == null) {
                mostrarAlerta(Alert.AlertType.ERROR,
                        "No se pudo registrar al comprador, por lo que la solicitud no fue guardada.");
                return;
            }
            orden.setComprador(registrado);
        }

        boolean exito = ordenEnEdicion == null ? repositorio.agregar(orden) : repositorio.actualizar(orden);
        if (!exito) {
            mostrarAlerta(Alert.AlertType.ERROR,
                    "La base de datos no confirmó el guardado de la solicitud " + orden.getCodigo() + ".");
            return;
        }

        guardado = true;
        ordenGuardada = orden;
        cerrar();
    }

    // Utilidades

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.showAndWait();
    }

    // El DAO envuelve las SQLException esto llega hasta el mensaje original
    private String detalle(Throwable e) {
        Throwable causa = e;
        while (causa.getCause() != null) {
            causa = causa.getCause();
        }
        return causa.getMessage() != null ? causa.getMessage() : causa.toString();
    }
}
