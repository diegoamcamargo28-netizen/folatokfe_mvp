public interface CompraRepositorio {
    boolean existeReferencia(Proveedor proveedor, String referencia);
    void guardar(CompraACredito compra);
}
