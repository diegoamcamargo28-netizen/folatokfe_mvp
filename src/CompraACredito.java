import java.math.BigDecimal;
import java.time.LocalDate;

public class CompraACredito extends Movimiento {
    private final String referencia;
    private final Proveedor proveedor;
    private String estado = "pendiente";   // pendiente | pagada
    private LocalDate fechaPago;

    public CompraACredito(LocalDate fecha, BigDecimal monto, String referencia, Proveedor proveedor, Usuario registradoPor) {
        super(fecha, monto, registradoPor);
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        if (fecha == null || fecha.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La fecha no puede ser futura");
        this.referencia = referencia;
        this.proveedor = proveedor;
    }

    public String getReferencia() { return referencia; }
    public Proveedor getProveedor() { return proveedor; }
    public LocalDate getFechaPago() { return fechaPago; }
    public boolean estaPendiente() { return estado.equals("pendiente"); }
    public boolean estaPagada() { return estado.equals("pagada"); }

    // marca la compra como pagada
    public void marcarComoPagada(LocalDate fechaPago) {
        if (estado.equals("pagada")) throw new IllegalStateException("La compra ya está pagada");
        if (fechaPago == null || fechaPago.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La fecha de pago no puede ser futura");
        this.estado = "pagada";
        this.fechaPago = fechaPago;
    }

    @Override public Contribucion contribucion() { return Contribucion.deEgreso(monto); }
}
