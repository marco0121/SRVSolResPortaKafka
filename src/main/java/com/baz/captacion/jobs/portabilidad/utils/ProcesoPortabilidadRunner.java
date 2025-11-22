package com.baz.captacion.jobs.portabilidad.utils;

import com.baz.captacion.jobs.commons.model.Response;
import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;
import com.baz.captacion.jobs.portabilidad.ctrl.CargaSolicitudesPortaCtrl;

public final class ProcesoPortabilidadRunner {

	private ProcesoPortabilidadRunner() {
		super();
	}

	public static void ejecutarProceso(String tipoProceso, String topicoKafka, String sp, String mergeUpdate) {
		long tiempoInicio = System.currentTimeMillis();

		UtilidadesCommons.escribirMensajeEnLog("***** INICIANDO PROCESO *****");
		UtilidadesCommons.escribirMensajeEnLog("________________________________________________________");
		UtilidadesCommons.escribirMensajeEnLog(">>> PROCESO DE " + tipoProceso + " <<<");

		// Truncar tabla
		UtilidadesCommons.escribirMensajeEnLog("TRUNCAR TABLA TEMPORAL NORMATIVO");
		Response responseTruncarNorm = CargaSolicitudesPortaCtrl.truncarTabla(Constantes.SP_00006);
		UtilidadesCommons.escribirMensajeEnLog("Codigo operacion : " + responseTruncarNorm.getCodigoOperacion());
		UtilidadesCommons.escribirMensajeEnLog("Codigo mensaje: " + responseTruncarNorm.getMensaje());

		// Cargar tabla temporal
		UtilidadesCommons.escribirMensajeEnLog("CARGAR TABLA TEMPORAL NORMATIVO");
		EntResponse responseCargaTTNorm = CargaSolicitudesPortaCtrl.consumer(topicoKafka);
		UtilidadesCommons.escribirMensajeEnLog("Codigo operacion: " + responseCargaTTNorm.getCodigoOperacion());
		UtilidadesCommons.escribirMensajeEnLog("Tipo mensaje: " + responseCargaTTNorm.getTipoMensaje());
		UtilidadesCommons.escribirMensajeEnLog("Mensaje: " + responseCargaTTNorm.getMensaje());
		UtilidadesCommons.escribirMensajeEnLog("Detalle mensaje: " + responseCargaTTNorm.getDetalleMensaje());

		// Merge o Update
		UtilidadesCommons.escribirMensajeEnLog("REALIZAR " + mergeUpdate + " DE SOL A REP NORMATIVO");
		EntResponseBD responseMergeNorm = CargaSolicitudesPortaCtrl.realizarMergeTabla(sp);
		UtilidadesCommons.escribirMensajeEnLog("Codigo operacion: " + responseMergeNorm.getCodigoOperacion());
		UtilidadesCommons.escribirMensajeEnLog("Codigo mensaje: " + responseMergeNorm.getMensaje());
		UtilidadesCommons.escribirMensajeEnLog("Registros insertados: " + responseMergeNorm.getConteoUno());
		UtilidadesCommons.escribirMensajeEnLog("Registros no insertados: " + responseMergeNorm.getConteoDos());

		UtilidadesCommons.escribirMensajeEnLog("________________________________________________________");
		UtilidadesCommons.escribirMensajeEnLog("***** Fin del proceso *****");

		long tiempoFin = System.currentTimeMillis();
		double tiempoEjecucionSegundos = (tiempoFin - tiempoInicio) / Constantes.MIL;
		UtilidadesCommons.escribirMensajeEnLog("Tiempo de ejecución: " + tiempoEjecucionSegundos + " segundos");
	}
}
