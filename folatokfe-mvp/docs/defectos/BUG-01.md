# BUG-01 — Se acepta pagar una compra con fecha anterior a la compra
- **Estado:** Cerrado (verificado)
- **Severidad:** Media. **Detectado por:** U13 (valores límite, caja negra del CU-01).
- **Pasos para reproducir:** 1) Crear un proveedor. 2) Registrar una compra a crédito con fecha 15/03/2026. 3) Llamar a marcarComoPagada con fecha 14/03/2026.
- **Resultado esperado:** IllegalArgumentException "La fecha de pago no puede ser anterior a la fecha de la compra".
- **Resultado obtenido:** sin excepción; la compra queda pagada con fecha de pago anterior a la compra.
- **Entorno:** OpenJDK 21 (Ubuntu 24.04), compilación con javac 21, pruebas con scripts/ci.sh.
- **Historial:** Abierto (suite FPI-14) -> En progreso -> En revisión (PR #7, ci verde) -> Cerrado (U13 pasa; 27 + 14 + 11 pruebas sin regresión).
- **Corrección:** CompraACredito.marcarComoPagada rechaza fechaPago anterior a la fecha de la compra; U13 pasó de defecto conocido a prueba obligatoria.
