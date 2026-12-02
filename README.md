# Gestión móvil y seguimiento de solicitudes de clientes

App Android para DSY1105 (Duoc UC). La idea es que una pequeña empresa de servicios informáticos deje de recibir las solicitudes por WhatsApp y pueda registrarlas, asignarlas a un técnico y seguirlas con un código único y un historial de todo lo que pasó.

Partió en la Evaluación Parcial 2 con el flujo del cliente y en la Parcial 3 le agregamos los perfiles de administrador y técnico, el historial y el consumo de una API REST.

## Integrantes

- Cristián Castro

## Tecnologías

- Kotlin
- Jetpack Compose con Material 3
- Arquitectura MVVM
- Room (persistencia local)
- Navigation Compose
- Retrofit + Gson (API REST)
- CameraX y ML Kit (lector de QR)

## Perfiles

Hay tres perfiles y cada uno ve solo lo que le corresponde:

- **Cliente:** crea solicitudes, recibe su código, la comparte por WhatsApp, ve el estado y el historial, responde cuando le piden información y al final confirma la resolución o pide reabrirla. No puede cambiar la prioridad ni cerrar una solicitud directamente.
- **Administrador:** ve todas las solicitudes, las busca y filtra por estado y prioridad, ve cuántas hay en cada estado y cuáles están atrasadas, las toma en revisión, define la prioridad, asigna o reasigna un técnico, pide información, cierra y cancela.
- **Técnico:** ve solo las que tiene asignadas, inicia el trabajo, registra avances con comentarios, pide información y propone la resolución.

## Qué hace nuestra app

- Inicio de sesión con usuarios guardados en Room; según el rol entra a una vista distinta.
- Formulario para crear una solicitud (título, descripción, categoría y servicio). Cada campo se valida y muestra su error con un ícono. Las validaciones están en el ViewModel, separadas de la pantalla.
- El servicio se puede elegir desde un catálogo que llega desde una API REST. Si no hay internet se usa una lista local, así que la app funciona igual.
- Cada solicitud recibe un código de seguimiento (SOL-0001, SOL-0002, etc.).
- Estados: Recibida, En revisión, Pendiente de información, Asignada, En proceso, Resuelta, Cerrada y Cancelada.
- Pantalla de detalle con los datos, el estado, los botones que corresponden al rol y el historial.
- Historial: cada cambio guarda el estado anterior, el nuevo, la acción, el comentario, el usuario, el rol y la fecha.
- Las reglas de qué puede hacer cada rol y desde qué estado están todas juntas en `model/AccionSolicitud.kt`.
- Lector de QR con la cámara para buscar una solicitud por su código.
- Animaciones: el botón cambia de color según el formulario, los errores y el resumen aparecen de forma suave, el marco del lector QR parpadea, el estado cambia de color al actualizarse y el historial crece con animación.

## Recursos nativos

- Cámara: para leer los códigos QR (pide permiso al usuario).
- Notificaciones: aviso local al enviar una solicitud y cada vez que cambia de estado (pide permiso en Android 13 o superior).
- WhatsApp: abre WhatsApp con un mensaje ya escrito con el código, título, categoría y estado de la solicitud. No lee chats ni usa datos personales. Si WhatsApp no está instalado, abre wa.me en el navegador.

## API REST

El catálogo de servicios está en `api/servicios.json` dentro de este repositorio y la app lo pide con Retrofit desde:

```
https://raw.githubusercontent.com/Ccastroan/APPMovil/main/api/servicios.json
```

## Estructura del proyecto

```
app/src/main/java/com/example/dsy1105_009v_2026/
├── data/          DAO y base de datos Room (solicitudes, historial y usuarios)
│   └── remote/    Retrofit: ApiService y RetrofitInstance
├── model/         Entidades, enumeraciones, reglas por rol y estados de las pantallas
├── repository/    Acceso a los datos (Room y API)
├── viewmodel/     Lógica y estado de cada pantalla
├── view/          Pantallas en Compose
├── navigation/    Navegación entre pantallas
├── util/          Fechas, escáner QR, permiso de cámara, notificaciones y WhatsApp
└── ui/theme/      Tema e inicio de sesión
```

## Cómo ejecutarlo

1. Clonar el repositorio: `git clone https://github.com/Ccastroan/APPMovil.git`
2. Abrirlo en Android Studio y esperar a que termine el Sync de Gradle.
3. Correrlo en un emulador con cámara (o en un celular con depuración USB).
4. Entrar con alguno de estos usuarios de prueba (todos con contraseña `123`):

| Usuario | Perfil |
|---|---|
| `cliente1`, `cliente2` | Cliente |
| `admin` | Administrador |
| `tecnico1`, `tecnico2` | Técnico |

Para probar el flujo completo: crear una solicitud con `cliente1`, asignarla con `admin` a `tecnico1`, avanzarla con `tecnico1` y confirmarla de nuevo con `cliente1`.

Para probar el lector de QR: crear una solicitud, copiar su código (por ejemplo `SOL-0001`), generar un QR con ese texto en cualquier página de internet y escanearlo desde la pantalla del lector.

Todos los datos son ficticios.

## Trello

https://trello.com/invite/b/6ad856de7d5bd19c9cd6be1b/ATTI1b38f9fc37b504619896fea0a4a047ab5B9C0F38/dsy1105-solicitudes

## Lo que quedó para después

- Adjuntar fotos o documentos como evidencia.
- Un backend propio con Spring Boot.
- Pruebas unitarias.
- APK release firmado.
