public class Proveedor {
    private final long id;
    private final String nombre;

    public Proveedor(long id, String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio");
        this.id = id;
        this.nombre = nombre;
    }

    public long getId() { return id; }
    public String getNombre() { return nombre; }
}
