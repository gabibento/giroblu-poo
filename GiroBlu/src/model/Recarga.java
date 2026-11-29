package model;

import java.io.Serializable;

import model.exceptions.GiroBluException;

import java.time.LocalDate;
import java.time.LocalTime;

/** Recarga da carteira, com data, hora e valor. O valor precisa ser positivo. */
public class Recarga implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate data;
    private LocalTime hora;
    private double valor;

    public Recarga(LocalDate data, LocalTime hora, double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0) {
            throw new GiroBluException("Valor deve ser positivo");
        }

        if(data == null || hora == null) {
            throw new GiroBluException("Data ou hora inválidas");
        }

        this.data = data;
        this.hora = hora;
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public double getValor() {
        return valor;
    }
}
