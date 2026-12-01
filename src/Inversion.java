import java.math.BigDecimal;
import java.time.LocalDate;

public class Inversion extends Movimiento {
    private final String destino;

    public Inversion(LocalDate fecha, BigDecimal monto, String destino, Usuario registradoPor) {
        super(fecha, monto, registradoPor);
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        if (fecha == null || fecha.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La fecha no puede ser futura");
        if (destino == null || destino.isBlank())
            throw new IllegalArgumentException("Indique el destino de la inversión");
        this.destino = destino;
    }

    public String getDestino() { return destino; }
    @Override public Contribucion contribucion() { return Contribucion.deInversion(monto); }
}
