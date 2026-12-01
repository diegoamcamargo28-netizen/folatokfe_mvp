import java.math.BigDecimal;
import java.time.YearMonth;

public class BalanceService {
    private final MovimientoRepositorio repo;

    public BalanceService(MovimientoRepositorio repo) { this.repo = repo; }

    // calcula el balance del mes
    public Balance calcular(YearMonth mes, Usuario u) {
        if (!u.tieneRol(Rol.GERENTE)) throw new SecurityException("Solo el gerente puede consultar el balance");
        BigDecimal i = BigDecimal.ZERO;
        BigDecimal e = BigDecimal.ZERO;
        BigDecimal inv = BigDecimal.ZERO;
        for (Movimiento m : repo.todos()) {
            // solo los del mes
            if (m.getFecha().getYear() == mes.getYear() && m.getFecha().getMonthValue() == mes.getMonthValue()) {
                Contribucion c = m.contribucion();
                i = i.add(c.ingreso());
                e = e.add(c.egreso());
                inv = inv.add(c.inversion());
            }
        }
        return new Balance(mes, i, e, inv);
    }
}
