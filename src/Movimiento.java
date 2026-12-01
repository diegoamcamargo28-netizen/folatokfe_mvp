import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public abstract class Movimiento {
    protected final LocalDate fecha;
    protected final BigDecimal monto;
    protected final Usuario registradoPor;

    protected Movimiento(LocalDate fecha, BigDecimal monto, Usuario registradoPor) {
        this.fecha = fecha;
        this.monto = monto;
        this.registradoPor = registradoPor;
    }

    public LocalDate getFecha() { return fecha; }
    public BigDecimal getMonto() { return monto; }
    public Usuario getRegistradoPor() { return registradoPor; }

    public boolean perteneceA(YearMonth mes) { return YearMonth.from(fecha).equals(mes); }

    public abstract Contribucion contribucion();
}
