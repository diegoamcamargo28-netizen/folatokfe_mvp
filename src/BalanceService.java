import java.math.BigDecimal;
import java.util.Objects;
import java.time.YearMonth;

public class BalanceService {
    private final MovimientoRepositorio movimientos;

    public BalanceService(MovimientoRepositorio movimientos) { this.movimientos = movimientos; }

    public Balance calcular(YearMonth mes, Usuario usuario) {
        exigirGerente(usuario);
        BigDecimal ingresos = BigDecimal.ZERO;
        BigDecimal egresos = BigDecimal.ZERO;
        BigDecimal inversiones = BigDecimal.ZERO;
        for (Movimiento movimiento : movimientos.todos()) {
            if (!movimiento.perteneceA(mes)) continue;
            Contribucion aporte = movimiento.contribucion();
            ingresos = ingresos.add(aporte.ingreso());
            egresos = egresos.add(aporte.egreso());
            inversiones = inversiones.add(aporte.inversion());
        }
        return new Balance(mes, ingresos, egresos, inversiones);
    }

    private static void exigirGerente(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario es obligatorio");
        if (!usuario.tieneRol(Rol.GERENTE))
            throw new SecurityException("Solo el gerente puede consultar el balance");
    }
}
