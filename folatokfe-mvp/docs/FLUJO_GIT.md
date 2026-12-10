# Flujo de trabajo (GitHub Flow)

1. `main` es la línea base: protegida, sin commits directos.
2. Cada tarea vive en una rama de corta vida: `feature/...`, `fix/...`, `refactor/...`, `test/...`, `docs/...`, `ci/...`.
3. Commits atómicos con mensaje "tipo: qué cambia" y cuerpo con el porqué.
4. Se abre un Pull Request con la plantilla; se revisa con la lista de verificación.
5. Se fusiona con `--no-ff` (un commit de mezcla por PR) y se borra la rama.
6. Los releases se etiquetan con SemVer (vMAYOR.MENOR.PARCHE).

## Configuración en GitHub (Settings > Branches > Add rule > main)
- Require a pull request before merging (1 aprobación).
- Require status checks to pass before merging (verificación "ci", desde la FPI-15).
- Do not allow bypassing the above settings.
