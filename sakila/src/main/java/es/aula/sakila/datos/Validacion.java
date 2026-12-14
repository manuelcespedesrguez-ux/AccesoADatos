package es.aula.sakila.datos;

import es.aula.sakila.datos.Datos.Cambios;
import java.math.BigDecimal;

public class Validacion {

    public static void comprobar(Cambios cambios) {
        if (cambios == null) {
            throw new IllegalArgumentException("No hay cambios para guardar.");
        }

        BigDecimal tarifa = cambios.getTarifa();
        if (tarifa == null) {
            throw new IllegalArgumentException("La tarifa es obligatoria.");
        }
        if (tarifa.compareTo(BigDecimal.ZERO) < 0 || tarifa.compareTo(new BigDecimal("99.99")) > 0) {
            throw new IllegalArgumentException("La tarifa debe estar entre 0 y 99,99 €.");
        }
        if (tarifa.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("La tarifa puede tener como máximo dos decimales.");
        }

        int dias = cambios.getDias();
        if (dias < 1 || dias > 30) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 30 días.");
        }
    }
}