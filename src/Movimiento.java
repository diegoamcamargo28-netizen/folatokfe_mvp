import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public abstract class Movimiento {
    private final LocalDate fecha;
    private final BigDecimal monto;
    private final Usuario registradoPor;

    protected Movimiento(LocalDate fecha, BigDecimal monto, Usuario registradoPor) {
        exigirMontoPositivo(monto);
        exigirFechaNoFutura(fecha, "La fecha no puede ser futura");
        this.fecha = fecha;
        this.monto = monto;
        this.registradoPor = registradoPor;
    }

    /** Regla RN-01 en un solo lugar: antes estaba copiada en cuatro constructores. */
    private static void exigirMontoPositivo(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
    }

    protected static void exigirFechaNoFutura(LocalDate fecha, String mensaje) {
        if (fecha == null || fecha.isAfter(LocalDate.now()))
            throw new IllegalArgumentException(mensaje);
    }

    public boolean perteneceA(YearMonth mes) { return YearMonth.from(fecha).equals(mes); }

    public LocalDate getFecha()       { return fecha; }
    public BigDecimal getMonto()      { return monto; }
    public Usuario getRegistradoPor() { return registradoPor; }

    public abstract Contribucion contribucion();
}
