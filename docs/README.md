# Documentación de la fase 1

- `modelo-relacional.md` — convenciones, diccionario de las 24 tablas, FKs,
  trigger obligatorio y reglas que no cubre solo la BD. **Sin diagrama ER**.
- `compatibilidad.md` — contrato de CSV/JSON y del `Pago` legacy de repostaje;
  impacto de la ampliación sobre el proyecto activo `Ejercicio_Gasolinera_IA`.
- `reglas-negocio.md` — reglas garantizadas por BD/trigger o por el dominio Java
  frente a reglas pendientes de validación transaccional, con propuesta y evidencias.
- `decisiones-java.md` — justificación del modelo de dominio (32 clases/enums),
  estrategia de modalidades y correspondencia Java ↔ MySQL.
- `operaciones-jdbc-futuras.md` — tres operaciones previstas para la fase 2, con
  entradas, reglas y transacciones, sin implementarlas todavía.
- `../AUDITORIA_IA.odt` — tres intervenciones de IA en la raíz del repositorio.
