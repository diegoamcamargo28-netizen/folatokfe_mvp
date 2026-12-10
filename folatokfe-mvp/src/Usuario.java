import java.util.EnumSet;
import java.util.Set;

public class Usuario {
    private final String nombreUsuario;
    private final Set<Rol> roles;

    public Usuario(String nombreUsuario, Set<Rol> roles) {
        if (nombreUsuario == null || nombreUsuario.isBlank())
            throw new IllegalArgumentException("El nombre de usuario es obligatorio");
        if (roles == null || roles.isEmpty())
            throw new IllegalArgumentException("El usuario debe tener al menos un rol");
        this.nombreUsuario = nombreUsuario;
        this.roles = EnumSet.copyOf(roles);
    }

    public boolean tieneRol(Rol rol) { return roles.contains(rol); }
    public String getNombreUsuario() { return nombreUsuario; }
}
