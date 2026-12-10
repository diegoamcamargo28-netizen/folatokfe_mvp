import java.math.BigDecimal;
import java.time.LocalDate;

/** Casos de uso HU-01, HU-02 y HU-03: registrar ingresos, gastos e inversiones. */
public class MovimientoService {
    private final MovimientoRepositorio movimientos;

    public MovimientoService(MovimientoRepositorio movimientos) { this.movimientos = movimientos; }

    public Ingreso registrarIngreso(LocalDate fecha, BigDecimal monto, String concepto, Usuario usuario) {
        Validaciones.exigirUsuario(usuario);
        Ingreso ingreso = new Ingreso(fecha, monto, concepto, usuario);
        movimientos.guardar(ingreso);
        return ingreso;
    }

    public Gasto registrarGasto(LocalDate fecha, BigDecimal monto, String categoria, Usuario usuario) {
        Validaciones.exigirUsuario(usuario);
        Gasto gasto = new Gasto(fecha, monto, categoria, usuario);
        movimientos.guardar(gasto);
        return gasto;
    }

    public Inversion registrarInversion(LocalDate fecha, BigDecimal monto, String destino, Usuario usuario) {
        Validaciones.exigirUsuario(usuario);
        Inversion inversion = new Inversion(fecha, monto, destino, usuario);
        movimientos.guardar(inversion);
        return inversion;
    }
}
