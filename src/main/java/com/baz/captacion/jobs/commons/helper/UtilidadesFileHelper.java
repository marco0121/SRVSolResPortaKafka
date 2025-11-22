package com.baz.captacion.jobs.commons.helper;

import java.io.File;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;

import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;

/**
 * @author mlara
 *
 */
public class UtilidadesFileHelper {

	/**
	 * Constructor por defecto sin parametros
	 */
	public UtilidadesFileHelper() {
		// Constructor por defecto sin parametros
	}

	/**
	 * Metodo para validar la existencia de un archivo en la ruta especifica que se
	 * pasa como parametro.
	 * 
	 * @param pathFile Path absoluto del archivo
	 * @return
	 */
	public String buscarArchivo(String pathFile) {

		// Escribir mensaje en el log
		UtilidadesCommons.escribirMensajeEnLog("Buscando archivo: " + pathFile);
		// Mensaje de EXITO
		String mensaje = "ARCHIVO_ENCONTRADO";
		// Instancia de FileSystem
		FileSystem fileSys = FileSystems.getDefault();
		// Se crea el Path
		Path path = fileSys.getPath(pathFile);
		// Se valida si existe el archivo
		if (!Files.exists(path)) {
			// Mensaje cuando no existe el archivo
			mensaje = "Archivo no encontrado: " + pathFile;
		}
		return mensaje;
	}

	public static void renombrarArchivo(String ruta,  String nombre) {

		String rutaCarpeta = ruta;

		File carpeta = new File(rutaCarpeta);
		if (!carpeta.isDirectory()) {
			UtilidadesCommons.escribirMensajeEnLog("La ruta especificada no es una carpeta.");
			return;
		}

		File[] archivos = carpeta.listFiles((dir, name) -> name.endsWith(".txt"));
		if (archivos == null || archivos.length == 0) {
			UtilidadesCommons.escribirMensajeEnLog("No se encontró ningún archivo .txt en la carpeta especificada.");
			return;
		}

		File archivoOriginal = archivos[0];
		String nuevoNombre = nombre;
		File archivoRenombrado = new File(carpeta, nuevoNombre);

		if (archivoOriginal.renameTo(archivoRenombrado)) {
			UtilidadesCommons.escribirMensajeEnLog("El archivo ha sido renombrado a " + nuevoNombre);
		} 
		else {
			UtilidadesCommons.escribirMensajeEnLog("No se pudo renombrar el archivo.");
		}
	}

}
