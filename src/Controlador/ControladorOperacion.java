/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
import Modelo.Cuenta;
import Modelo.CuentaDAO;
import Modelo.CuentaItem;
import Modelo.EstadoCuenta;
import Modelo.EstadoSolicitud;
import Modelo.Solicitud;
import Modelo.TipoMovimiento;
import Operaciones.OperacionFactory;
import Operaciones.OperacionService;
import Operaciones.ResultadoOperacion;
import Vista.VistaOperaciones;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author bryan
 */
public class ControladorOperacion {
    private final VistaOperaciones vista;
    private final CuentaDAO cuentaDAO;
    private final OperacionService operacionService;

    private final Map<Integer, Solicitud> solicitudes;

    private final ControladorProcesamiento controladorProcesamiento;

    private DefaultTableModel modeloTabla;
    private int siguienteId;

    public ControladorOperacion(VistaOperaciones vista) {

        this.vista = vista;
        this.cuentaDAO = new CuentaDAO();
        this.operacionService = new OperacionService();

        this.solicitudes = new LinkedHashMap<>();
        this.siguienteId = 1;

        this.controladorProcesamiento =
                new ControladorProcesamiento(
                        operacionService,
                        solicitud -> SwingUtilities.invokeLater(
                                () -> actualizarFilaSolicitud(solicitud)
                        ),
                        () -> SwingUtilities.invokeLater(
                                this::finalizarProcesamiento
                        )
                );

        configurarTabla();
        configurarEventos();
        configurarTipoOperacion();

        vista.getTxtMonto().setText("");

        cargarCuentas();
    }

    private void configurarTabla() {

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Tipo",
                    "Cuenta Origen",
                    "Cuenta Destino",
                    "Monto",
                    "Estado",
                    "Resultado",
                    "Hilo"
                }, 0) {

            @Override
            public boolean isCellEditable(
                    int fila, int columna) {

                return false;
            }
        };

        vista.getTblOperaciones().setModel(modeloTabla);
    }

    private void configurarEventos() {

        vista.getBtnEjecutar().addActionListener(
                e -> ejecutarOperacion()
        );

        vista.getBtnAgregarSolicitud().addActionListener(
                e -> agregarSolicitud()
        );

        vista.getBtnEliminarSolicitud().addActionListener(
                e -> eliminarSolicitud()
        );

        vista.getBtnIniciarProcesamiento().addActionListener(
                e -> iniciarProcesamiento()
        );

        vista.getTglDeposito().addActionListener(
                e -> actualizarTipoOperacion()
        );

        vista.getTglRetiro().addActionListener(
                e -> actualizarTipoOperacion()
        );

        vista.getTglTransferencia().addActionListener(
                e -> actualizarTipoOperacion()
        );
    }

    private void configurarTipoOperacion() {

        vista.getTglDeposito().setSelected(true);

        actualizarTipoOperacion();
    }

    private void actualizarTipoOperacion() {

        boolean esDeposito =
                vista.getTglDeposito().isSelected();

        boolean esRetiro =
                vista.getTglRetiro().isSelected();

        boolean esTransferencia =
                vista.getTglTransferencia().isSelected();

        vista.getCmbCuentaOrigen().setEnabled(
                esRetiro || esTransferencia
        );

        vista.getCmbCuentaDestino().setEnabled(
                esDeposito || esTransferencia
        );
    }

    private void cargarCuentas() {

        try {

            DefaultComboBoxModel<Object> modeloOrigen =
                    new DefaultComboBoxModel<>();

            DefaultComboBoxModel<Object> modeloDestino =
                    new DefaultComboBoxModel<>();

            List<Cuenta> cuentas = cuentaDAO.listar();

            for (Cuenta cuenta : cuentas) {

                if (cuenta.getEstado() == EstadoCuenta.ACTIVA) {

                    String descripcion =
                            cuenta.getNumeroCuenta()
                            + " | Saldo: ₡"
                            + cuenta.getSaldo().toPlainString();

                    CuentaItem item = new CuentaItem(
                            cuenta.getIdCuenta(),
                            descripcion
                    );

                    modeloOrigen.addElement(item);
                    modeloDestino.addElement(item);
                }
            }

            vista.getCmbCuentaOrigen().setModel(modeloOrigen);
            vista.getCmbCuentaDestino().setModel(modeloDestino);

            actualizarTipoOperacion();

        } catch (SQLException ex) {

            mostrarError(
                    "No fue posible cargar las cuentas: "
                    + ex.getMessage()
            );
        }
    }

    private TipoMovimiento obtenerTipoSeleccionado() {

        if (vista.getTglDeposito().isSelected()) {
            return TipoMovimiento.DEPOSITO;
        }

        if (vista.getTglRetiro().isSelected()) {
            return TipoMovimiento.RETIRO;
        }

        if (vista.getTglTransferencia().isSelected()) {
            return TipoMovimiento.TRANSFERENCIA;
        }

        throw new IllegalArgumentException(
                "Seleccione un tipo de operación."
        );
    }

    private Solicitud construirSolicitud() {

        TipoMovimiento tipo = obtenerTipoSeleccionado();

        BigDecimal monto = convertirMonto(
                vista.getTxtMonto().getText()
        );

        Integer idOrigen = null;
        Integer idDestino = null;

        if (tipo == TipoMovimiento.RETIRO
                || tipo == TipoMovimiento.TRANSFERENCIA) {

            Object seleccionado =
                    vista.getCmbCuentaOrigen().getSelectedItem();

            if (!(seleccionado instanceof CuentaItem)) {

                throw new IllegalArgumentException(
                        "Seleccione una cuenta de origen."
                );
            }

            idOrigen =
                    ((CuentaItem) seleccionado).getIdCuenta();
        }

        if (tipo == TipoMovimiento.DEPOSITO
                || tipo == TipoMovimiento.TRANSFERENCIA) {

            Object seleccionado =
                    vista.getCmbCuentaDestino().getSelectedItem();

            if (!(seleccionado instanceof CuentaItem)) {

                throw new IllegalArgumentException(
                        "Seleccione una cuenta de destino."
                );
            }

            idDestino =
                    ((CuentaItem) seleccionado).getIdCuenta();
        }

        if (tipo == TipoMovimiento.TRANSFERENCIA
                && idOrigen.equals(idDestino)) {

            throw new IllegalArgumentException(
                    "La cuenta de origen y destino deben ser diferentes."
            );
        }

        return new Solicitud(
                siguienteId++,
                tipo,
                idOrigen,
                idDestino,
                monto
        );
    }

    private BigDecimal convertirMonto(String texto) {

        if (texto == null || texto.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el monto de la operación."
            );
        }

        String normalizado = texto.trim()
                .replace("₡", "")
                .replace("$", "")
                .replace(" ", "");

        int ultimaComa = normalizado.lastIndexOf(',');
        int ultimoPunto = normalizado.lastIndexOf('.');

        if (ultimaComa >= 0 && ultimoPunto >= 0) {

            if (ultimaComa > ultimoPunto) {

                normalizado = normalizado
                        .replace(".", "")
                        .replace(',', '.');

            } else {

                normalizado = normalizado.replace(",", "");
            }

        } else if (ultimaComa >= 0) {

            normalizado = normalizado.replace(',', '.');
        }

        try {

            BigDecimal monto = new BigDecimal(normalizado);

            if (monto.compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "El monto debe ser mayor que cero."
                );
            }

            if (monto.scale() > 2) {

                throw new IllegalArgumentException(
                        "El monto no puede tener más de dos decimales."
                );
            }

            return monto;

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "Ingrese un monto válido. Ejemplo: 1500.00"
            );
        }
    }

    // Ejecuta una operación inmediatamente.
    private void ejecutarOperacion() {

        try {

            Solicitud solicitud = construirSolicitud();

            boolean simularError = false;

            if (solicitud.getTipo()
                    == TipoMovimiento.TRANSFERENCIA) {

                int opcion = JOptionPane.showConfirmDialog(
                        vista,
                        "¿Desea simular un error para comprobar el rollback?\n"
                        + "La transferencia no deberá modificar los saldos.",
                        "Prueba de rollback",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

                simularError = opcion == JOptionPane.YES_OPTION;
            }

            ResultadoOperacion resultado =
                    operacionService.ejecutar(
                            OperacionFactory.crearOperacion(
                                    solicitud.getTipo()
                            ),
                            solicitud,
                            simularError
                    );

            solicitud.setEstado(
                    resultado.isAplicada()
                    ? EstadoSolicitud.APLICADA
                    : EstadoSolicitud.RECHAZADA
            );

            solicitud.setResultado(resultado.getDetalle());

            solicitud.setNombreHilo(
                    Thread.currentThread().getName()
            );

            JOptionPane.showMessageDialog(
                    vista,
                    resultado.getDetalle(),
                    resultado.isAplicada()
                    ? "Operación aplicada"
                    : "Operación rechazada",
                    resultado.isAplicada()
                    ? JOptionPane.INFORMATION_MESSAGE
                    : JOptionPane.WARNING_MESSAGE
            );

            cargarCuentas();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    vista,
                    ex.getMessage(),
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException ex) {

            String prefijo =
                    ex.getMessage() != null
                    && ex.getMessage().contains("simulado")
                    ? "Error simulado. La transacción fue revertida mediante ROLLBACK.\n"
                    : "No se pudo ejecutar la operación:\n";

            mostrarError(prefijo + ex.getMessage());

            cargarCuentas();
        }
    }

    // Agrega la solicitud a la tabla, pero todavía no la ejecuta.
    private void agregarSolicitud() {

        try {

            Solicitud solicitud = construirSolicitud();

            solicitudes.put(
                    solicitud.getIdSolicitud(),
                    solicitud
            );

            modeloTabla.addRow(new Object[]{
                solicitud.getIdSolicitud(),
                solicitud.getTipo(),
                solicitud.getCuentaOrigen() == null
                        ? "-"
                        : solicitud.getCuentaOrigen(),
                solicitud.getCuentaDestino() == null
                        ? "-"
                        : solicitud.getCuentaDestino(),
                solicitud.getMonto(),
                solicitud.getEstado(),
                "Pendiente de procesamiento",
                "-"
            });

            vista.getTxtMonto().setText("");

            JOptionPane.showMessageDialog(
                    vista,
                    "Solicitud agregada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    vista,
                    ex.getMessage(),
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void eliminarSolicitud() {

        int filaVista =
                vista.getTblOperaciones().getSelectedRow();

        if (filaVista == -1) {

            JOptionPane.showMessageDialog(
                    vista,
                    "Seleccione una solicitud de la tabla."
            );

            return;
        }

        int fila = vista.getTblOperaciones()
                .convertRowIndexToModel(filaVista);

        int id = Integer.parseInt(
                modeloTabla.getValueAt(fila, 0).toString()
        );

        Solicitud solicitud = solicitudes.get(id);

        if (solicitud == null
                || solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {

            JOptionPane.showMessageDialog(
                    vista,
                    "Solo se pueden eliminar solicitudes pendientes."
            );

            return;
        }

        solicitudes.remove(id);
        modeloTabla.removeRow(fila);
    }

    private void iniciarProcesamiento() {

        List<Solicitud> pendientes = new ArrayList<>();

        for (Solicitud solicitud : solicitudes.values()) {

            if (solicitud.getEstado()
                    == EstadoSolicitud.PENDIENTE) {

                pendientes.add(solicitud);
            }
        }

        if (pendientes.isEmpty()) {

            JOptionPane.showMessageDialog(
                    vista,
                    "No hay solicitudes pendientes para procesar."
            );

            return;
        }

        cambiarControlesDuranteProcesamiento(false);

        boolean iniciado =
                controladorProcesamiento.iniciarProcesamiento(
                        pendientes
                );

        if (!iniciado) {

            cambiarControlesDuranteProcesamiento(true);

            JOptionPane.showMessageDialog(
                    vista,
                    "No se pudo iniciar el procesamiento."
            );
        }
    }

    private void actualizarFilaSolicitud(
            Solicitud solicitud) {

        for (int fila = 0;
                fila < modeloTabla.getRowCount();
                fila++) {

            int id = Integer.parseInt(
                    modeloTabla.getValueAt(fila, 0).toString()
            );

            if (id == solicitud.getIdSolicitud()) {

                modeloTabla.setValueAt(
                        solicitud.getEstado(), fila, 5
                );

                modeloTabla.setValueAt(
                        solicitud.getResultado(), fila, 6
                );

                modeloTabla.setValueAt(
                        solicitud.getNombreHilo(), fila, 7
                );

                break;
            }
        }
    }

    private void finalizarProcesamiento() {

        cambiarControlesDuranteProcesamiento(true);

        cargarCuentas();

        JOptionPane.showMessageDialog(
                vista,
                "El procesamiento de solicitudes ha finalizado."
        );
    }

    private void cambiarControlesDuranteProcesamiento(
            boolean habilitar) {

        vista.getBtnEjecutar().setEnabled(habilitar);
        vista.getBtnAgregarSolicitud().setEnabled(habilitar);
        vista.getBtnEliminarSolicitud().setEnabled(habilitar);

        vista.getTglDeposito().setEnabled(habilitar);
        vista.getTglRetiro().setEnabled(habilitar);
        vista.getTglTransferencia().setEnabled(habilitar);

        vista.getCmbCuentaOrigen().setEnabled(
                habilitar
                && (vista.getTglRetiro().isSelected()
                || vista.getTglTransferencia().isSelected())
        );

        vista.getCmbCuentaDestino().setEnabled(
                habilitar
                && (vista.getTglDeposito().isSelected()
                || vista.getTglTransferencia().isSelected())
        );

        vista.getTxtMonto().setEnabled(habilitar);

        vista.getBtnIniciarProcesamiento().setEnabled(habilitar);
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                vista,
                mensaje,
                "Error del sistema",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
