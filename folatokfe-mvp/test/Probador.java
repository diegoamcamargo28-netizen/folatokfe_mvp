/** Utilidad mínima de pruebas (sin dependencias externas): imprime caso, esperado, obtenido y estado. */
public final class Probador {
    private static int pasan = 0, fallan = 0, conocidos = 0;

    private Probador() { }

    public static void check(String id, String caso, String esperado, String obtenido) {
        boolean ok = esperado.equals(obtenido);
        if (ok) pasan++; else fallan++;
        System.out.printf("%-6s| %-64s| %-34s| %-34s| %s%n", id, caso, esperado, obtenido, ok ? "PASA" : "FALLA");
    }

    /** Defecto ya reportado: si todavía falla no rompe la suite; al corregirlo se cambia por check(). */
    public static void checkDefecto(String id, String bug, String caso, String esperado, String obtenido) {
        boolean ok = esperado.equals(obtenido);
        if (ok) pasan++; else conocidos++;
        System.out.printf("%-6s| %-64s| %-34s| %-34s| %s%n", id, caso, esperado, obtenido,
                ok ? "PASA (" + bug + " corregido)" : "FALLA - DEFECTO CONOCIDO " + bug);
    }

    public static String excepcion(Runnable accion) {
        try { accion.run(); return "sin excepción"; }
        catch (IllegalArgumentException e) { return "IAE: " + e.getMessage(); }
        catch (IllegalStateException e)    { return "ISE: " + e.getMessage(); }
        catch (SecurityException e)        { return "SEC: " + e.getMessage(); }
        catch (RuntimeException e)         { return "EXC: " + e.getClass().getSimpleName(); }
    }

    public static void resumen(String suite) {
        System.out.println("Resumen " + suite + ": " + pasan + " pasan, " + fallan + " fallan, " + conocidos
                + " defectos conocidos, " + (pasan + fallan + conocidos) + " casos.");
        if (fallan > 0) System.exit(1);
    }
}
