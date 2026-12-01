import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import java.util.Set;

/** Pruebas unitarias (FPI-14): dobles de prueba, caja blanca (camino básico) y valores límite. */
public class PruebasUnitarias {

    /** STUB: devuelve una respuesta fija; no se verifica cuántas veces se llamó. */
    static class ProveedorStub implements ProveedorRepositorio {
        private final Optional<Proveedor> respuesta;
        ProveedorStub(Proveedor proveedor) { this.respuesta = Optional.ofNullable(proveedor); }
        @Override public Optional<Proveedor> buscarPorId(long id) { return respuesta; }
        @Override public void guardar(Proveedor proveedor) { throw new UnsupportedOperationException("no se usa en estas pruebas"); }
    }

    /** MOCK: registra las llamadas a guardar para verificar la interacción. */
    static class CompraMock implements CompraRepositorio {
        private final boolean existe;
        int llamadasGuardar = 0;
        CompraMock(boolean existe) { this.existe = existe; }
        @Override public boolean existeReferencia(Proveedor proveedor, String referencia) { return existe; }
        @Override public void guardar(CompraACredito compra) { llamadasGuardar++; }
    }

    static BigDecimal bd(String valor) { return new BigDecimal(valor); }

    public static void main(String[] args) {
        Usuario fin = new Usuario("fin", Set.of(Rol.EMPLEADO_FINANCIERO));
        Usuario admin = new Usuario("admin", Set.of(Rol.EMPLEADO_ADMINISTRATIVO));
        LocalDate d = LocalDate.of(2026, 3, 15);
        Proveedor prov = new Proveedor(1, "Proveedor de harina");

        // ---- 1. Dobles de prueba ----
        CompraACredito c1 = new ComprasCreditoService(new ProveedorStub(prov), new CompraMock(false))
                .registrar(1, d, bd("300000"), "  F-001 ", fin);
        Probador.check("U01", "Stub: registrar devuelve una compra pendiente con la referencia limpia", "F-001|true", c1.getReferencia() + "|" + c1.estaPendiente());
        CompraMock m2 = new CompraMock(false);
        new ComprasCreditoService(new ProveedorStub(prov), m2).registrar(1, d, bd("100"), "F-2", fin);
        Probador.check("U02", "Mock: guardar se llama exactamente 1 vez", "1", String.valueOf(m2.llamadasGuardar));
        CompraMock m3 = new CompraMock(true);
        String r3 = Probador.excepcion(() -> new ComprasCreditoService(new ProveedorStub(prov), m3).registrar(1, d, bd("100"), "F-3", fin));
        Probador.check("U03", "Mock: con referencia repetida no se guarda nada (RN-06)", "IAE: Ya existe una compra con esa referencia para el proveedor|0", r3 + "|" + m3.llamadasGuardar);
        Probador.check("U04", "Stub: proveedor inexistente", "IAE: El proveedor no existe",
                Probador.excepcion(() -> new ComprasCreditoService(new ProveedorStub(null), new CompraMock(false)).registrar(9, d, bd("100"), "F", fin)));

        // ---- 2. Caja blanca: RepositorioEnMemoria.existeReferencia, V(G) = 5 (for + if + 2 operadores &&) ----
        RepositorioEnMemoria r = new RepositorioEnMemoria();
        Probador.check("U05", "Camino 1: lista vacía", "false", String.valueOf(r.existeReferencia(prov, "F-001")));
        r.guardar(new Ingreso(d, bd("10"), "venta", admin));
        Probador.check("U06", "Camino 2: hay movimientos pero ninguno es una compra", "false", String.valueOf(r.existeReferencia(prov, "F-001")));
        r.guardar(new CompraACredito(d, bd("10"), "F-001", new Proveedor(2, "Otro proveedor"), fin));
        Probador.check("U07", "Camino 3: compra de otro proveedor con la misma referencia", "false", String.valueOf(r.existeReferencia(prov, "F-001")));
        r.guardar(new CompraACredito(d, bd("10"), "F-002", prov, fin));
        Probador.check("U08", "Camino 4: mismo proveedor, otra referencia", "false", String.valueOf(r.existeReferencia(prov, "F-001")));
        r.guardar(new CompraACredito(d, bd("10"), "F-001", prov, fin));
        Probador.check("U09", "Camino 5: mismo proveedor y referencia (otro uso de mayúsculas)", "true", String.valueOf(r.existeReferencia(prov, "f-001")));

        Probador.resumen("PruebasUnitarias");
    }
}
