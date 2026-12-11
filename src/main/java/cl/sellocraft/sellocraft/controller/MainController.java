package cl.sellocraft.sellocraft.controller;

import cl.sellocraft.sellocraft.HelloApplication;
import cl.sellocraft.sellocraft.Repository.OrdenSelloRepository;
import cl.sellocraft.sellocraft.dao.OrdenSelloDao;
import cl.sellocraft.sellocraft.model.OrdenSello;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {
    private static final String VISTA_FORMULARIO = "formulario-view.fxml";

    // I2: una clase CSS distinta por estado (están definidas en estilos.css)
    private static final String ESTILO_PENDIENTE = "fila-pendiente";
    private static final String ESTILO_EN_PROCESO = "fila-en-proceso";
    private static final String ESTILO_FINALIZADA = "fila-finalizada";
    // Busqueda y botones
    @FXML
    private TextField txtBuscar;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    // Tabla
    @FXML private TableView<OrdenSello> tablaOrdenes;
    @FXML private TableColumn<OrdenSello, String> colCodigo;
    @FXML private TableColumn<OrdenSello, String> colTipo;
    @FXML private TableColumn<OrdenSello, String> colComprador;
    @FXML private TableColumn<OrdenSello, String> colEstado;
    @FXML private TableColumn<OrdenSello, Number> colValor;
    @FXML private Label lblMensaje;
    // avisa a la interfaz cada vez que cambia, así la tabla se actualiza sola
    private final ObservableList<OrdenSello> ordenes = FXCollections.observableArrayList();
    // Lo que muestra la tabla las solicitudes que coinciden con la búsqueda
    private FilteredList<OrdenSello> ordenesFiltradas;//Busqueda en tiempo Real

    private final NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    //Acceso a datos. Es null mientras no haya conexión con la base de datos
    private OrdenSelloRepository repositorio;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarBusqueda();
        cargarOrdenes();
    }

        // Tabla (RF2), estilos por estado (I2) y búsqueda (RF3)
    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colComprador.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getComprador() == null ? "(sin comprador)" : d.getValue().getComprador().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colValor.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().calcularValor())); //polimorfismo ya que este se comporta dependiendo el tipo
        colValor.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : "$" + formatoPesos.format(valor.longValue()));
            }
        });

        // La tabla muestra la lista filtrada; al cambiar el texto de busqueda cambia el filtro
        ordenesFiltradas = new FilteredList<>(ordenes, o -> true);
        tablaOrdenes.setItems(ordenesFiltradas);
        tablaOrdenes.setPlaceholder(new Label("No hay solicitudes para mostrar."));

        // I2: cada fila recibe la clase CSS que corresponde a su estado
        tablaOrdenes.setRowFactory(tv -> new TableRow<OrdenSello>() {
            @Override
            protected void updateItem(OrdenSello orden, boolean vacia) {
                super.updateItem(orden, vacia);
                getStyleClass().removeAll(ESTILO_PENDIENTE, ESTILO_EN_PROCESO, ESTILO_FINALIZADA);
                if (!vacia && orden != null) {
                    if (orden.getEstado().equals("Pendiente")) {
                        getStyleClass().add(ESTILO_PENDIENTE);
                    } else if (orden.getEstado().equals("En proceso")) {
                        getStyleClass().add(ESTILO_EN_PROCESO);
                    } else if (orden.getEstado().equals("Finalizada")) {
                        getStyleClass().add(ESTILO_FINALIZADA);
                    }
                }
            }
        });
    }

    // RF3: filtra mientras se escribe, sin botón. Con el campo vacío vuelven todas las solicitudes
    private void configurarBusqueda() {
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> {
            String texto = actual.trim().toLowerCase();
            ordenesFiltradas.setPredicate(orden -> {
                if (texto.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = orden.getCodigo().toLowerCase().contains(texto);
                boolean coincideComprador = orden.getComprador() != null
                        && orden.getComprador().getNombre().toLowerCase().contains(texto);
                return coincideCodigo || coincideComprador;
            });
        });
    }

    // Botones

    // RF1: abre la vista secundaria para registrar
    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    //RF4: abre la vista secundaria con la solicitud seleccionada
    @FXML
    private void onEditar() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Debe seleccionar una solicitud de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    //RF5: elimina la solicitud seleccionada solo si el usuario confirma
    @FXML
    private void onEliminar() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Debe seleccionar una solicitud de la tabla para eliminarla.");
            return;
        }
        if (!asegurarConexion()) {
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la solicitud " + seleccionada.getCodigo() + " (" + seleccionada.getTipo() + ")?",
                ButtonType.YES, ButtonType.NO);
        alerta.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.YES) {
                try {
                    if (repositorio.eliminar(seleccionada.getId())) {
                        cargarOrdenes();
                        mostrarMensaje("Se eliminó la solicitud " + seleccionada.getCodigo() + ".");
                    } else {
                        mostrarMensaje("No se pudo eliminar la solicitud " + seleccionada.getCodigo() + ".");
                    }
                } catch (RuntimeException e) {
                    mostrarMensaje("Error al eliminar la solicitud: " + detalle(e));
                }
            } else {
                mostrarMensaje("Eliminación cancelada.");
            }
        });
    }


    // Vista secundaria


    //Abre el formulario en una ventana aparte. Si orden es null registra; si no, edita esa solicitud.
    private void abrirFormulario(OrdenSello orden) {
        if (!asegurarConexion()) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(VISTA_FORMULARIO));
            Parent root = loader.load();

            // Transferencia de datos al controlador de la vista secundaria
            FormularioController formulario = loader.getController(); //loader es el encargado de leer el archivo visual // Al hacer getController()
            formulario.configurar(repositorio, orden);               // te da acceso al archivo de codigo (FormularioController)


            Stage ventana = new Stage();
            ventana.setTitle(orden == null ? "Registrar solicitud" : "Editar solicitud " + orden.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(root));
            ventana.showAndWait(); // espera a que se cierre el formulario

            // Al volver, la tabla se actualiza solo si la base de datos confirmó el guardado
            if (formulario.isGuardado()) {
                cargarOrdenes();
                mostrarMensaje("Solicitud " + formulario.getOrdenGuardada().getCodigo()
                        + (orden == null ? " registrada correctamente." : " actualizada correctamente."));
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    // Acceso a datos

    // Crea el Repository (y con él la conexión) si aún no existe. Informa el error sin aparentar éxito
    private boolean asegurarConexion() {
        if (repositorio != null) {
            return true;
        }
        try {
            repositorio = new OrdenSelloRepository(new OrdenSelloDao());
            return true;
        } catch (RuntimeException e) {
            mostrarMensaje("Sin conexión a la base de datos: " + detalle(e));
            return false;
        }
    }

    // Lee las solicitudes desde la base de datos y actualiza la tabla. Retorna true si pudo leerlas
    private boolean cargarOrdenes() {
        if (!asegurarConexion()) {
            ordenes.clear();
            return false;
        }
        try {
            List<OrdenSello> lista = new ArrayList<>();
            for (OrdenSello orden : repositorio.listar()) {
                if (orden != null) { // el DAO entrega null si a una solicitud le falta su detalle
                    lista.add(orden);
                }
            }
            ordenes.setAll(lista);
            mostrarMensaje(lista.size() + " solicitud(es) registrada(s).");
            return true;
        } catch (RuntimeException e) {
            repositorio = null; // la próxima acción intentará conectarse de nuevo
            ordenes.clear();
            mostrarMensaje("Error al leer la información de la base de datos: " + detalle(e));
            return false;
        }
    }

    //Libera la conexion
    public void cerrarConexion() {
        if (repositorio != null) {
            repositorio.cerrarConexion();
        }
    }

    // Mensajes

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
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
