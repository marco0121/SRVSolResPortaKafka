package com.baz.captacion.jobs.portabilidad.utils;

public class ResponseKafka {
	
	private String mensaje;
	private Boolean estatus;
	private String topico;
	private int numRegistros;
	private int numMensajesEnviados;
	
	public ResponseKafka() {
		super();
	}

	public ResponseKafka(String mensaje, Boolean estatus, String topico, int numRegistros,
			int numMensajesEnviados) {
		super();
		this.mensaje = mensaje;
		this.estatus = estatus;
		this.topico = topico;
		this.numRegistros = numRegistros;
		this.numMensajesEnviados = numMensajesEnviados;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	public Boolean getEstatus() {
		return estatus;
	}

	public void setEstatus(Boolean estatus) {
		this.estatus = estatus;
	}

	public String getTopico() {
		return topico;
	}

	public void setTopico(String topico) {
		this.topico = topico;
	}

	public int getNumRegistros() {
		return numRegistros;
	}

	public void setNumRegistros(int numRegistros) {
		this.numRegistros = numRegistros;
	}

	public int getNumMensajesEnviados() {
		return numMensajesEnviados;
	}

	public void setNumMensajesEnviados(int numMensajesEnviados) {
		this.numMensajesEnviados = numMensajesEnviados;
	}

	@Override
	public String toString() {
		return "ResponseKafkaTasasMasivas [ Mensaje: " + mensaje + ", Estatus: " + estatus + ", Topico: " + topico
				+ ", Total de registros: " + numRegistros + ", Mensajes enviados: " + numMensajesEnviados + " ]";
	}
}
