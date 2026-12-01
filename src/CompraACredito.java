import java.math.BigDecimal;
import java.time.LocalDate;

public class CompraACredito extends Movimiento {
    private final String referencia;
    private final Proveedor proveedor;
    private EstadoCompra estado = EstadoCompra.PENDIENTE;
    private LocalDate fechaPago;

    public CompraACredito(LocalDate fecha, BigDecimal monto, String referencia, Proveedor proveedor, Usuario registradoPor) {
        super(fecha, monto, registradoPor);
        this.referencia = referencia;
        this.proveedor = proveedor;
    }

    public String getReferencia()   { return referencia; }
    public Proveedor getProveedor() { return proveedor; }
    public LocalDate getFechaPago() { return fechaPago; }
    public boolean estaPendiente()  { return estado == EstadoCompra.PENDIENTE; }
    public boolean estaPagada()     { return estado == EstadoCompra.PAGADA; }

    public void marcarComoPagada(LocalDate fechaPago) {
        if (estaPagada()) throw new IllegalStateException("La compra ya está pagada");
        exigirFechaNoFutura(fechaPago, "La fecha de pago no puede ser futura");
        if (fechaPago.isBefore(getFecha()))
            throw new IllegalArgumentException("La fecha de pago no puede ser anterior a la fecha de la compra");
        this.estado = EstadoCompra.PAGADA;
        this.fechaPago = fechaPago;
    }

    @Override public Contribucion contribucion() { return Contribucion.deEgreso(getMonto()); }
}
