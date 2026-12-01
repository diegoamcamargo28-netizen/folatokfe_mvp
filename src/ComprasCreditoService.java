import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public class ComprasCreditoService {
    private final ProveedorRepositorio provRepo;
    private final CompraRepositorio compraRepo;

    public ComprasCreditoService(ProveedorRepositorio provRepo, CompraRepositorio compraRepo) {
        this.provRepo = provRepo;
        this.compraRepo = compraRepo;
    }

    public CompraACredito registrar(long id, LocalDate f, BigDecimal m, String ref, Usuario u) {
        if (u == null) { throw new IllegalArgumentException("El usuario es obligatorio"); }
        Optional<Proveedor> p = provRepo.buscarPorId(id);
        if (p.isEmpty()) { throw new IllegalArgumentException("El proveedor no existe"); }
        if (ref == null || ref.isBlank()) { throw new IllegalArgumentException("La referencia es obligatoria"); }
        boolean dup = compraRepo.existeReferencia(p.get(), ref.trim());
        if (dup) { throw new IllegalArgumentException("Ya existe una compra con esa referencia para el proveedor"); }
        CompraACredito c = new CompraACredito(f, m, ref.trim(), p.get(), u);
        compraRepo.guardar(c);
        return c;
    }

    public void marcarPagada(CompraACredito c, LocalDate fp) {
        c.marcarComoPagada(fp);
    }
}
