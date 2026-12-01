import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;

/** Pruebas de caja negra: entradas y salidas de los criterios Gherkin de la FPI-06 (sin mirar el código interno). */
public class CajaNegraTest {
    static BigDecimal bd(String valor) { return new BigDecimal(valor); }

    public static void main(String[] args) {
        Usuario gerente = new Usuario("gerente", Set.of(Rol.GERENTE));
        Usuario admin = new Usuario("admin", Set.of(Rol.EMPLEADO_ADMINISTRATIVO));
        Usuario fin = new Usuario("fin", Set.of(Rol.EMPLEADO_FINANCIERO));
        LocalDate d = LocalDate.of(2026, 3, 15);
        YearMonth mes = YearMonth.of(2026, 3);
        RepositorioEnMemoria repo = new RepositorioEnMemoria();
        repo.guardar(new Proveedor(1, "Proveedor de harina"));
        MovimientoService movimientos = new MovimientoService(repo);
        ComprasCreditoService compras = new ComprasCreditoService(repo, repo);
        BalanceService balance = new BalanceService(repo);

        movimientos.registrarIngreso(d, bd("50000"), "Pedido 30 galletas", admin);
        Probador.check("CN-01", "HU-01 G1 (PU-01): ingreso de 50.000 suma 50.000 al mes", "ingresos=50000", "ingresos=" + balance.calcular(mes, gerente).getIngresos().toPlainString());
        Probador.check("CN-02", "HU-01 G2 (PU-02): monto -5.000 se rechaza y el total no cambia", "IAE: El monto debe ser mayor a 0|50000",
                Probador.excepcion(() -> movimientos.registrarIngreso(d, bd("-5000"), "x", admin)) + "|" + balance.calcular(mes, gerente).getIngresos().toPlainString());
        Probador.check("CN-03", "HU-01 G2 (PU-03): monto 0 o vacío se rechaza", "IAE: El monto debe ser mayor a 0|IAE: El monto debe ser mayor a 0",
                Probador.excepcion(() -> movimientos.registrarIngreso(d, bd("0"), "x", admin)) + "|" + Probador.excepcion(() -> movimientos.registrarIngreso(d, null, "x", admin)));
        Probador.check("CN-04", "HU-02 G2 (PU-04): gasto sin categoría se rechaza", "IAE: Seleccione una categoría", Probador.excepcion(() -> movimientos.registrarGasto(d, bd("120000"), "", admin)));
        movimientos.registrarGasto(d, bd("120000"), "Materia prima", admin);
        Probador.check("CN-05", "HU-02 G1 (PU-05): gasto de 120.000 suma 120.000 a los egresos", "egresos=120000", "egresos=" + balance.calcular(mes, gerente).getEgresos().toPlainString());
        CompraACredito compra = compras.registrar(1, d, bd("300000"), "F-001", fin);
        Probador.check("CN-06", "HU-04 G1 (PU-09): compra a crédito pendiente cuenta como egreso del mes", "pendiente=true|egresos=420000", "pendiente=" + compra.estaPendiente() + "|egresos=" + balance.calcular(mes, gerente).getEgresos().toPlainString());
        compras.marcarPagada(compra, d.plusDays(10));
        Probador.check("CN-07", "HU-04 G2 (PU-10): al pagarla el egreso no se duplica", "pagada=true|egresos=420000", "pagada=" + compra.estaPagada() + "|egresos=" + balance.calcular(mes, gerente).getEgresos().toPlainString());

        RepositorioEnMemoria r2 = new RepositorioEnMemoria();
        MovimientoService m2 = new MovimientoService(r2);
        BalanceService b2 = new BalanceService(r2);
        m2.registrarIngreso(d, bd("1000000"), "ventas", admin);
        m2.registrarGasto(d, bd("600000"), "Materia prima", admin);
        Probador.check("CN-08", "HU-05 G1 (PU-11): ingresos 1.000.000 y gastos 600.000", "utilidad=400000", "utilidad=" + b2.calcular(mes, gerente).utilidad().toPlainString());
        RepositorioEnMemoria r3 = new RepositorioEnMemoria();
        new MovimientoService(r3).registrarIngreso(d, bd("500000"), "ventas", admin);
        new MovimientoService(r3).registrarGasto(d, bd("700000"), "Otro", admin);
        BalanceService b3 = new BalanceService(r3);
        Probador.check("CN-09", "HU-05 G2 (PU-12): pérdida y mes sin movimientos", "utilidad=-200000|0", "utilidad=" + b3.calcular(mes, gerente).utilidad().toPlainString() + "|" + b3.calcular(YearMonth.of(2025, 1), gerente).utilidad().toPlainString());
        Probador.check("CN-10", "RF-06 (PU-18): un empleado no puede consultar el balance", "SEC: Solo el gerente puede consultar el balance", Probador.excepcion(() -> b2.calcular(mes, admin)));
        LocalDate futura = LocalDate.now().plusDays(1);
        Probador.check("CN-11", "Regla de fechas (PU-21): ningún movimiento admite fecha futura",
                "IAE: La fecha no puede ser futura|IAE: La fecha no puede ser futura|IAE: La fecha no puede ser futura",
                Probador.excepcion(() -> m2.registrarIngreso(futura, bd("1"), "x", admin)) + "|" + Probador.excepcion(() -> m2.registrarGasto(futura, bd("1"), "Otro", admin)) + "|" + Probador.excepcion(() -> m2.registrarInversion(futura, bd("1"), "Horno", fin)));
        Probador.resumen("CajaNegraTest");
    }
}
