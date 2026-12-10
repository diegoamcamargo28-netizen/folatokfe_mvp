import java.util.List;

public interface MovimientoRepositorio {
    void guardar(Movimiento movimiento);
    List<Movimiento> todos();
}
