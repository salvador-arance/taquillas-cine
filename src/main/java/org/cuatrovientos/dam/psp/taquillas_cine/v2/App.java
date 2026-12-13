package org.cuatrovientos.dam.psp.taquillas_cine.v2;

public class App {
	public static void main(String[] args) {
		Cine cine = new Cine(Constantes.NUM_ASIENTOS);
		ZonaColas zonaColas = new ZonaColas(Constantes.NUM_COLAS, Constantes.MAX_PERSONAS_POR_COLA);
		Reloj reloj = new Reloj();

		Taquilla[] taquillas = new Taquilla[Constantes.NUM_TAQUILLAS];
		Thread[] hilosTaquillas = new Thread[Constantes.NUM_TAQUILLAS];
		for (int i = 0; i < Constantes.NUM_TAQUILLAS; i++) {
			taquillas[i] = new Taquilla(i + 1, zonaColas, cine, reloj);
			hilosTaquillas[i] = new Thread(taquillas[i]);
		}
		Thread hiloGenerador = new Thread(new GeneradorClientes(zonaColas, cine, reloj));

		hiloGenerador.start();
		for (int i = 0; i < Constantes.NUM_TAQUILLAS; i++) {
			hilosTaquillas[i].start();
		}

		int segundosApertura = Constantes.MINUTOS_APERTURA * 60;
		int ultimoMinutoMostrado = -1;
		while (reloj.getSegundosTranscurridos() < segundosApertura && cine.quedanEntradas()) {
			int minutoActual = reloj.getSegundosTranscurridos() / 60;
			if (minutoActual != ultimoMinutoMostrado) {
				System.out.println("[" + reloj.getHora() + "] ESTADO -> " + zonaColas.getEstado());
				ultimoMinutoMostrado = minutoActual;
			}
			Utilidades.esperar(1);
		}
		cine.cerrarTaquillas();

		try {
			hiloGenerador.join();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		for (int i = 0; i < Constantes.NUM_TAQUILLAS; i++) {
			try {
				hilosTaquillas[i].join();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}

		mostrarResultados(cine, zonaColas, taquillas);
	}

	private static void mostrarResultados(Cine cine, ZonaColas zonaColas, Taquilla[] taquillas) {
		int llegados = cine.getClientesLlegados();
		int vendidas = cine.getEntradasVendidas();

		System.out.println();
		System.out.println("========== RESULTADOS ==========");
		System.out.println("Taquillas: " + Constantes.NUM_TAQUILLAS + " | Asientos: " + Constantes.NUM_ASIENTOS
				+ " | Colas: " + Constantes.NUM_COLAS + " de " + Constantes.MAX_PERSONAS_POR_COLA + " personas");
		System.out.println("Clientes que han llegado: " + llegados);
		System.out.println("Han visto la película: " + vendidas);
		System.out.println("Se han quedado sin entrada: " + (llegados - vendidas));
		System.out.println("   - Se fueron por colas llenas: " + cine.getClientesColasLlenas());
		System.out.println("   - Seguían en la cola al cerrar: " + zonaColas.getPersonasEsperando());
		System.out.println("   - Llegaron a taquilla sin asientos: " + cine.getClientesSinAsiento());

		for (Taquilla taquilla : taquillas) {
			System.out
					.println("Taquilla " + taquilla.getNumero() + ": " + taquilla.getEntradasVendidas() + " entradas");
		}

		int segundoUltimaVenta = cine.getSegundoUltimaVenta();
		if (cine.getAsientosLibres() == 0) {
			System.out.println("Entradas agotadas en " + Utilidades.formatearTiempo(segundoUltimaVenta));
		} else {
			System.out.println("Empieza la película con " + cine.getAsientosLibres() + " asientos vacíos");
			if (vendidas > 0) {
				int estimacion = segundoUltimaVenta * Constantes.NUM_ASIENTOS / vendidas;
				System.out.println("Al ritmo actual se tardaría unos " + Utilidades.formatearTiempo(estimacion)
						+ " en vender todas");
			}
		}

		int contados = vendidas + zonaColas.getPersonasEsperando() + cine.getClientesSinAsiento()
				+ cine.getClientesColasLlenas();
		System.out.println("Comprobación (" + llegados + " == " + contados + "): " + (llegados == contados));
	}
}
