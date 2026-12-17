# FreshMarket

FreshMarket es una aplicación Android para consultar un catálogo de supermercado, mantener una cesta local y gestionar pedidos. Incluye favoritos persistentes, búsqueda por nombre y filtros de categoría.

La [memoria técnica](Memoria_FreshMarket.pdf) recoge la instalación, la arquitectura y las capturas del flujo de compra.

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

Si usas XAMPP con Android 17, sigue los pasos para [conectar el emulador mediante ADB](#xampp-con-el-emulador-android-17).

También puedes comprobar la compilación desde PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

El APK de desarrollo se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Estructura preparada

El código se organiza bajo `app/src/main/java/com/example/loginandroid`:

- `model`: `Producto`, `ItemCarrito` y `Pedido`.
- `ui/fragments`: destinos principales de la aplicación.
- `ui/adapters`: adaptadores de los `RecyclerView`.
- `database`: persistencia SQLite de la cesta y los favoritos.
- `network`: cliente Retrofit, contratos JSON y gestión de errores.

La interfaz usa Material Design, `ConstraintLayout`, recursos vectoriales y textos externalizados en `res/values/strings.xml`.

`MainActivity` aloja el catálogo, la cesta, los pedidos y los favoritos en un `FragmentContainerView`. La barra `BottomNavigationView` indica la sección activa y muestra el número de unidades guardadas en la cesta.

Todo el código de la aplicación y de las pruebas está escrito en Java. Los scripts de compilación utilizan la sintaxis Groovy de Gradle (`build.gradle` y `settings.gradle`).

## Conexión Android con la API

La aplicación usa Retrofit 3 con el convertidor Gson. `FreshMarketApi` declara los tres contratos del backend y `FreshMarketRepository` los expone mediante callbacks asíncronos:

| Operación Java | Petición HTTP | Respuesta |
| --- | --- | --- |
| `getCatalog(category, search, callback)` | `GET productos.php?categoria=&q=` | `ProductosResponse` |
| `createOrder(order, callback)` | `POST crear_pedido.php` | `CrearPedidoResponse` |
| `getOrderHistory(customer, callback)` | `GET historial_pedidos.php?cliente=` | `HistorialPedidosResponse` |

Las peticiones usan `Call.enqueue`, por lo que la conexión, la lectura y el parseo JSON se realizan fuera del hilo de interfaz. El catálogo y el historial muestran un indicador de progreso y cancelan la petición al destruir la pantalla.

Se distinguen falta de red, servidor inaccesible, timeout, código HTTP de error, respuesta vacía o JSON inválido. Los errores HTTP intentan mostrar el campo `mensaje` devuelto por PHP y el resto usa textos comprensibles de `strings.xml`. La capa remota no abre ni modifica `LocalBasketDDBBHandler`: si XAMPP no responde, el carrito SQLite sigue disponible.

### URL base local

- Emulador de Android Studio: `http://10.0.2.2/freshmarket_api/` por defecto. En Android 17, usa el [reenvío por ADB](#xampp-con-el-emulador-android-17) para el backend local.
- Dispositivo físico: `http://IP_LOCAL_DEL_PC/freshmarket_api/`, por ejemplo `http://192.168.1.34/freshmarket_api/`. El PC y el móvil deben estar en la misma red y Apache debe estar permitido en el firewall.

La URL predeterminada es la del emulador. Para usar otra sin modificar código, añade esta línea al archivo local y no versionado `local.properties`:

```properties
FRESHMARKET_BASE_URL=http://192.168.1.34/freshmarket_api/
```

La URL debe terminar en `/`. También se puede sobrescribir al compilar:

```powershell
.\gradlew.bat assembleDebug -PFRESHMARKET_BASE_URL=http://192.168.1.34/freshmarket_api/
```

El manifest declara `INTERNET` y `ACCESS_NETWORK_STATE`. El tráfico HTTP sin cifrar está habilitado para trabajar con XAMPP durante el desarrollo; en producción debe usarse HTTPS y deshabilitarse `usesCleartextTraffic`.

### XAMPP con el emulador Android 17

FreshMarket apunta al SDK 37. Al conectar por primera vez con una IP de red local, Android 17 solicita el permiso de red local. Concédelo para acceder a XAMPP desde el emulador o un dispositivo físico en la misma red. La cesta SQLite sigue disponible si se deniega el permiso. Como alternativa para el emulador, ADB puede conectar el puerto `18080` al puerto `80` de Apache en Windows. [Permiso de red local](https://developer.android.com/privacy-and-security/local-network-permission), [reenvío mediante ADB](https://developer.android.com/develop/ui/views/layout/webapps/access-local-server)

1. Inicia Apache y MySQL en XAMPP. Abre [el catálogo de la API](http://localhost/freshmarket_api/productos.php) en Windows y comprueba que devuelve `"estado": "ok"`.
2. Con el emulador iniciado, ejecuta este comando en PowerShell.

   ```powershell
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:18080 tcp:80
   ```

   Si instalaste el SDK en otra carpeta, usa la ruta de `sdk.dir` de `local.properties` para localizar `platform-tools\adb.exe`.

3. Añade o actualiza esta línea en el archivo local `local.properties` del proyecto. Conserva la barra final de la URL.

   ```properties
   FRESHMARKET_BASE_URL=http://127.0.0.1:18080/freshmarket_api/
   ```

4. Pulsa **Run** en Android Studio para recompilar e instalar `app`, y comprueba que se muestran los productos en **Catálogo**.

Cada vez que reinicies el emulador, vuelve a ejecutar el comando `adb reverse` antes de abrir FreshMarket. La URL queda guardada en `local.properties`.

## Catálogo remoto y cesta local

`CatalogoFragment` consulta `productos.php` al abrir la aplicación y representa el resultado mediante `RecyclerView` y `CatalogoAdapter`. Cada tarjeta muestra la imagen remota con Picasso, un recurso de sustitución si la carga falla, nombre, categoría, precio en euros, stock y un corazón para guardar o quitar el producto de los favoritos.

Las cantidades seleccionadas se guardan por ID de producto, no por posición de la fila, para que el reciclado de `ViewHolder` no mezcle contadores. El selector mantiene un mínimo de una unidad y no permite superar el stock mostrado. Al pulsar **Añadir**, SQLite inserta el producto o acumula la cantidad dentro de una transacción, se muestra un `Snackbar` y se recalcula el badge de la cesta con la suma de unidades guardadas.

La pantalla distingue carga, catálogo vacío y error con opción de reintento. La cesta local puede abrirse y modificarse aunque la API o XAMPP no estén disponibles.

### Búsqueda y filtros del catálogo

- El `SearchView` busca por parte del nombre mientras se escribe, ignorando mayúsculas y tildes. El selector muestra las categorías del catálogo descargado y la opción **Todas las categorías**.
- Los filtros se combinan con una condición AND y se aplican localmente sobre la respuesta completa de `GET productos.php`. Android hace esa petición sin los parámetros opcionales `q` y `categoria`.
- Borrar la consulta conserva la categoría seleccionada. Elegir **Todas las categorías** conserva la consulta. Si no hay coincidencias, **Limpiar filtros** borra ambos criterios y recupera el catálogo completo.
- Las cantidades seleccionadas se conservan por ID aunque un filtro oculte el producto. Si reaparece, se puede añadir a la cesta con la cantidad elegida.

### Favoritos sin conexión

El corazón de la tarjeta guarda o elimina el producto en `favoritos_local`, dentro de `freshmarket_local.db`. La migración de SQLite de la versión 1 a la 2 crea esa tabla y conserva el contenido de `carrito_local`. Se guardan el ID, el nombre, el precio, la categoría y la URL de imagen.

**Mis favoritos**, en el menú inferior, lee esos datos de SQLite incluso después de reiniciar la app o perder la conexión. Si la imagen no está disponible, se muestra un recurso de sustitución. **Añadir** acumula una unidad en la cesta y actualiza el contador del menú. El corazón de esta pantalla también permite quitar un favorito.

## Historial y detalle de pedidos

El menú inferior permite cambiar entre catálogo, cesta e historial. `PedidosFragment` consulta `historial_pedidos.php` en cada `onResume`, conserva el orden recibido del backend y muestra cada pedido mediante `RecyclerView` con ID, fecha y hora legibles, cliente, número de artículos y total en euros.

Al tocar una tarjeta se abre `PedidoDetailDialogFragment`, que presenta cliente, dirección, fecha, total y otro `RecyclerView` con el nombre de cada producto, cantidad, precio unitario y subtotal. La pantalla contempla carga, historial vacío y error con reintento; como se actualiza al volver a primer plano, un pedido confirmado aparece al regresar al historial.

## Backend PHP en XAMPP

El backend requiere PHP 8.1 o superior con la extensión PDO MySQL y una base MySQL o MariaDB. Incluye los endpoints `productos.php`, `crear_pedido.php` e `historial_pedidos.php`, además del script importable `freshmarket_db.sql`.

Importa `backend_php/freshmarket_db.sql` mediante phpMyAdmin o el cliente MySQL. El script añade 15 productos y está pensado para una base vacía: ejecutarlo de nuevo añade duplicados.

La conexión se configura mediante variables de entorno disponibles para Apache. Si no están definidas, se utilizan estos valores locales de desarrollo:

| Variable | Valor predeterminado |
| --- | --- |
| `FRESHMARKET_DB_HOST` | `127.0.0.1` |
| `FRESHMARKET_DB_PORT` | `3307` |
| `FRESHMARKET_DB_NAME` | `freshmarket_db` |
| `FRESHMARKET_DB_USER` | `root` |
| `FRESHMARKET_DB_PASSWORD` | Contraseña vacía |

Configura estas variables fuera del repositorio y reinicia Apache para que las reciba. Ajusta especialmente el puerto al de tu instalación de XAMPP. No versiones contraseñas reales; fuera del entorno de desarrollo usa un usuario de base de datos con los permisos necesarios, no `root`.

Por ejemplo, puedes añadir estas directivas a la configuración local de Apache o del virtual host, sustituyendo los valores por los de tu instalación:

```apache
SetEnv FRESHMARKET_DB_HOST 127.0.0.1
SetEnv FRESHMARKET_DB_PORT 3307
SetEnv FRESHMARKET_DB_NAME freshmarket_db
SetEnv FRESHMARKET_DB_USER usuario_local
SetEnv FRESHMARKET_DB_PASSWORD clave_local
```

Para desplegarlo desde PowerShell, con Apache y MySQL iniciados en XAMPP:

```powershell
New-Item -ItemType Directory -Force C:\xampp\htdocs\freshmarket_api
Copy-Item -Path ".\backend_php\*.php" -Destination "C:\xampp\htdocs\freshmarket_api" -Force
```

Adapta la ruta de origen si el proyecto está en otra ubicación.

Comprueba después el catálogo en `http://localhost/freshmarket_api/productos.php`. La URL equivalente desde el emulador Android es `http://10.0.2.2/freshmarket_api/productos.php`.

### Contrato del catálogo

`GET /productos.php` devuelve solo productos con `stock > 0`, ordenados por categoría y nombre. Admite los parámetros opcionales `categoria` (coincidencia exacta) y `q` (búsqueda en nombre o descripción). Las respuestas tienen `Content-Type: application/json; charset=UTF-8`.

Una respuesta correcta, incluida una lista vacía, tiene código HTTP 200 y esta estructura:

```json
{
  "estado": "ok",
  "total": 1,
  "productos": [
    {
      "id": 1,
      "nombre": "Leche entera 1 L",
      "descripcion": "Leche entera de origen nacional.",
      "categoria": "Lácteos",
      "precio": 1.15,
      "stock": 40,
      "imagen_url": "https://placehold.co/600x400/146C43/FFFFFF/png?text=Leche+entera"
    }
  ]
}
```

`total` es el número de resultados; sin coincidencias, es `0` y `productos` es `[]`. Un método no permitido devuelve HTTP 405 y un fallo de base de datos devuelve HTTP 500, ambos con `{"estado":"error","mensaje":"..."}` y sin detalles de conexión.

Para comprobarlo, consulta el endpoint con datos y con un filtro sin coincidencias, por ejemplo `?q=producto-inexistente`. Para probar un catálogo realmente vacío o una base no disponible, utiliza una base y una configuración de conexión de prueba aisladas; no vacíes ni detengas la base de datos compartida.

### Contrato de creación de pedidos

`POST /crear_pedido.php` recibe `Content-Type: application/json` y, por ejemplo:

```json
{
  "cliente_nombre": "Cliente",
  "direccion": "Calle Mayor 14",
  "total": 5.71,
  "lineas": [
    {"producto_id": 1, "cantidad": 2, "precio_unitario": 1.15},
    {"producto_id": 2, "cantidad": 1, "precio_unitario": 2.89}
  ]
}
```

Los precios del catálogo y `precio_unitario` son importes **sin IVA**. La base suma el precio unitario multiplicado por la cantidad de cada línea. El IVA es el 10 % de la base, redondeado a céntimos con los medios céntimos hacia arriba. El total suma la base y el IVA. En el ejemplo, la base es 5,19 €, el IVA es 0,52 € y el total es 5,71 €. Android usa el mismo cálculo para el resumen de la cesta y el envío del pedido. Los importes admiten hasta dos decimales y deben ser no negativos. El servidor comprueba que el total coincide con su cálculo y agrupa las líneas repetidas cuando indican el mismo precio.

El servidor consulta y bloquea los productos, comprueba los precios y el stock y guarda el pedido, sus líneas y el descuento de stock en una sola transacción. En caso de fallo revierte la transacción. Una creación correcta devuelve HTTP 201:

```json
{"estado":"ok","mensaje":"Pedido creado correctamente.","pedido_id":1,"total":5.71}
```

Un JSON inválido devuelve HTTP 400; los datos inválidos, los precios o el total incorrectos, los productos inexistentes y el stock insuficiente devuelven HTTP 422. Un método no permitido devuelve HTTP 405 y un fallo de base de datos HTTP 500. Los errores tienen el formato `{"estado":"error","mensaje":"..."}`.

Para ejecutar las pruebas de integración del pedido:

```powershell
C:\xampp\php\php.exe .\backend_php\tests\crear_pedido.php
```

Las pruebas usan las variables de conexión anteriores y necesitan permisos para crear y eliminar una base temporal, además de crear un trigger. Arrancan un servidor PHP local, comprueban pedidos válidos, errores, rollback e historial, y eliminan la base temporal al terminar.

### Contrato del historial de pedidos

`GET /historial_pedidos.php` devuelve los pedidos ordenados por `fecha_pedido` descendente; si coinciden, se ordenan por ID descendente. El parámetro opcional `cliente` busca por nombre mediante coincidencia parcial. La respuesta tiene `Content-Type: application/json; charset=UTF-8` y código HTTP 200:

```json
{
  "estado": "ok",
  "total": 1,
  "pedidos": [
    {
      "id": 1,
      "cliente_nombre": "Cliente",
      "direccion": "Calle Mayor 14",
      "total": 5.71,
      "fecha_pedido": "2025-01-03 12:00:00",
      "numero_articulos": 3,
      "lineas": [
        {
          "id": 1,
          "producto_id": 1,
          "producto_nombre": "Leche entera 1 L",
          "cantidad": 2,
          "precio_unitario": 1.15,
          "subtotal": 2.30,
          "imagen_url": "https://placehold.co/600x400/146C43/FFFFFF/png?text=Leche+entera"
        },
        {
          "id": 2,
          "producto_id": 2,
          "producto_nombre": "Yogur natural pack 4",
          "cantidad": 1,
          "precio_unitario": 2.89,
          "subtotal": 2.89,
          "imagen_url": "https://placehold.co/600x400/146C43/FFFFFF/png?text=Yogur+natural"
        }
      ]
    }
  ]
}
```

`total` en la respuesta es el número de pedidos. `numero_articulos` es la suma de las unidades de sus líneas, no el número de líneas. Los importes de las líneas son sin IVA y reflejan los precios guardados en el pedido; `subtotal` es precio unitario por cantidad y el `total` de cada pedido incluye el IVA. `fecha_pedido` es un `DATETIME` de MySQL en formato `AAAA-MM-DD HH:MM:SS`, sin información de zona horaria. Si no hay pedidos, se devuelve `{"estado":"ok","total":0,"pedidos":[]}`. Un filtro inválido devuelve HTTP 400, un método no permitido HTTP 405 y un fallo de base de datos HTTP 500, con `{"estado":"error","mensaje":"..."}`.
