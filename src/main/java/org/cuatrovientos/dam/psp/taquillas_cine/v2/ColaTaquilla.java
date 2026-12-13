package org.cuatrovientos.dam.psp.taquillas_cine.v2;

import java.util.ArrayList;

public class ColaTaquilla {
	private int numero;
	private int maxPersonas;
	private ArrayList<Cliente> clientes;

	public ColaTaquilla(int numero, int maxPersonas) {
		this.numero = numero;
		this.maxPersonas = maxPersonas;
		this.clientes = new ArrayList<>();
	}

	public boolean estaLlena() {
		return this.clientes.size() >= this.maxPersonas;
	}

	public boolean estaVacia() {
		return this.clientes.isEmpty();
	}

	public void anadirCliente(Cliente cliente) {
		this.clientes.add(cliente);
	}

	public Cliente sacarCliente() {
		return this.clientes.remove(0);
	}

	public int getNumClientes() {
		return this.clientes.size();
	}

	public int getNumero() {
		return this.numero;
	}
}
