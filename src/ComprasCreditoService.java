import java.math.BigDecimal;
import java.time.LocalDate;

public class ComprasCreditoService {
    private final ProveedorRepositorio proveedores;
    private final CompraRepositorio compras;

    public ComprasCreditoService(ProveedorRepositorio proveedores, CompraRepositorio compras) {
        this.proveedores = proveedores;
        this.compras = compras;
    }

    public CompraACredito registrar(long proveedorId, LocalDate fecha, BigDecimal monto, String referencia, Usuario usuario) {
        exigirUsuario(usuario);
        Proveedor proveedor = buscarProveedor(proveedorId);
        String referenciaLimpia = limpiarReferencia(referencia);
        exigirReferenciaNoRepetida(proveedor, referenciaLimpia);

        CompraACredito compra = new CompraACredito(fecha, monto, referenciaLimpia, proveedor, usuario);
        compras.guardar(compra);
        return compra;
    }

    public void marcarPagada(CompraACredito compra, LocalDate fechaPago) {
        compra.marcarComoPagada(fechaPago);
    }

    private static void exigirUsuario(Usuario usuario) {
        if (usuario == null) throw new IllegalArgumentException("El usuario es obligatorio");
    }

    private Proveedor buscarProveedor(long proveedorId) {
        return proveedores.buscarPorId(proveedorId)
                .orElseThrow(() -> new IllegalArgumentException("El proveedor no existe"));
    }

    private static String limpiarReferencia(String referencia) {
        if (referencia == null || referencia.isBlank())
            throw new IllegalArgumentException("La referencia es obligatoria");
        return referencia.trim();
    }

    private void exigirReferenciaNoRepetida(Proveedor proveedor, String referencia) {
        if (compras.existeReferencia(proveedor, referencia))
            throw new IllegalArgumentException("Ya existe una compra con esa referencia para el proveedor");
    }
}
