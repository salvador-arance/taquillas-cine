package org.cuatrovientos.dam.psp.taquillas_cine.v1;

public class Reloj {
	private long momentoInicio;
	
	public Reloj() {
		this.momentoInicio = System.currentTimeMillis();
	}
	
	public int getSegundosTranscurridos() {
		long milisegundos = System.currentTimeMillis() - this.momentoInicio;
		
		return (int) (milisegundos / Constantes.MILISEGUNDOS_POR_SEGUNDO);
	}
	
	public String getHora() {
		return Utilidades.formatearTiempo(getSegundosTranscurridos());
	}
}
