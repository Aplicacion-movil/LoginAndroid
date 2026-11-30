# FreshMarket

FreshMarket es la base de una aplicación Android para consultar un catálogo de supermercado, mantener un carrito local y gestionar pedidos. Este primer incremento conserva el módulo `app` y el Gradle Wrapper del proyecto original, y prepara la estructura sobre la que se implementarán fragments, adaptadores, SQLite y la API REST.

## Requisitos

- Android Studio compatible con Android Gradle Plugin 9.4.1.
- Android SDK 37 instalado.
- JDK 25 (verificado con 25.0.3) para ejecutar Gradle; el código fuente está escrito en Java y mantiene compatibilidad con Java 11.
- Gradle 9.6.0, proporcionado por el Wrapper del repositorio.

Configuración Android del módulo `app`:

| Propiedad | Versión |
| --- | ---: |
| `minSdk` | 24 |
| `targetSdk` | 37 |
| `compileSdk` | 37 |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| Lenguaje de la aplicación | Java 11 |

## Compilar y ejecutar

1. Abre la carpeta del proyecto en Android Studio.
2. Espera a que finalice la sincronización de Gradle y acepta la instalación del SDK 37 si el IDE la solicita.
3. Selecciona un emulador o dispositivo con Android 7.0 (API 24) o superior.
4. Ejecuta la configuración `app`.

También puedes comprobar la compilación desde PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

El APK de desarrollo se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Estructura preparada

El código se organiza bajo `app/src/main/java/com/example/loginandroid`:

- `model`: `Producto`, `ItemCarrito` y `Pedido`.
- `ui/fragments`: destinos principales de la aplicación.
- `ui/adapters`: contratos para las acciones de los futuros `RecyclerView`.
- `database`: contrato inicial para la persistencia local SQLite.
- `network`: configuración inicial del cliente de red.

La interfaz usa Material Design, `ConstraintLayout`, recursos vectoriales y textos externalizados en `res/values/strings.xml`.

Todo el código de la aplicación y de las pruebas está escrito en Java. Los scripts de compilación utilizan la sintaxis Groovy de Gradle (`build.gradle` y `settings.gradle`).

## Conexión local futura

La URL inicial para el emulador es `http://10.0.2.2/freshmarket_api/`, porque `localhost` dentro del emulador apunta al propio dispositivo. Cuando se implemente la API, la dirección debe trasladarse a una configuración de compilación y no debe contener credenciales.

## Backend PHP en XAMPP

El backend está en `backend_php` y se conecta a MariaDB mediante PDO en el puerto local `3307`. Incluye los endpoints `productos.php`, `crear_pedido.php` e `historial_pedidos.php`, además del script importable `freshmarket_db.sql`.

Para desplegarlo desde PowerShell, con Apache y MySQL iniciados en XAMPP:

```powershell
New-Item -ItemType Directory -Force C:\xampp\htdocs\freshmarket_api
Copy-Item .\backend_php\*.php C:\xampp\htdocs\freshmarket_api\ -Force
```

Comprueba después el catálogo en `http://localhost/freshmarket_api/productos.php`. La URL equivalente desde el emulador Android es `http://10.0.2.2/freshmarket_api/productos.php`.
