package com.baz.captacion.jobs.portabilidad.main;

import com.baz.captacion.jobs.commons.utilidades.ConstantesCommons;
import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;
import com.baz.captacion.jobs.portabilidad.utils.Constantes;
import com.baz.captacion.jobs.portabilidad.utils.ProcesoPortabilidadRunner;


public class CargaSolicitudesPortaMain {
	public static void main(String[] args) {
		String userDir = System.getProperty("user.dir");
		String mensaje = "***** Directorio del usuario: " + userDir + " *****";
		userDir = UtilidadesCommons.obtenerUserDir(userDir);
		System.setProperty(ConstantesCommons.DIR_CONFIG_BASE, userDir);
		UtilidadesCommons.escribirMensajeEnLog(mensaje);
		mensaje = "***** Directorio modificado: " + userDir + " *****";
		UtilidadesCommons.escribirMensajeEnLog(mensaje);

		ProcesoPortabilidadRunner.ejecutarProceso("SOLICITUDES", 
				"BAZ.CBS.CAPTACION.PF.OPFIN.PORTASOLICITUD", 
				Constantes.SP_00008, "MERGE");
	}
}

