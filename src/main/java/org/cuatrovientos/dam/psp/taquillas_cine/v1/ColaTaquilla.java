package org.cuatrovientos.dam.psp.taquillas_cine.v1;

import java.util.ArrayList;

public class ColaTaquilla {
	private ArrayList<Cliente> clientes;

	public ColaTaquilla() {
		this.clientes = new ArrayList<>();
	}

	public synchronized void anadirCliente(Cliente cliente) {
		this.clientes.add(cliente);
	}

	public synchronized Cliente sacarCliente() {
		if (this.clientes.isEmpty()) {
			return null;
		}

		return this.clientes.remove(0);
	}

	public synchronized int getNumClientes() {
		return this.clientes.size();
	}
}
