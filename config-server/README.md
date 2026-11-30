    # Config Server

Lee los YAML desde el repositorio Git remoto indicado por `CONFIG_GIT_URI`. La carpeta `config-repo/` del repositorio remoto se incorpora mediante `search-paths`.

Antes de arrancar, definir `CONFIG_GIT_URI` y, opcionalmente, `CONFIG_GIT_BRANCH` (por defecto `main`). El archivo `application.yml` local solo contiene la configuración propia del servidor; los puertos y la URL de Eureka de los servicios de negocio están en el repositorio remoto.
