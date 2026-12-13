package org.cuatrovientos.dam.psp.taquillas_cine.v2;

public class Taquilla implements Runnable {
	private int numero;
	private ZonaColas zonaColas;
	private Cine cine;
	private Reloj reloj;
	private int entradasVendidas;

	public Taquilla(int numero, ZonaColas zonaColas, Cine cine, Reloj reloj) {
		this.numero = numero;
		this.zonaColas = zonaColas;
		this.cine = cine;
		this.reloj = reloj;
		this.entradasVendidas = 0;
	}

	@Override
	public void run() {
		System.out.println("[" + this.reloj.getHora() + "] Abre la taquilla " + this.numero);

		while (this.cine.isTaquillasAbiertas() && this.cine.quedanEntradas()) {
			Cliente cliente = this.zonaColas.sacarSiguienteCliente();

			if (cliente == null) {
				Utilidades.esperar(Constantes.ESPERA_COLA_VACIA_SEGUNDOS);
			} else {
				atenderCliente(cliente);
			}
		}

		System.out.println("[" + this.reloj.getHora() + "] Cierra la taquilla " + this.numero);
	}

	private void atenderCliente(Cliente cliente) {
		if (this.cine.reservarAsiento()) {
			int tiempoVenta = Utilidades.numeroAleatorio(Constantes.TIEMPO_MIN_VENTA_SEGUNDOS,
					Constantes.TIEMPO_MAX_VENTA_SEGUNDOS);
			Utilidades.esperar(tiempoVenta);

			this.cine.registrarVenta(this.reloj.getSegundosTranscurridos());
			this.entradasVendidas++;
			System.out.println("[" + this.reloj.getHora() + "] Taquilla " + this.numero + " vende entrada al cliente "
					+ cliente.getId() + " (" + tiempoVenta + "s)");
		} else {
			this.cine.registrarClienteSinAsiento();
			System.out.println("[" + this.reloj.getHora() + "] Taquilla " + this.numero
					+ ": no quedan asientos para el cliente " + cliente.getId());
		}
	}

	public int getNumero() {
		return this.numero;
	}

	public int getEntradasVendidas() {
		return this.entradasVendidas;
	}
}
