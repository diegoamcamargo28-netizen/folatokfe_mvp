/** Validaciones comunes de los servicios. */
public final class Validaciones {
    private Validaciones() { }

    public static void exigirUsuario(Usuario usuario) {
        if (usuario == null) throw new IllegalArgumentException("El usuario es obligatorio");
    }
}
