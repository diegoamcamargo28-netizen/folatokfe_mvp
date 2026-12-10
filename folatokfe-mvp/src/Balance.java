import java.math.BigDecimal;
import java.time.YearMonth;

/** Balance mensual: se calcula, no se guarda (RN-03). Utilidad = ingresos - egresos; las inversiones no restan. */
public class Balance {
    private final YearMonth mes;
    private final BigDecimal ingresos;
    private final BigDecimal egresos;
    private final BigDecimal inversiones;

    public Balance(YearMonth mes, BigDecimal ingresos, BigDecimal egresos, BigDecimal inversiones) {
        this.mes = mes; this.ingresos = ingresos; this.egresos = egresos; this.inversiones = inversiones;
    }

    public YearMonth getMes()          { return mes; }
    public BigDecimal getIngresos()    { return ingresos; }
    public BigDecimal getEgresos()     { return egresos; }
    public BigDecimal getInversiones() { return inversiones; }
    public BigDecimal utilidad()       { return ingresos.subtract(egresos); }
}
