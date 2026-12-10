import java.math.BigDecimal;
import java.time.LocalDate;

public class Inversion extends Movimiento {
    private final String destino;

    public Inversion(LocalDate fecha, BigDecimal monto, String destino, Usuario registradoPor) {
        super(fecha, monto, registradoPor);
        if (destino == null || destino.isBlank())
            throw new IllegalArgumentException("Indique el destino de la inversión");
        this.destino = destino;
    }

    public String getDestino() { return destino; }
    @Override public Contribucion contribucion() { return Contribucion.deInversion(getMonto()); }
}
