package model;

import java.time.LocalDateTime;

/** Lançamento do extrato: recarga (crédito) ou viagem (débito). */
public class LancamentoExtrato {
    private LocalDateTime dataHora;
    private String descricao;
    private double valor;
    private double saldoAcumulado;

    public LancamentoExtrato(LocalDateTime dataHora, String descricao, double valor) {
        this.dataHora = dataHora;
        this.descricao = descricao;
        this.valor = valor;
    }

    /** @return true para recarga; false para viagem. */
    public boolean isCredito() {
        return valor > 0;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public double getSaldoAcumulado() {
        return saldoAcumulado;
    }

    protected void setSaldoAcumulado(double saldoAcumulado) {
        this.saldoAcumulado = saldoAcumulado;
    }
}