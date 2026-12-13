package org.cuatrovientos.dam.psp.taquillas_cine.v1;

import java.util.Random;

public class Utilidades {
	private static Random rnd = new Random();

	public static int numeroAleatorio(int min, int max) {
		return rnd.nextInt(max - min + 1) + min;
	}

	public static void esperar(int segundosSimulados) {
		try {
			Thread.sleep(segundosSimulados * Constantes.MILISEGUNDOS_POR_SEGUNDO);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	public static String formatearTiempo(int segundos) {
		return String.format("%02d:%02d", segundos / 60, segundos % 60);
	}
}
