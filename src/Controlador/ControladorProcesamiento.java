/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
import Modelo.EstadoSolicitud;
import Modelo.Solicitud;
import Operaciones.OperacionFactory;
import Operaciones.OperacionService;
import Operaciones.ResultadoOperacion;

import java.sql.SQLException;
import java.util.Collection;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
/**
 *
 * @author bryan
 */
public class ControladorProcesamiento {
     private final ConcurrentLinkedQueue<Solicitud> cola;
    private final OperacionService operacionService;
    private final Consumer<Solicitud> alActualizarSolicitud;
    private final Runnable alFinalizar;
    private final AtomicBoolean ejecutando;

    public ControladorProcesamiento(
            OperacionService operacionService,
            Consumer<Solicitud> alActualizarSolicitud,
            Runnable alFinalizar) {

        this.cola = new ConcurrentLinkedQueue<>();
        this.operacionService = operacionService;
        this.alActualizarSolicitud = alActualizarSolicitud;
        this.alFinalizar = alFinalizar;
        this.ejecutando = new AtomicBoolean(false);
    }

    public boolean iniciarProcesamiento(
            Collection<Solicitud> solicitudes) {

        if (!ejecutando.compareAndSet(false, true)) {
            return false;
        }

        cola.clear();

        if (solicitudes != null) {
            for (Solicitud solicitud : solicitudes) {
                if (solicitud != null
                        && solicitud.getEstado()
                        == EstadoSolicitud.PENDIENTE) {

                    cola.offer(solicitud);
                }
            }
        }

        // Se asigna una solicitud inicial a cada trabajador.
        Solicitud primera = cola.poll();
        Solicitud segunda = cola.poll();

        if (primera == null && segunda == null) {
            ejecutando.set(false);
            return false;
        }
        CountDownLatch preparados = new CountDownLatch(2);
        CountDownLatch inicio = new CountDownLatch(1);
        CountDownLatch finalizados = new CountDownLatch(2);

        Thread trabajador1 = crearTrabajador(
                "Trabajador-1",
                primera,
                preparados,
                inicio,
                finalizados
        );
        Thread trabajador2 = crearTrabajador(
                "Trabajador-2",
                segunda,
                preparados,
                inicio,
                finalizados
        );
        trabajador1.start();
        trabajador2.start();
        Thread coordinador = new Thread(() -> {

            try {
                preparados.await();
                inicio.countDown();

                finalizados.await();

            } catch (InterruptedException ex) {

                Thread.currentThread().interrupt();

            } finally {

                ejecutando.set(false);

                if (alFinalizar != null) {
                    alFinalizar.run();
                }
            }

        }, "Coordinador-Procesamiento");
        coordinador.setDaemon(true);
        coordinador.start();
        return true;
    }
    private Thread crearTrabajador(
            String nombre,
            Solicitud trabajoInicial,
            CountDownLatch preparados,
            CountDownLatch inicio,
            CountDownLatch finalizados) {
        Thread trabajador = new Thread(() -> {
            preparados.countDown();

            try {
                inicio.await();          
                if (trabajoInicial != null) {
                    procesarUnaSolicitud(trabajoInicial);
                }
                Solicitud siguiente;

                while ((siguiente = cola.poll()) != null) {
                    procesarUnaSolicitud(siguiente);
                }

            } catch (InterruptedException ex) {

                Thread.currentThread().interrupt();

            } finally {

                finalizados.countDown();
            }

        }, nombre);

        trabajador.setDaemon(true);

        return trabajador;
    }

    private void procesarUnaSolicitud(Solicitud solicitud) {

        solicitud.setEstado(EstadoSolicitud.PROCESANDO);
        solicitud.setNombreHilo(
                Thread.currentThread().getName()
        );
        solicitud.setResultado("Procesando...");

        notificarActualizacion(solicitud);

        try {

            ResultadoOperacion resultado =
                    operacionService.ejecutar(
                            OperacionFactory.crearOperacion(
                                    solicitud.getTipo()
                            ),
                            solicitud,
                            false
                    );

            solicitud.setEstado(
                    resultado.isAplicada()
                    ? EstadoSolicitud.APLICADA
                    : EstadoSolicitud.RECHAZADA
            );

            solicitud.setResultado(resultado.getDetalle());

        } catch (SQLException | RuntimeException ex) {

            solicitud.setEstado(EstadoSolicitud.ERROR);

            solicitud.setResultado(
                    ex.getMessage() == null
                    ? "Error durante el procesamiento."
                    : ex.getMessage()
            );
        }
        notificarActualizacion(solicitud);
    }

    private void notificarActualizacion(Solicitud solicitud) {

        if (alActualizarSolicitud != null) {
            alActualizarSolicitud.accept(solicitud);
        }
    }

    public boolean isEjecutando() {
        return ejecutando.get();
    }

    public int getCantidadEnCola() {
        return cola.size();
    }
}
