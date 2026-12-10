import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;

/** Pruebas de comportamiento del MVP: se ejecutan SIN cambios antes y después del refactoring. */
public class MvpTest {
    static int pass = 0, fail = 0;
    static void check(String id, String caso, String esperado, String obtenido) {
        boolean ok = esperado.equals(obtenido);
        if (ok) pass++; else fail++;
        System.out.printf("%-4s| %-58s| %-34s| %-34s| %s%n", id, caso, esperado, obtenido, ok ? "PASA" : "FALLA");
    }
    static String excepcion(Runnable r) {
        try { r.run(); return "sin excepción"; }
        catch (IllegalArgumentException e) { return "IAE: " + e.getMessage(); }
        catch (IllegalStateException e)    { return "ISE: " + e.getMessage(); }
        catch (SecurityException e)        { return "SEC: " + e.getMessage(); }
    }
    static BigDecimal bd(String s) { return new BigDecimal(s); }

    public static void main(String[] args) {
        Usuario gerente = new Usuario("gerente", Set.of(Rol.GERENTE));
        Usuario admin   = new Usuario("admin", Set.of(Rol.EMPLEADO_ADMINISTRATIVO));
        Usuario fin     = new Usuario("fin", Set.of(Rol.EMPLEADO_FINANCIERO));
        LocalDate d = LocalDate.of(2026, 3, 15);
        LocalDate futura = LocalDate.now().plusDays(1);
        System.out.println("ID  | Caso                                                      | Esperado                          | Obtenido                          | Estado");
        System.out.println("-".repeat(150));

        check("M01", "Ingreso con monto 0", "IAE: El monto debe ser mayor a 0", excepcion(() -> new Ingreso(d, bd("0"), "venta", admin)));
        check("M02", "Gasto con monto negativo", "IAE: El monto debe ser mayor a 0", excepcion(() -> new Gasto(d, bd("-5"), "Materia prima", admin)));
        check("M03", "Inversión con fecha futura", "IAE: La fecha no puede ser futura", excepcion(() -> new Inversion(futura, bd("100"), "Horno", fin)));
        check("M04", "Gasto sin categoría", "IAE: Seleccione una categoría", excepcion(() -> new Gasto(d, bd("100"), " ", admin)));
        check("M05", "Inversión sin destino", "IAE: Indique el destino de la inversión", excepcion(() -> new Inversion(d, bd("100"), null, fin)));
        check("M06", "Compra con fecha futura", "IAE: La fecha no puede ser futura",
              excepcion(() -> new CompraACredito(futura, bd("100"), "F-1", new Proveedor(1, "P"), fin)));

        RepositorioEnMemoria repo = new RepositorioEnMemoria();
        repo.guardar(new Proveedor(1, "Proveedor de harina"));
        repo.guardar(new Proveedor(2, "Proveedor de empaques"));
        ComprasCreditoService compras = new ComprasCreditoService(repo, repo);
        CompraACredito c1 = compras.registrar(1, d, bd("300000"), "F-001", fin);
        check("C01", "Registrar compra a crédito válida", "pendiente=true", "pendiente=" + c1.estaPendiente());
        check("C02", "Referencia repetida del mismo proveedor", "IAE: Ya existe una compra con esa referencia para el proveedor",
              excepcion(() -> compras.registrar(1, d, bd("100"), " f-001 ", fin)));
        check("C03", "Misma referencia en otro proveedor", "sin excepción", excepcion(() -> compras.registrar(2, d, bd("100"), "F-001", fin)));
        check("C04", "Proveedor inexistente", "IAE: El proveedor no existe", excepcion(() -> compras.registrar(99, d, bd("100"), "X", fin)));
        check("C05", "Referencia vacía", "IAE: La referencia es obligatoria", excepcion(() -> compras.registrar(1, d, bd("100"), " ", fin)));
        check("C06", "Usuario nulo", "IAE: El usuario es obligatorio", excepcion(() -> compras.registrar(1, d, bd("100"), "Z", null)));
        check("C09", "Proveedor inexistente y referencia vacía a la vez", "IAE: El proveedor no existe", excepcion(() -> compras.registrar(99, d, bd("100"), " ", fin)));
        compras.marcarPagada(c1, d.plusDays(10));
        check("C07", "Marcar como pagada", "pagada=true", "pagada=" + c1.estaPagada());
        check("C08", "Marcar pagada dos veces", "ISE: La compra ya está pagada", excepcion(() -> compras.marcarPagada(c1, d.plusDays(11))));

        RepositorioEnMemoria r2 = new RepositorioEnMemoria();
        BalanceService balance = new BalanceService(r2);
        YearMonth mes = YearMonth.of(2026, 3);
        r2.guardar(new Ingreso(LocalDate.of(2026, 3, 5), bd("1000000"), "ventas", admin));
        r2.guardar(new Gasto(LocalDate.of(2026, 3, 6), bd("600000"), "Materia prima", admin));
        check("B01", "Ingresos 1.000.000 y gastos 600.000", "utilidad=400000", "utilidad=" + balance.calcular(mes, gerente).utilidad().toPlainString());
        r2.guardar(new Inversion(LocalDate.of(2026, 3, 7), bd("800000"), "Horno nuevo", fin));
        check("B02", "La inversión no resta de la utilidad", "utilidad=400000", "utilidad=" + balance.calcular(mes, gerente).utilidad().toPlainString());
        CompraACredito cp = new CompraACredito(LocalDate.of(2026, 3, 8), bd("300000"), "F-9", new Proveedor(1, "P"), fin);
        r2.guardar(cp);
        check("B03", "Compra pendiente cuenta como egreso del mes", "utilidad=100000", "utilidad=" + balance.calcular(mes, gerente).utilidad().toPlainString());
        cp.marcarComoPagada(LocalDate.of(2026, 4, 2));
        check("B04", "Al pagarla (otro mes) no duplica el egreso", "utilidad=100000", "utilidad=" + balance.calcular(mes, gerente).utilidad().toPlainString());
        r2.guardar(new Ingreso(LocalDate.of(2026, 4, 1), bd("999"), "otro mes", admin));
        check("B05", "Un movimiento de otro mes no entra", "ingresos=1000000", "ingresos=" + balance.calcular(mes, gerente).getIngresos().toPlainString());
        check("B06", "Mes sin movimientos", "0|0", balance.calcular(YearMonth.of(2025, 1), gerente).getIngresos().toPlainString() + "|" + balance.calcular(YearMonth.of(2025, 1), gerente).utilidad().toPlainString());
        check("B07", "Empleado no puede consultar el balance", "SEC: Solo el gerente puede consultar el balance", excepcion(() -> balance.calcular(mes, admin)));
        RepositorioEnMemoria r3 = new RepositorioEnMemoria();
        r3.guardar(new Ingreso(LocalDate.of(2026, 5, 1), bd("500000"), "v", admin));
        r3.guardar(new Gasto(LocalDate.of(2026, 5, 2), bd("700000"), "Otro", admin));
        check("B08", "Pérdida: utilidad negativa", "utilidad=-200000", "utilidad=" + new BalanceService(r3).calcular(YearMonth.of(2026, 5), gerente).utilidad().toPlainString());

        RepositorioEnMemoria r4 = new RepositorioEnMemoria();
        MovimientoService movs = new MovimientoService(r4);
        Ingreso ing = movs.registrarIngreso(d, bd("50000"), "Pedido 30 galletas", admin);
        check("N01", "Registrar ingreso válido lo guarda", "guardados=1|50000", "guardados=" + r4.todos().size() + "|" + ing.getMonto().toPlainString());
        check("N02", "Ingreso con monto -5000 se rechaza", "IAE: El monto debe ser mayor a 0", excepcion(() -> movs.registrarIngreso(d, bd("-5000"), "x", admin)));
        check("N03", "Tras el rechazo no se guardó nada más", "guardados=1", "guardados=" + r4.todos().size());
        check("N04", "Registrar con usuario nulo", "IAE: El usuario es obligatorio", excepcion(() -> movs.registrarGasto(d, bd("100"), "Otro", null)));

        System.out.println("-".repeat(150));
        System.out.println("Resumen: " + pass + " pasan, " + fail + " fallan, " + (pass + fail) + " casos.");
        if (fail > 0) System.exit(1);
    }
}
