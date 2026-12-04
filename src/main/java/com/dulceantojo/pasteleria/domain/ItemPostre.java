package com.dulceantojo.pasteleria.domain;

import java.io.Serializable;
import java.math.BigDecimal;

public class ItemPostre implements Serializable {

    private static final long serialVersionUID = 1L;

    private Postre postre;
    private int cantidad;
    private BigDecimal precioHistorico;

    public ItemPostre() {
    }

    public Postre getPostre() {
        return postre;
    }

    public void setPostre(Postre postre) {
        this.postre = postre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioHistorico() {
        return precioHistorico;
    }

    public void setPrecioHistorico(BigDecimal precioHistorico) {
        this.precioHistorico = precioHistorico;
    }

    public BigDecimal getSubtotal() {
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }
}
