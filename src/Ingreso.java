import java.math.BigDecimal;
import java.time.LocalDate;

public class Ingreso extends Movimiento {
    private final String concepto;

    public Ingreso(LocalDate fecha, BigDecimal monto, String concepto, Usuario registradoPor) {
        super(fecha, monto, registradoPor);
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        if (fecha == null || fecha.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La fecha no puede ser futura");
        this.concepto = concepto;
    }

    public String getConcepto() { return concepto; }
    @Override public Contribucion contribucion() { return Contribucion.deIngreso(monto); }
}
