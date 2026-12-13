package org.cuatrovientos.dam.psp.taquillas_cine.v1;

public class Cliente {
	private int id;
	private int segundoLlegada;

	public Cliente(int id, int segundoLlegada) {
		this.id = id;
		this.segundoLlegada = segundoLlegada;
	}

	public int getId() {
		return this.id;
	}

	public int getSegundoLlegada() {
		return this.segundoLlegada;
	}
}
