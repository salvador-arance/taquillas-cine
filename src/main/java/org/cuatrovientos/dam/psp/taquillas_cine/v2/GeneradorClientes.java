package org.cuatrovientos.dam.psp.taquillas_cine.v2;

public class GeneradorClientes implements Runnable {
	private ZonaColas zonaColas;
	private Cine cine;
	private Reloj reloj;

	public GeneradorClientes(ZonaColas zonaColas, Cine cine, Reloj reloj) {
		this.zonaColas = zonaColas;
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
				this.cine.registrarLlegada();

				int numeroCola = this.zonaColas.entrarEnCola(cliente);
				if (numeroCola == -1) {
					this.cine.registrarClienteColasLlenas();
					System.out.println("[" + this.reloj.getHora() + "] El cliente " + cliente.getId()
							+ " se va: todas las colas están llenas");
				} else {
					System.out.println("[" + this.reloj.getHora() + "] El cliente " + cliente.getId()
							+ " se pone en la cola " + numeroCola);
				}

				Utilidades.esperar(segundosEntreClientes);
			}
		}
	}
}
