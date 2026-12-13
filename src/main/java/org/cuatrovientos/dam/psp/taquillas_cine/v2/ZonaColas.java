package org.cuatrovientos.dam.psp.taquillas_cine.v2;

import java.util.ArrayList;

public class ZonaColas {
	private ArrayList<ColaTaquilla> colas;

	public ZonaColas(int numColas, int maxPersonasPorCola) {
		this.colas = new ArrayList<>();
		for (int i = 0; i < numColas; i++) {
			this.colas.add(new ColaTaquilla(i + 1, maxPersonasPorCola));
		}
	}

	public synchronized int entrarEnCola(Cliente cliente) {
		ColaTaquilla colaElegida = null;
		for (ColaTaquilla cola : this.colas) {
			if (!cola.estaLlena()) {
				if (colaElegida == null || cola.getNumClientes() < colaElegida.getNumClientes()) {
					colaElegida = cola;
				}
			}
		}

		if (colaElegida == null) {
			return -1;
		}
		colaElegida.anadirCliente(cliente);
		return colaElegida.getNumero();
	}

	public synchronized Cliente sacarSiguienteCliente() {
		ColaTaquilla colaElegida = null;
		for (ColaTaquilla cola : this.colas) {
			if (!cola.estaVacia()) {
				if (colaElegida == null || cola.getNumClientes() > colaElegida.getNumClientes()) {
					colaElegida = cola;
				}
			}
		}

		if (colaElegida == null) {
			return null;
		}
		return colaElegida.sacarCliente();
	}

	public synchronized int getPersonasEsperando() {
		int total = 0;
		for (ColaTaquilla cola : this.colas) {
			total += cola.getNumClientes();
		}
		return total;
	}

	public synchronized String getEstado() {
		String estado = "";
		for (ColaTaquilla cola : this.colas) {
			estado += "Cola " + cola.getNumero() + ": " + cola.getNumClientes() + "/" + Constantes.MAX_PERSONAS_POR_COLA
					+ "   ";
		}
		return estado;
	}
}
