# BUG-02 — NullPointerException al consultar el balance con usuario nulo
- **Estado:** Abierto
- **Severidad:** Baja (el flujo normal siempre envía usuario). **Detectado por:** U14.
- **Pasos para reproducir:** 1) Crear BalanceService con un repositorio vacío. 2) Llamar a calcular(marzo 2026, null).
- **Resultado esperado:** IllegalArgumentException "El usuario es obligatorio" (mismo criterio que ComprasCreditoService y MovimientoService).
- **Resultado obtenido:** NullPointerException sin mensaje útil.
- **Entorno:** OpenJDK 21 (Ubuntu 24.04), compilación con javac 21.
- **Historial:** Abierto (suite FPI-14).
