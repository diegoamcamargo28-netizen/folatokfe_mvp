import java.math.BigDecimal;
import java.time.LocalDate;

public class Gasto extends Movimiento {
    private final String categoria;

    public Gasto(LocalDate fecha, BigDecimal monto, String categoria, Usuario registradoPor) {
        super(fecha, monto, registradoPor);
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        if (fecha == null || fecha.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La fecha no puede ser futura");
        if (categoria == null || categoria.isBlank())
            throw new IllegalArgumentException("Seleccione una categoría");
        this.categoria = categoria;
    }

    public String getCategoria() { return categoria; }
    @Override public Contribucion contribucion() { return Contribucion.deEgreso(monto); }
}
