package org.cuatrovientos.dam.psp.taquillas_cine.v1;

public class GeneradorClientes implements Runnable {
	private ColaTaquilla cola;
	private Cine cine;
	private Reloj reloj;

	public GeneradorClientes(ColaTaquilla cola, Cine cine, Reloj reloj) {
		this.cola = cola;
		this.cine = cine;
		this.reloj = reloj;
	}

	@Override
	public void run() {
		int idCliente = 1;

		while (this.cine.isTaquillasAbiertas()) {
			int clientesEsteMinuto = Utilidades.numeroAleatorio(Constantes.MIN_CLIENTES_POR_MINUTO,
					Constantes.MAX_CLIENTES_POR_MINUTO);
			int segundosEntreClientes = 60 / clientesEsteMinuto;

			for (int i = 0; i < clientesEsteMinuto && this.cine.isTaquillasAbiertas(); i++) {
				Cliente cliente = new Cliente(idCliente, this.reloj.getSegundosTranscurridos());
				idCliente++;

				this.cola.anadirCliente(cliente);
				this.cine.registrarLlegada();
				System.out.println("[" + this.reloj.getHora() + "] Llega el cliente " + cliente.getId()
						+ " (personas en cola: " + this.cola.getNumClientes() + ")");

				Utilidades.esperar(segundosEntreClientes);
			}
		}
	}
}
