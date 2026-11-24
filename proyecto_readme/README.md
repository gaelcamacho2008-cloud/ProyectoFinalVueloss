# Cómo subir un proyecto a GitHub con NetBeans 25

Guía paso a paso del proceso usado para publicar el proyecto **ProyectoFinalVueloss** en GitHub desde Apache NetBeans 25, autenticando con un token personal de acceso (PAT).

- **Repositorio:** https://github.com/gaelcamacho2008-cloud/ProyectoFinalVueloss.git
- **IDE:** Apache NetBeans 25
- **Autenticación:** HTTPS con token personal de acceso

> 📌 Las capturas de esta guía son de ejemplo (usan otros nombres de repositorio y usuario); los pasos son los mismos.

---

## 1. Requisitos previos

- Tener instalado **Git** (https://git-scm.com). Verificar en una terminal:
  ```bash
  git --version
  ```
- Tener **Apache NetBeans 25** instalado (el soporte de Git viene incluido).
- Tener una **cuenta de GitHub**.
- Tener el proyecto abierto en NetBeans.

---

## 2. Crear el repositorio en GitHub

1. Entrar a https://github.com e iniciar sesión.
2. Clic en **New** (o el botón **+** > **New repository**).
3. Escribir el nombre del repositorio: `ProyectoFinalVueloss`.
4. Elegir visibilidad (público o privado).
5. **No** marcar la opción de crear README, `.gitignore` ni licencia (el repositorio debe quedar vacío para evitar conflictos en el primer push).
6. Clic en **Create repository** y copiar la URL HTTPS:
   ```
   https://github.com/gaelcamacho2008-cloud/ProyectoFinalVueloss.git
   ```

![Crear un nuevo repositorio: README, .gitignore y licencia desactivados](images/01-crear-repositorio.jpeg)

Una vez creado, GitHub muestra la sección **Quick setup** con la URL HTTPS lista para copiar:

![URL HTTPS del repositorio en Quick setup](images/02-url-https.jpeg)

---

## 3. Generar un token personal de acceso

GitHub ya no acepta la contraseña de la cuenta para operaciones Git por HTTPS; se usa un token en su lugar.

1. En GitHub: foto de perfil > **Settings**.
2. Al final del menú lateral: **Developer settings**.

![Developer settings al final del menú lateral](images/03-developer-settings.jpeg)

3. **Personal access tokens** > **Tokens (classic)** > **Generate new token** > **Generate new token (classic)**.

![Generate new token (classic)](images/04-tokens-classic.jpeg)

4. Asignar un nombre (por ejemplo, `NetBeans`), una fecha de expiración y marcar el permiso **repo**.

![Nombre, expiración y permiso repo del token](images/05-permisos-token.jpeg)

5. Al final de la página, clic en **Generate token** y **copiar el token** (solo se muestra una vez).

![Botón Generate token](images/06-generar-token.jpeg)

> ⚠️ **Seguridad:** el token es como una contraseña. No lo escribas en el README, en el código ni lo compartas en chats o capturas (**no subas capturas donde se vea el token completo**). Si se expone, revócalo desde la misma pantalla y genera uno nuevo.

---

## 4. Inicializar el repositorio local en NetBeans

1. Seleccionar el proyecto en la ventana **Projects**.
2. Ir al menú **Team** > **Git** > **Initialize Repository...** (también disponible con clic derecho sobre el proyecto > **Versioning** > **Initialize Git Repository**).
3. Confirmar la carpeta del proyecto y pulsar **OK**.

![Team > Git > Initialize Repository](images/07-inicializar-repositorio.jpeg)

Los archivos del proyecto aparecerán marcados como nuevos (color verde).

---

## 5. Hacer el primer commit

1. Clic derecho sobre el proyecto > **Git** > **Commit...**

![Clic derecho > Git > Commit](images/08-menu-commit.jpeg)

2. Escribir un mensaje, por ejemplo: `Primer commit del proyecto`.
3. Revisar que estén seleccionados los archivos a incluir (se recomienda excluir las carpetas `build/` y `dist/`).
4. Clic en **Commit**.

![Ventana de Commit con mensaje y archivos a incluir](images/09-ventana-commit.jpeg)

---

## 6. Conectar con el repositorio remoto y subir (push)

1. Clic derecho sobre el proyecto > **Git** > **Remote** > **Push...**

![Git > Remote > Push](images/10-menu-push.jpeg)

2. En **Specify Git Repository Location** completar:
   - **Remote Name:** `origin` (marcar **Persist Remote**)
   - **Repository URL:** `https://github.com/gaelcamacho2008-cloud/ProyectoFinalVueloss.git`
   - **User:** `gaelcamacho2008-cloud`
   - **Password:** pegar el **token personal** (no la contraseña de GitHub)
   - Opcional: marcar **Save Password** para no escribirlo cada vez.

![Ventana Push to Remote Repository](images/11-ventana-push.jpeg)

3. Clic en **Next**.
4. Seleccionar la rama local (`master` o `main`) y la rama remota correspondiente.
5. Clic en **Next** y luego en **Finish**.

Al terminar, NetBeans mostrará el resultado del push. Al refrescar la página del repositorio en GitHub, los archivos deben aparecer.

---

## 7. Verificar la publicación

- Abrir https://github.com/gaelcamacho2008-cloud/ProyectoFinalVueloss.
- Confirmar que se ven los archivos y el mensaje del commit.

---

## 8. Subir cambios posteriores

Cada vez que se modifique el proyecto:

1. **Git** > **Commit...** con un mensaje descriptivo.
2. **Git** > **Remote** > **Push to Upstream** (o **Push...**).

Para traer cambios del repositorio remoto: **Git** > **Remote** > **Pull from Upstream**.

---

## 9. Solución de problemas frecuentes

| Problema | Posible causa | Solución |
|---|---|---|
| `Authentication failed` | Se usó la contraseña de GitHub o el token expiró | Usar un token válido con permiso `repo` |
| `Repository not found` | URL incorrecta o sin permisos | Revisar la URL y que el token pertenezca al dueño del repositorio |
| `rejected (non-fast-forward)` | El remoto tiene commits que no están en local (por ejemplo, un README creado en GitHub) | Hacer **Pull** primero y luego **Push** |
| Se suben archivos innecesarios (`build/`, `dist/`) | No hay `.gitignore` | Crear un archivo `.gitignore` con esas carpetas |
| NetBeans pide credenciales en cada push | No se guardó la contraseña | Marcar **Save Password** o configurar un credential manager de Git |

---

## 10. Buenas prácticas

- Hacer commits pequeños y con mensajes claros.
- Usar un archivo `.gitignore` para excluir `build/`, `dist/`, `nbproject/private/` y archivos temporales.
- No subir contraseñas, tokens ni datos sensibles al repositorio.
- Revocar los tokens que ya no se usen.

---

## Autor

**Gael Camacho** — [@gaelcamacho2008-cloud](https://github.com/gaelcamacho2008-cloud)
