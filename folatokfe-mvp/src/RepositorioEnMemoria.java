import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Persistencia temporal en memoria (deuda técnica TD-01: se reemplaza por SQLite antes de cerrar el incremento 2). */
public class RepositorioEnMemoria implements ProveedorRepositorio, CompraRepositorio, MovimientoRepositorio {
    private final Map<Long, Proveedor> proveedores = new HashMap<>();
    private final List<Movimiento> movimientos = new ArrayList<>();

    @Override public Optional<Proveedor> buscarPorId(long id) { return Optional.ofNullable(proveedores.get(id)); }
    @Override public void guardar(Proveedor proveedor)        { proveedores.put(proveedor.getId(), proveedor); }
    @Override public void guardar(Movimiento movimiento)      { movimientos.add(movimiento); }
    @Override public void guardar(CompraACredito compra)      { movimientos.add(compra); }
    @Override public List<Movimiento> todos()                 { return List.copyOf(movimientos); }

    @Override public boolean existeReferencia(Proveedor proveedor, String referencia) {
        for (Movimiento m : movimientos) {
            if (m instanceof CompraACredito c
                    && c.getProveedor().getId() == proveedor.getId()
                    && c.getReferencia().equalsIgnoreCase(referencia)) return true;
        }
        return false;
    }
}
