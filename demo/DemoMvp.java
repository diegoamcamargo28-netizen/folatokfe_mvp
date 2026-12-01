import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Set;

/** Demostración del flujo crítico del MVP (capa de dominio y servicios) con datos que simulan la operación de Folatokfe. */
public class DemoMvp {
    static BigDecimal bd(String v) { return new BigDecimal(v); }
    static String cop(BigDecimal v) { return String.format(Locale.forLanguageTag("es-CO"), "$%,.0f", v); }
    static String intento(Runnable r) {
        try { r.run(); return "ACEPTADO"; } catch (RuntimeException e) { return "RECHAZADO -> " + e.getMessage(); }
    }
    static void balance(String titulo, BalanceService bs, YearMonth mes, Usuario u) {
        Balance b = bs.calcular(mes, u);
        System.out.println(titulo);
        System.out.println("   Ingresos:    " + cop(b.getIngresos()));
        System.out.println("   Egresos:     " + cop(b.getEgresos()) + "  (gastos + compras a crédito)");
        System.out.println("   Inversiones: " + cop(b.getInversiones()) + "  (no restan de la utilidad)");
        System.out.println("   UTILIDAD:    " + cop(b.utilidad()));
    }

    public static void main(String[] args) {
        Usuario gerente = new Usuario("gerente", Set.of(Rol.GERENTE));
        Usuario admin = new Usuario("empleado.administrativo", Set.of(Rol.EMPLEADO_ADMINISTRATIVO));
        Usuario fin = new Usuario("empleado.financiero", Set.of(Rol.EMPLEADO_FINANCIERO));
        RepositorioEnMemoria repo = new RepositorioEnMemoria();
        repo.guardar(new Proveedor(1, "Proveedor de harina"));
        MovimientoService mov = new MovimientoService(repo);
        ComprasCreditoService compras = new ComprasCreditoService(repo, repo);
        BalanceService balance = new BalanceService(repo);
        YearMonth mes = YearMonth.of(2026, 10);

        System.out.println("=== DEMO DEL MVP - Folatokfe Galletas Personalizadas (octubre de 2026) ===");
        System.out.println("\n1) Empleado administrativo registra ventas y gastos (HU-01, HU-02)");
        mov.registrarIngreso(LocalDate.of(2026, 10, 5), bd("450000"), "Pedido 90 galletas", admin);
        mov.registrarIngreso(LocalDate.of(2026, 10, 12), bd("550000"), "Pedido de evento", admin);
        mov.registrarGasto(LocalDate.of(2026, 10, 6), bd("400000"), "Materia prima", admin);
        mov.registrarGasto(LocalDate.of(2026, 10, 7), bd("120000"), "Empaque", admin);
        mov.registrarGasto(LocalDate.of(2026, 10, 8), bd("80000"), "Transporte", admin);
        System.out.println("   2 ingresos y 3 gastos registrados.");

        System.out.println("\n2) Empleado financiero registra una inversión (HU-03)");
        mov.registrarInversion(LocalDate.of(2026, 10, 8), bd("800000"), "Horno nuevo", fin);
        System.out.println("   Inversión de " + cop(bd("800000")) + " en horno nuevo registrada.");

        System.out.println("\n3) FLUJO CRÍTICO: compra de insumos a crédito (CU-01, HU-04)");
        CompraACredito compra = compras.registrar(1, LocalDate.of(2026, 10, 9), bd("300000"), "F-001", fin);
        System.out.println("   Compra " + compra.getReferencia() + " por " + cop(compra.getMonto()) + " -> estado pendiente: " + compra.estaPendiente());
        balance("\n4) Balance de octubre con la compra PENDIENTE (HU-05, solo gerente)", balance, mes, gerente);
        compras.marcarPagada(compra, LocalDate.of(2026, 10, 14));
        System.out.println("\n5) La compra se paga el 14/10 -> pagada: " + compra.estaPagada());
        balance("   Balance después del pago (el egreso NO se duplica)", balance, mes, gerente);

        System.out.println("\n6) Reglas de negocio protegiendo los datos");
        System.out.println("   Referencia repetida F-001:       " + intento(() -> compras.registrar(1, LocalDate.of(2026, 10, 10), bd("100"), "f-001", fin)));
        System.out.println("   Ingreso con monto -5.000:        " + intento(() -> mov.registrarIngreso(LocalDate.of(2026, 10, 10), bd("-5000"), "x", admin)));
        CompraACredito otra = compras.registrar(1, LocalDate.of(2026, 10, 10), bd("50000"), "F-002", fin);
        System.out.println("   Pagar F-002 (10/10) el 01/10:    " + intento(() -> compras.marcarPagada(otra, LocalDate.of(2026, 10, 1))));
        System.out.println("   Empleado consulta el balance:    " + intento(() -> balance.calcular(mes, admin)));
        System.out.println("\n=== FIN DE LA DEMO ===");
    }
}
