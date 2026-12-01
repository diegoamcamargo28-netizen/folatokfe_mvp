import java.math.BigDecimal;

/** Aporte de un movimiento al balance: cuánto suma a ingresos, a egresos o a inversiones. */
public record Contribucion(BigDecimal ingreso, BigDecimal egreso, BigDecimal inversion) {
    public static Contribucion deIngreso(BigDecimal monto)   { return new Contribucion(monto, BigDecimal.ZERO, BigDecimal.ZERO); }
    public static Contribucion deEgreso(BigDecimal monto)    { return new Contribucion(BigDecimal.ZERO, monto, BigDecimal.ZERO); }
    public static Contribucion deInversion(BigDecimal monto) { return new Contribucion(BigDecimal.ZERO, BigDecimal.ZERO, monto); }
}
