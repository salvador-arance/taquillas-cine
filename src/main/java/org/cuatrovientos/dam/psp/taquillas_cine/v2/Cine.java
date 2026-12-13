package org.cuatrovientos.dam.psp.taquillas_cine.v2;

import java.util.concurrent.atomic.AtomicInteger;

public class Cine {
	private int asientosLibres;
	private int entradasVendidas;
	private int segundoUltimaVenta;
	private boolean taquillasAbiertas;
	private AtomicInteger clientesLlegados;
	private AtomicInteger clientesSinAsiento;
	private AtomicInteger clientesColasLlenas;

	public Cine(int numAsientos) {
		this.asientosLibres = numAsientos;
		this.entradasVendidas = 0;
		this.segundoUltimaVenta = 0;
		this.taquillasAbiertas = true;
		this.clientesLlegados = new AtomicInteger(0);
		this.clientesSinAsiento = new AtomicInteger(0);
		this.clientesColasLlenas = new AtomicInteger(0);
	}

	public synchronized boolean reservarAsiento() {
		if (this.asientosLibres > 0) {
			this.asientosLibres--;
			return true;
		}
		return false;
	}

	public synchronized void registrarVenta(int segundo) {
		this.entradasVendidas++;
		this.segundoUltimaVenta = Math.max(this.segundoUltimaVenta, segundo);
	}

	public synchronized boolean quedanEntradas() {
		return this.asientosLibres > 0;
	}

	public synchronized boolean isTaquillasAbiertas() {
		return this.taquillasAbiertas;
	}

	public synchronized void cerrarTaquillas() {
		this.taquillasAbiertas = false;
	}

	public void registrarLlegada() {
		this.clientesLlegados.incrementAndGet();
	}

	public void registrarClienteSinAsiento() {
		this.clientesSinAsiento.incrementAndGet();
	}

	public void registrarClienteColasLlenas() {
		this.clientesColasLlenas.incrementAndGet();
	}

	public synchronized int getAsientosLibres() {
		return this.asientosLibres;
	}

	public synchronized int getEntradasVendidas() {
		return this.entradasVendidas;
	}

	public synchronized int getSegundoUltimaVenta() {
		return this.segundoUltimaVenta;
	}

	public int getClientesLlegados() {
		return this.clientesLlegados.get();
	}

	public int getClientesSinAsiento() {
		return this.clientesSinAsiento.get();
	}

	public int getClientesColasLlenas() {
		return this.clientesColasLlenas.get();
	}
}
