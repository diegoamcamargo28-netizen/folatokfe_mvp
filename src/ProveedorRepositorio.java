import java.util.Optional;

public interface ProveedorRepositorio {
    Optional<Proveedor> buscarPorId(long id);
    void guardar(Proveedor proveedor);
}
