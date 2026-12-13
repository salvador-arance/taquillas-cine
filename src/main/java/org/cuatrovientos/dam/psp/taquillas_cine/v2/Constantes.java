package org.cuatrovientos.dam.psp.taquillas_cine.v2;

public class Constantes {
	// cine
	public static final int NUM_ASIENTOS = 200;
	public static final int NUM_TAQUILLAS = 2;
	public static final int MINUTOS_APERTURA = 30;

	// colas
	public static final int NUM_COLAS = 4;
	public static final int MAX_PERSONAS_POR_COLA = 10;

	// venta de una entrada (segundos simulados)
	public static final int TIEMPO_MIN_VENTA_SEGUNDOS = 20;
	public static final int TIEMPO_MAX_VENTA_SEGUNDOS = 30;

	// llegada de clientes
	public static final int MIN_CLIENTES_POR_MINUTO = 10;
	public static final int MAX_CLIENTES_POR_MINUTO = 15;

	// simulación
	public static final int MILISEGUNDOS_POR_SEGUNDO = 10;
	public static final int ESPERA_COLA_VACIA_SEGUNDOS = 1;
}
