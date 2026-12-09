package com.campuslands.tienda.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Utilidades de formato para mostrar valores en consola. */
public final class Formato {

    // Punto como separador de miles y sin decimales: 3500 -> "$ 3.500"
    private static final DecimalFormat MONEDA;

    static {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        MONEDA = new DecimalFormat("$ #,##0", simbolos);
    }

    private Formato() {
    }

    public static String moneda(double valor) {
        return MONEDA.format(valor);
    }
}
