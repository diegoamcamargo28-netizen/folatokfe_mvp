import java.math.BigDecimal;
import java.time.LocalDate;

public class Ingreso extends Movimiento {
    private final String concepto;

    public Ingreso(LocalDate fecha, BigDecimal monto, String concepto, Usuario registradoPor) {
        super(fecha, monto, registradoPor);
        this.concepto = concepto;
    }

    public String getConcepto() { return concepto; }
    @Override public Contribucion contribucion() { return Contribucion.deIngreso(getMonto()); }
}
