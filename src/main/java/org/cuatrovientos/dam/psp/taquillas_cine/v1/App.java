package org.cuatrovientos.dam.psp.taquillas_cine.v1;

public class App {
	public static void main(String[] args) {
		Cine cine = new Cine(Constantes.NUM_ASIENTOS);
		ColaTaquilla cola = new ColaTaquilla();
		Reloj reloj = new Reloj();

		Taquilla[] taquillas = new Taquilla[Constantes.NUM_TAQUILLAS];
		Thread[] hilosTaquillas = new Thread[Constantes.NUM_TAQUILLAS];
		for (int i = 0; i < Constantes.NUM_TAQUILLAS; i++) {
			taquillas[i] = new Taquilla(i + 1, cola, cine, reloj);
			hilosTaquillas[i] = new Thread(taquillas[i]);
		}
		Thread hiloGenerador = new Thread(new GeneradorClientes(cola, cine, reloj));

		hiloGenerador.start();
		for (int i = 0; i < Constantes.NUM_TAQUILLAS; i++) {
			hilosTaquillas[i].start();
		}

		int segundosApertura = Constantes.MINUTOS_APERTURA * 60;
		while (reloj.getSegundosTranscurridos() < segundosApertura && cine.quedanEntradas()) {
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

		mostrarResultados(cine, cola, taquillas);
	}

	private static void mostrarResultados(Cine cine, ColaTaquilla cola, Taquilla[] taquillas) {
		int llegados = cine.getClientesLlegados();
		int vendidas = cine.getEntradasVendidas();

		System.out.println();
		System.out.println("========== RESULTADOS ==========");
		System.out.println("Taquillas: " + Constantes.NUM_TAQUILLAS + " | Asientos: " + Constantes.NUM_ASIENTOS);
		System.out.println("Clientes que han llegado: " + llegados);
		System.out.println("Han visto la película: " + vendidas);
		System.out.println("Se han quedado sin entrada: " + (llegados - vendidas));
		System.out.println("   - Seguían en la cola al cerrar: " + cola.getNumClientes());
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

		// Comprobación: todos los clientes tienen que estar contados en algún sitio
		int contados = vendidas + cola.getNumClientes() + cine.getClientesSinAsiento();
		System.out.println("Comprobación (" + llegados + " == " + contados + "): " + (llegados == contados));
	}
}
