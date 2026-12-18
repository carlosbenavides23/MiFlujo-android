# Decisions

Este documento registra decisiones importantes del proyecto MiFlujo.

## 001 - Nombre de la app

La app se llama:

```text
MiFlujo
```

## 002 - Subtítulo

El subtítulo visible de la app es:

```text
Flujo de efectivo mensual
```

## 003 - Nombre del repositorio

El repositorio se llama:

```text
MiFlujo-android
```

## 004 - Package name

El package name es:

```text
com.carlos.miflujo
```

## 005 - App local-first

MiFlujo es una app local-first.

Los datos se guardan en el dispositivo usando Room.

No hay nube, backend, login ni sincronización en el MVP.

## 006 - Repositorio público después del MVP

Durante el desarrollo inicial, el repositorio se mantuvo privado.

Después de completar y entregar el MVP, el repositorio pasó a ser público como proyecto real y posible pieza de portafolio.

## 007 - Soporte de córdobas y dólares

MiFlujo soporta movimientos en:

```text
C$
US$
```

Cada movimiento tiene una moneda asociada.

## 008 - No conversión automática entre monedas

No hay conversión automática entre córdobas y dólares.

La app no maneja tipo de cambio.

## 009 - Totales separados por moneda

Los reportes muestran totales separados por moneda.

No se calcula un único flujo neto mezclando C$ y US$.

## 010 - Formato visible de fecha

El formato visible de fecha es:

```text
dd/MM/yy
```

Ejemplo:

```text
05/05/26
```

## 011 - Detalle recomendado, no obligatorio

El detalle de un movimiento es recomendado, pero no obligatorio.

La app permite guardar movimientos sin detalle.

## 012 - Dinero como Long en unidades menores

Los montos se guardan internamente como `Long` en centavos o unidades menores.

No se usa `Double` ni `Float` para almacenar dinero.

Ejemplos:

```text
C$ 1,800.50 -> 180050
US$ 100.00 -> 10000
```

## 013 - Categorías controladas inicialmente

Las categorías están controladas por código.

No se implementan categorías dinámicas todavía.

## 014 - Reportes calculados desde movimientos

El reporte mensual se calcula desde los movimientos guardados.

No se guarda como entidad independiente.

## 015 - Stack visual

Se usa:

```text
Jetpack Compose + Material Design 3
```

## 016 - Persistencia

Se usa Room para persistencia local.

## 017 - Arquitectura

Se usa:

```text
MVVM + Repository Pattern
```

Flujo conceptual:

```text
UI
↓
ViewModel
↓
Repository
↓
Room Database
```

La UI no debe acceder directamente al DAO.

## 018 - Entorno principal de desarrollo

El entorno principal de desarrollo es Linux, específicamente Fedora.

Android Studio es el IDE principal para el proyecto Android.

Git y GitHub se usan para control de versiones, documentación, issues, pull requests y releases.

## 019 - Estrategia de ramas simple

No se usa GitFlow completo.

Estrategia actual:

```text
main      -> releases estables
dev       -> integración de cambios post-MVP
feature/* -> nuevas funcionalidades
fix/*     -> correcciones de bugs
style/*   -> cambios visuales o de UI
chore/*   -> tareas de mantenimiento
docs/*    -> documentación
```

Los cambios deben trabajarse en ramas pequeñas y luego integrarse mediante Pull Request.

## 020 - Release v0.1 MVP

`v0.1.0` representa el primer MVP funcional entregado al usuario principal.

Incluyó:

- Registro de ingresos y egresos.
- Soporte separado para C$ y US$.
- Dashboard del mes actual.
- Historial de movimientos.
- Edición y eliminación.
- Reporte mensual.
- Persistencia local con Room.
- Ícono propio de app.

## 021 - Release v0.1.1 post-MVP

`v0.1.1` fue una release de correcciones y polish después de la primera prueba real.

Incluyó:

- Evitar que el diálogo de agregar/editar movimiento se cierre al tocar fuera.
- Corregir la apariencia del snackbar en modo oscuro.
- Mejorar el modo claro.
- Separar colores de identidad de app y colores financieros semánticos.

## 022 - Dynamic color y colores financieros semánticos

MiFlujo mantiene Android dynamic color para la identidad general de la app cuando está disponible.

Esto aplica a elementos como:

- FAB.
- Botones.
- Navegación.
- Selecciones.
- Componentes Material generales.

Los colores financieros no deben depender completamente del dynamic color.

Regla visual:

```text
Dynamic color -> identidad general de la app
Verde suave   -> ingresos, montos positivos y flujo positivo
Rojo suave    -> egresos, montos negativos y flujo negativo
```

## 023 - APK firmado y keystore

Las releases se distribuyen como APK firmado.

El archivo `.jks` del keystore no debe subirse al repositorio.

Debe guardarse fuera del repo y respaldarse de forma segura.

## 024 - Datos locales y actualización

Room conserva los datos locales cuando se instala una nueva release firmada con el mismo keystore y el mismo `applicationId`, siempre que la app no sea desinstalada.

La actualización de `v0.1.0` a `v0.1.1` fue probada sin pérdida de datos.

## 025 - Versionado de app

Antes de generar cada APK release se debe actualizar:

```kotlin
versionCode
versionName
```

Regla:

- `versionCode` debe aumentar en cada APK release.
- `versionName` debe coincidir con la versión publicada en GitHub Release.

Secuencia actual:

```text
v0.1.0 -> versionCode 1, versionName "0.1.0"
v0.1.1 -> versionCode 2, versionName "0.1.1"
v0.2.0 -> versionCode 3, versionName "0.2.0"
v0.3.0 -> versionCode 4, versionName "0.3.0"
v0.3.5 -> versionCode 5, versionName "0.3.5"
```

## 026 - Post-MVP guiado por feedback real

Después del MVP, las mejoras deben priorizar feedback real del usuario principal.

Regla de trabajo:

```text
Feedback real -> issue pequeña -> rama -> implementación -> revisión -> PR -> dev -> main -> release
```

No se deben agregar features grandes sin validar necesidad real.

## 027 - Exportación PDF de reportes

Se probó generar reportes PDF desde HTML y CSS renderizados en un `WebView`, pero el enfoque fue abandonado.

La implementación se removió porque el renderizado fuera de pantalla de `WebView` produjo PDFs en blanco o recortados de forma no confiable.

También se probó OpenPDF, pero el intento fue abandonado porque la dependencia falló en Android al cargar clases de `java.awt`, específicamente `java.awt.Color`.

No se parcheará `java.awt` ni se usará OpenPDF para la exportación.

La exportación PDF usa `android.graphics.pdf.PdfDocument` nativo de Android.

El diseño del PDF es sobrio, profesional, basado en tablas y similar a una exportación de Excel.

Esta función genera un reporte mensual legible para compartir o revisar fuera de la app. No implementa respaldo, restauración, nube, CSV ni XLSX.

## 028 - Respaldo local JSON

El respaldo manual de datos se exporta como JSON con versión de esquema y todos los movimientos guardados.

El usuario puede guardarlo con el creador de documentos del sistema o compartirlo mediante Android Share Sheet.

Para compartir, el archivo se genera temporalmente en la caché de la app y se expone de forma segura usando `FileProvider`.

El usuario decide dónde guardar o compartir el respaldo. La exportación no implementa cifrado, nube, CSV ni XLSX.

## 029 - Restauración de respaldo local JSON

La restauración lee archivos JSON seleccionados mediante el selector de documentos del sistema.

Antes de pedir confirmación, el archivo completo debe analizarse y validarse contra la versión de esquema, nombre de la app, campos requeridos, enums, fechas, timestamps y reglas de negocio de movimientos. Si un movimiento es inválido, se rechaza el respaldo completo.

Un respaldo válido queda pendiente hasta que el usuario confirme explícitamente que desea reemplazar los movimientos actuales. También se permite confirmar un respaldo válido sin movimientos para limpiar los datos actuales.

Al confirmar, Room elimina los movimientos actuales e inserta todos los movimientos del respaldo dentro de una sola transacción. Se preservan los identificadores positivos y únicos del respaldo. Si cualquier inserción falla, la transacción revierte la eliminación y conserva los datos anteriores.

## 030 - Release v0.3.0 Reportes, Ajustes y Respaldo Local

`v0.3.0` representa una release post-MVP grande y estable.

Incluyó:

- Exportación de reporte mensual a PDF tipo tabla.
- Home simplificado.
- Pantalla de Ajustes.
- Exportación de respaldo local JSON.
- Guardado de respaldo en Archivos.
- Compartir respaldo con otras apps.
- Restauración de respaldo local JSON.
- Validación fuerte antes de restaurar.
- Restauración transaccional en Room.
- Tests unitarios para backup/parser y cálculo mensual.

Esta release dejó la app más seria y preparada para uso real con datos importantes.

## 031 - v0.3.5 Pre-Firebase Technical Baseline

Antes de implementar Firebase Cloud Sync, MiFlujo debe pasar por una fase técnica llamada:

```text
v0.3.5 - Pre-Firebase Technical Baseline
```

Objetivo:

```text
Auditar, limpiar y preparar la base técnica antes de sincronización cloud.
```

Esta fase no debe implementar Firebase, login, Firestore ni sincronización.

Debe reducir riesgo antes de trabajar con datos sincronizados.

## 032 - Firebase como capa opcional futura

Firebase Cloud Sync, si se implementa, debe ser una capa opcional encima de la app local-first.

Room/local sigue siendo la fuente principal para el funcionamiento de la app.

La app debe seguir funcionando:

- sin internet,
- sin cuenta,
- sin backend obligatorio,
- sin Firebase como requisito para registrar o consultar movimientos.

## 033 - `id: Long` es identidad local, no identidad cloud

El `id: Long` actual de `Movement` es una identidad local de Room.

Funciona para:

- persistencia local,
- edición local,
- eliminación local,
- respaldo local por reemplazo completo,
- restauración local validada.

No debe tratarse como identidad global entre dispositivos.

Antes de Firebase Cloud Sync se debe definir y agregar una identidad global estable, probablemente mediante UUID.

## 034 - Backup schema v1 no es cloud-ready

El respaldo JSON actual usa `schemaVersion = 1`.

Este schema preserva los campos actuales del movimiento, incluyendo IDs locales positivos y únicos.

Limitación:

```text
schemaVersion 1 no incluye UUID global.
```

Antes de sincronización cloud se debe diseñar backup schema v2 con identidad global.

## 035 - Restore destructivo local no debe asumirse cloud-safe

La restauración local actual reemplaza todos los movimientos actuales después de validación y confirmación.

Este comportamiento es aceptable mientras la app sea local-first sin cloud sync activa.

Antes de Firebase Cloud Sync se debe definir un comportamiento cloud-safe para restauración.

No se debe asumir que un restore destructivo local puede ejecutarse igual cuando existan datos remotos sincronizados.

## 036 - Documentar antes de cambiar datos para sync

Antes de tocar Room, UUID, backup schema v2 o comportamiento cloud-safe, se deben documentar las decisiones técnicas.

Orden recomendado:

1. Auditoría técnica pre-Firebase.
2. Estrategia de identidad y sincronización cloud.
3. Comportamiento cloud-safe para restauración de backups.
4. Política de Android Auto Backup.
5. Room schema export.
6. Centralización de validación de movimientos.
7. UUID estable.
8. Backup schema v2.

El objetivo es evitar que Firebase se implemente encima de decisiones locales incompletas.

## 037 - Exportar y versionar schemas de Room

Room exporta su schema al directorio versionado del proyecto:

```text
app/schemas/
```

Los archivos generados deben mantenerse en Git para revisar cambios de estructura y preparar migraciones futuras.

Habilitar el export no cambia la versión actual de la base de datos, el modelo `Movement` ni el comportamiento de la app.

## 038 - Validación centralizada de reglas de movimientos

Las reglas de negocio compartidas de `Movement` se validan desde una fuente pura de dominio:

```text
domain/validation/MovementBusinessRuleValidator
```

Esta validación cubre monto positivo y combinaciones válidas de tipo, categoría y subcategoría.

La UI conserva sus validaciones de formato y campos requeridos. El parser de backups conserva la validación estructural, de enums, fechas, timestamps e IDs. Después de esas validaciones, ambos reutilizan las mismas reglas de dominio.

## 039 - UUID estable para movimientos

`Movement` conserva dos identidades:

```text
id: Long     -> identidad local y primary key de Room
uuid: String -> identidad global estable futura
```

Los movimientos nuevos reciben un UUID aleatorio al crearse. Editar un movimiento preserva su UUID.

Room usa schema version 2. La migración `1 -> 2` conserva IDs y datos existentes, asigna un UUID distinto a cada fila y crea un índice único sobre `uuid`.

Backup schema v1 sigue sin incluir UUID. Restaurar un backup v1 genera UUID nuevos. Backup schema v2 exporta y preserva el UUID estable.

## 040 - Backup schema v2 preserva UUID

Los respaldos nuevos usan:

```text
schemaVersion = 2
```

Cada movimiento exportado incluye su UUID estable. La exportación rechaza UUID inválidos o duplicados y nunca genera una identidad distinta durante la serialización.

La importación mantiene compatibilidad con schema v1:

- schema v1 no requiere UUID y genera UUID nuevos al importar;
- schema v2 requiere UUID canónico válido y único;
- schema v2 preserva el UUID al restaurar;
- versiones distintas de 1 y 2 se rechazan.

La restauración continúa reemplazando todos los movimientos locales dentro de una transacción después de validación y confirmación explícita.

## 041 - Plan final de Firebase Cloud Sync v0.4.0

`v0.4.0` será una release estable, no una alpha, con QA fuerte antes de publicación.

Cloud Sync será opcional y local-first:

- Room sigue siendo la fuente local de verdad y la fuente observable para UI.
- Firestore es una capa remota de sincronización.
- La caché offline de Firestore no es fuente de verdad.
- Con Cloud Sync apagado, MiFlujo se comporta como `v0.3.5`, usa `LOCAL_ONLY` y no encola trabajo de sync.

Cloud Sync será individual por cuenta. No habrá cuentas compartidas, espacios familiares, lectura cruzada ni rol administrador con acceso a movimientos ajenos. Carlos no tendrá privilegio de app sobre los datos financieros de otro usuario.

Estructura Firestore:

```text
users/{uid}/movements/{movementUuid}
users/{uid}/metadata/sync
authorizedUsers/{uid}
```

`authorizedUsers/{uid}` habilita Cloud Sync para ese UID, pero no concede acceso a datos de otros usuarios. La app no mostrará datos de contacto del owner. Una cuenta no autorizada podrá copiar su UID y continuar local-only.

Firestore usará UUID como document ID y como campo coincidente. No guardará el `id` local de Room.

Room necesitará `syncStatus`, `lastSyncedAt` y `deletedAt`. Los dos primeros serán local-only y no se guardarán en Firestore; `deletedAt` se sincronizará como tombstone.

`LOCAL_ONLY` será el estado local para movimientos cuando Cloud Sync esté apagado o todavía no fue activado. No se subirá a Firestore. Los estados pendientes solo se usarán con Cloud Sync activo.

Con Cloud Sync activo:

- crear/editar -> `PENDING_UPLOAD`,
- eliminar -> `deletedAt` + `PENDING_DELETE`,
- los tombstones no se limpiarán físicamente en `v0.4.0`,
- los tombstones no aparecerán en UI normal, reportes ni PDF.

La reconciliación usará UUID para identidad y `updatedAt` generado por la app para conflictos. Descargar nunca borrará físicamente filas Room.

Crear backup local siempre estará permitido. Restore local queda bloqueado cuando
Cloud Sync está habilitado, activado y usa una cuenta autorizada, o mientras existe
una operación de sync/cuenta. En modo local-only vuelve a estar disponible. Backup
schema v1 no se restaura con Cloud Sync activo.

Los triggers serán foreground, red recuperada con la app abierta, aproximadamente cada 90 segundos en foreground con pendientes, `Sincronizar ahora` y WorkManager con restricción de red como respaldo. Salir de la app no será trigger y WorkManager periódico no implementará el timer de 90 segundos.

Desactivar Cloud Sync o cerrar sesión no borrará Room ni Firestore, detendrá sync automático y advertirá si existen cambios pendientes.

El plan completo está en:

```text
docs/firebase-cloud-sync-plan.md
```

## 042 - Reglas de seguridad Firestore aisladas por UID

Las reglas versionadas de Firestore viven en:

```text
firestore.rules
```

`firebase.json` configura Firebase CLI para usar ese archivo.

Las reglas niegan acceso por defecto. Cloud Sync requiere autenticación, coincidencia entre `request.auth.uid` y el UID de la ruta, y un documento `authorizedUsers/{uid}` con `enabled = true`.

Cada usuario solo puede acceder a sus propios movimientos y a su documento `users/{uid}/metadata/sync`. Los clientes solo pueden consultar su propio documento `authorizedUsers/{uid}` y no pueden listar ni modificar la allowlist.

Los movimientos remotos aceptan únicamente los campos documentados, excluyen el ID local de Room y la metadata local `syncStatus` y `lastSyncedAt`, exigen que el campo `uuid` coincida con el document ID y preservan `uuid` y `createdAt` durante actualizaciones.

Las reglas representan `date` como texto ISO `YYYY-MM-DD`; `createdAt`, `updatedAt` y `deletedAt` usan timestamps de Firestore. El documento reservado `users/{uid}/metadata/sync` solo acepta `schemaVersion` y `updatedAt`.

La eliminación física de movimientos y metadata está bloqueada. En `v0.4.0`, las eliminaciones sincronizadas deben representarse mediante `deletedAt`.

## 043 - Inicio de sesión y estado de autorización sin activar sync

MiFlujo usa Credential Manager con Google ID tokens y Firebase Auth para identificar la cuenta. Firebase Auth conserva la sesión y expone el usuario actual; no se agrega DataStore porque el proyecto no tenía ese patrón y no existe metadata adicional que deba persistirse para esta issue.

Después de iniciar sesión, la app consulta únicamente:

```text
authorizedUsers/{uid}
```

Si `enabled == true`, Ajustes muestra la cuenta como autorizada. Si el documento falta, no se puede leer o no está habilitado, Ajustes muestra la cuenta como no autorizada, permite copiar el UID y mantiene la app en modo local-only.

Iniciar sesión o resultar autorizado no activa Cloud Sync, no sube movimientos y no descarga movimientos. Cerrar sesión no modifica Room, Firestore, movimientos ni respaldos.

La UI no muestra datos de contacto del owner y el cliente no crea ni modifica documentos `authorizedUsers`.

## 044 - Metadata local de sync en Room sin activar Cloud Sync

Room schema version 3 agrega a cada movimiento:

```text
syncStatus
lastSyncedAt
deletedAt
```

La migración `2 -> 3` conserva todos los movimientos y asigna `LOCAL_ONLY`, `null`
y `null` respectivamente. Los movimientos nuevos y restaurados usan los mismos
valores mientras Cloud Sync no esté activo.

Las consultas normales excluyen filas con `deletedAt`, incluyendo UI, historial,
reportes, PDF y exportación de backup visible. El borrado sigue siendo físico
mientras sync está inactivo; esta issue no crea ni sube tombstones.

Backup schema v2 permanece sin cambios. No exporta `syncStatus`, `lastSyncedAt` ni
`deletedAt` porque son metadata operativa local. Restaurar backups schema v1 o v2
continúa siendo compatible y reinicia esa metadata a sus valores locales por defecto.

Esta preparación no implementa lecturas, escrituras, colas ni reconciliación de
movimientos con Firebase.

## 045 - DTO y mapper remoto de movimientos

El documento futuro `users/{uid}/movements/{movementUuid}` se representa mediante
`RemoteMovementDto` con únicamente los campos permitidos por las reglas Firestore.
No contiene el ID local de Room, `syncStatus` ni `lastSyncedAt`.

La versión inicial del documento remoto es `schemaVersion = 1`. `date` usa texto ISO
`YYYY-MM-DD`; `createdAt`, `updatedAt` y `deletedAt` usan `Firebase Timestamp`.
La conversión entre `LocalDateTime` y `Timestamp` usa UTC y conserva nanosegundos.

El mapper remoto valida UUID canónico, igualdad entre UUID y document ID, versión,
campos requeridos, enums y reglas de negocio. Un DTO remoto válido produce un
`Movement` sin ID Room, con estado local `SYNCED` y sin asignar `lastSyncedAt`.

Esta decisión agrega únicamente el contrato y mapeo puros. No activa lecturas,
escrituras ni sincronización de movimientos con Firestore.

## 046 - Núcleo puro de reconciliación Cloud Sync

`MovementSyncReconciler` recibe movimientos locales, snapshots remotos puros y un
tiempo de sync explícito. Devuelve `SyncReconciliationPlan` con acciones declarativas;
no ejecuta escrituras Room o Firestore.

Las acciones distinguen uploads visibles, uploads de tombstones, inserciones y
actualizaciones locales, marcado synced, errores locales y remotos inválidos.
Los payloads remotos no contienen ID Room, `syncStatus` ni `lastSyncedAt`.

UUID decide identidad y `updatedAt` decide conflictos. Los tombstones ganan empates
contra registros visibles. Si dos registros visibles tienen el mismo `updatedAt`
pero contenido distinto, un local pendiente, local-only o en error gana y solicita
upload; si el local ya estaba `SYNCED`, gana remoto. Esta regla protege cambios
locales todavía no confirmados sin volver a subir registros ya sincronizados.

Aceptar un remoto para una fila local preserva el ID Room y el `createdAt` local,
mantiene tombstones en vez de borrar físicamente y asigna `SYNCED` con el tiempo de
sync recibido. Un remoto nuevo usa ID local `0` hasta que la futura capa de
persistencia lo inserte.

Esta fase no agrega llamadas Firestore, ejecución de planes, scheduler, background
sync, cambios Room, DAO, backup, reglas ni UI.

## 047 - Boundary Firestore remoto de movimientos

`CloudMovementRemoteDataSource` separa el futuro motor de sync del SDK Firestore.
Su implementación concreta recibe UID explícito y opera únicamente sobre:

```text
users/{uid}/movements/{movementUuid}
```

Fetch usa fuente servidor y devuelve cada documento como input válido o inválido
para reconciliación. Un documento mal formado no invalida toda la colección.

Los writes son upserts mediante `set` con `RemoteMovementDto`; el document ID es el
UUID canónico del payload. Movimiento visible exige `deletedAt = null` y tombstone
exige `deletedAt` presente. No se escriben ID Room, `syncStatus` ni `lastSyncedAt`.

El boundary no ofrece delete físico, no modifica `authorizedUsers`, no está
registrado en el app container y no activa sync, UI, startup, WorkManager ni tareas
en background.

## 048 - Motor manual de Cloud Sync

`CloudSyncEngine.syncNow()` coordina una ejecución manual y explícita de Cloud Sync.
Primero exige una sesión autorizada y usa únicamente el UID de esa cuenta para leer
y escribir `users/{uid}/movements`.

El motor captura un tiempo de sync, lee Room incluyendo tombstones, obtiene los
documentos remotos y delega todas las decisiones de conflicto a
`MovementSyncReconciler`. Luego aplica cada acción de forma independiente:

- los uploads usan `CloudMovementRemoteDataSource` y después actualizan solo
  `syncStatus` y `lastSyncedAt` en Room;
- los remotos aceptados se insertan o actualizan como `SYNCED`;
- los tombstones se conservan local y remotamente sin borrado físico;
- los errores por item marcan `SYNC_ERROR` cuando existe una fila local;
- los documentos remotos inválidos se omiten y producen resultado parcial.

Las escrituras remotas usan una transacción Firestore y comparan `updatedAt` contra
el documento actual. Una versión remota más nueva rechaza el write; un tombstone
remoto también gana un empate contra un payload visible. El rechazo produce error
remoto por item y no descarta datos locales.

Las actualizaciones descargadas y los cambios de metadata local usan compare-and-set
transaccional sobre `id`, `uuid`, `updatedAt`, `deletedAt` y `syncStatus`. Si la fila
cambió después de reconciliar o durante un upload, el motor no la sobrescribe ni la
marca `SYNCED`; devuelve resultado parcial para reintentar con un snapshot nuevo.

El delete local conserva borrado físico únicamente para filas `LOCAL_ONLY` sin
historial de sync. Una fila que ya pudo existir remotamente se convierte en
`PENDING_DELETE` con `deletedAt` y permanece en Room, evitando que un documento
remoto anterior la resucite en la siguiente ejecución manual. Antes de iniciar un
write remoto, el motor mueve la fila a estado pendiente mediante compare-and-set;
así, un delete concurrente durante el primer upload también crea tombstone.

`CloudSyncResult` distingue éxito, resultado parcial, sesión cerrada, cuenta no
autorizada y fallo general, con conteos sin datos financieros.

El motor queda registrado en el app container, pero ninguna UI ni lifecycle lo
invoca automáticamente. Esta decisión no agrega scheduler, WorkManager, sync al
inicio, indicador Home, cambios de backup ni cambios de reglas Firestore.

## 049 - Control manual de Cloud Sync en Ajustes

Ajustes muestra la acción explícita `Sincronizar ahora` únicamente para una cuenta
autorizada. `SettingsViewModel` invoca `CloudSyncEngine` mediante `CloudSyncRunner`;
los composables solo reciben estado y callbacks.

Un state holder pequeño representa `idle`, ejecución, éxito, resultado parcial,
sesión cerrada, cuenta no autorizada y fallo. Durante la ejecución bloquea llamadas
repetidas y la UI deshabilita el botón. Los resultados muestran conteos operativos
sin detalles financieros.

La sincronización solo inicia al tocar el botón. Esta decisión no agrega ejecución
en startup, cierre, foreground, login, scheduler, WorkManager, background,
notificaciones ni indicador Home.

## 050 - Inicio de sesión legacy compatible con canary

La acción explícita de inicio de sesión en Ajustes usa temporalmente
`GoogleSignInClient` directamente. Credential Manager queda fuera de este botón
porque cancelaba antes de devolver credenciales y un canary aislado confirmó que
el flujo legacy funciona con la misma app Firebase, package, firma y web client ID.

El cliente legacy se crea con la Activity que posee la UI, usa el web client ID
generado como `default_web_client_id`, solicita ID token y email, y procesa una
sola vez el Intent devuelto por Google. El launcher solo devuelve el ID token a la
capa de datos; la conversión a credencial Firebase,
`FirebaseAuth.signInWithCredential`, la verificación de autorización y el refresh
del estado de Ajustes permanecen compartidos.

Cancelar el fallback mantiene la sesión sin completar y muestra feedback visible
de cancelación. Recibir un resultado sin ID token muestra un fallo seguro distinto.
El código legacy `10` (`DEVELOPER_ERROR`) muestra feedback de configuración sin
exponer client IDs, tokens ni datos de cuenta en logs.
El flujo legacy nunca se inicia por lifecycle ni se relanza automáticamente.
Credential Manager puede reevaluarse después, pero no debe bloquear el camino
compatibilidad confirmado. Esta decisión no cambia sync, scheduler, Room, reglas
Firestore, backup, restore ni comportamiento de movimientos.

Cerrar sesión limpia primero la cuenta seleccionada por `GoogleSignInClient` desde
la capa UI propietaria de la Activity. Después, aunque esa limpieza legacy falle,
el ViewModel continúa con el cierre de Firebase Auth y la limpieza del estado de
Credential Manager mediante el repositorio. Ninguna referencia a Activity se
guarda en el ViewModel.

## 051 - Activación persistente de Cloud Sync

La primera ejecución manual de Cloud Sync que termine con `SUCCESS` o `PARTIAL`
guarda un flag local persistente en preferencias. `SIGNED_OUT`, `UNAUTHORIZED` y
`FAILURE` no activan el flag. El flag sobrevive reinicios y cierre de sesión, no se
sincroniza con Firestore y no usa Room.

La restricción original que bloqueaba restore solo por este flag fue reemplazada
por la decisión `061`. El flag sigue siendo irreversible, pero restore depende del
estado actual de Cloud Sync y la cuenta.

Mientras una sincronización manual está ejecutándose, Ajustes deshabilita y el
ViewModel rechaza defensivamente inicio de sesión, cierre de sesión y refresh de
autorización. No se cancela la sincronización en curso.

## 052 - Preferencia local cloudSyncEnabled independiente de cloudSyncActivated

MiFlujo distingue dos flags locales de Cloud Sync:

```text
cloudSyncActivated -> flag irreversible de seguridad, se activa con el primer
                       sync exitoso o parcial.
cloudSyncEnabled   -> preferencia de usuario, togglable on/off, controla si la
                       UI de sync manual está activa.
```

`cloudSyncEnabled` se almacena en SharedPreferences en el mismo archivo que
`cloudSyncActivated` (`miflujo_cloud_sync_preferences`), con una clave
independiente (`cloud_sync_enabled`).

Valor por defecto:

```text
Si Cloud Sync nunca fue activado  -> false
Si Cloud Sync ya fue activado     -> true
```

Cuando `cloudSyncActivated` ya es `true`, el default de `cloudSyncEnabled` es
`true` porque es el valor más seguro y amigable: el usuario ya sincronizó y
espera que la sincronización siga activa. Una vez que el usuario establece un
valor explícito, el default basado en activación ya no se consulta.

El botón `Sincronizar ahora` solo se habilita cuando:

```text
Cuenta autorizada AND cloudSyncEnabled = true AND no hay operación en curso
```

Si la cuenta está autorizada pero `cloudSyncEnabled = false`, Ajustes muestra:

```text
Cloud Sync está desactivado. Puedes activarlo para sincronizar manualmente.
```

Activar `cloudSyncEnabled` no inicia sync automáticamente.

Toggling `cloudSyncEnabled` no modifica `cloudSyncActivated`. Toggling
`cloudSyncActivated` no modifica `cloudSyncEnabled`. Las dos preferencias son
independientes en lectura, escritura y persistencia.

Esta decisión no agrega scheduler, background sync, indicador Home, cambios
Room, cambios Firestore, cambios de backup ni cambios de restore.

## 053. Verificar certificado del APK real ante OAuth statusCode=10

Durante la integración de Google Sign-In y Firebase Auth para Cloud Sync, MiFlujo
falló repetidamente antes de completar la autenticación con Firebase:

```text
GoogleSignInClient fallback result received: resultCode=0
ApiException statusCode=10
```

Una app canary separada funcionó correctamente usando el mismo package name, el
mismo SHA debug esperado en Firebase, el mismo `google-services.json`, el mismo
`default_web_client_id`, `firebase-auth:24.0.1` y
`play-services-auth:21.1.1`.

Durante el diagnóstico se probaron y descartaron estas hipótesis:

- Launcher de Activity Result en Compose.
- Dependencias directas de Credential Manager y Google ID.
- Versión de `play-services-auth`.
- Versión de Firebase Auth.
- Desajuste de `google-services.json`.
- Activity puente frente al flujo normal.
- Limpieza mediante `signOut` y `revokeAccess`.

La causa raíz fue que el APK de MiFlujo que fallaba era un artefacto anterior,
experimental o desactualizado, firmado con un certificado distinto al registrado
en Firebase y Google Cloud. El APK recompilado desde un árbol limpio usó el
debug keystore esperado y Google Sign-In funcionó.

El incidente reapareció después de desinstalar e instalar nuevamente porque se
volvió a instalar el mismo artefacto incorrecto. El APK instalado era idéntico a:

```text
app/build/intermediates/apk/debug/app-debug.apk
```

Ese archivo usaba un certificado distinto al mostrado por `signingReport`. En
cambio, el APK correcto era:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Un `clean` seguido de `assembleDebug` eliminó el intermediario desactualizado y
regeneró el APK con el certificado esperado. Desinstalar por sí solo no corrige
OAuth si después se instala nuevamente el mismo APK firmado incorrectamente.

```bash
./gradlew clean :app:assembleDebug
```

Ante OAuth `statusCode=10`, se debe verificar primero el certificado del APK real
que se está probando antes de cambiar código. No basta con revisar únicamente el
resultado de Gradle `signingReport`.

Para verificar el APK generado:

```bash
~/Android/Sdk/build-tools/36.1.0/apksigner verify --print-certs \
  app/build/outputs/apk/debug/app-debug.apk
```

Para verificar exactamente el APK instalado en el dispositivo:

```bash
installed_apk=$(adb shell pm path com.carlos.miflujo | sed 's/^package://' | tr -d '\r')
adb pull "$installed_apk" /tmp/miflujo-installed.apk

~/Android/Sdk/build-tools/36.1.0/apksigner verify --print-certs \
  /tmp/miflujo-installed.apk
```

Resultado final validado:

- Google Sign-In completó correctamente.
- Firebase Auth completó correctamente.
- La autorización de Firestore devolvió `Authorized`.
- El cierre de sesión completó correctamente.
- Un nuevo inicio de sesión completó correctamente.

## 054 - Política pura de decisión para scheduler de Cloud Sync

Los disparadores de Cloud Sync comparten una política pura que decide entre
`RUN` y un motivo explícito de omisión antes de solicitar una ejecución.

Prioridad de omisión:

```text
disabled
account operation running
already running
offline
account not authorized
not activated
no pending local changes
```

`MANUAL_SETTINGS` puede ejecutar la primera sincronización y no requiere cambios
locales pendientes. Los disparadores automáticos requieren que Cloud Sync ya esté
activado. `APP_FOREGROUND` y `CONNECTIVITY_RECOVERED` pueden ejecutar sin cambios
locales pendientes para descargar cambios remotos. `FOREGROUND_PENDING_TIMER` y
`WORK_MANAGER_BACKUP` requieren cambios locales pendientes.

Esta decisión solo agrega la política reutilizable. No agrega disparadores
automáticos, temporizador, ejecución al volver a foreground, reacción automática
a conectividad, WorkManager ni cambios al motor de Cloud Sync.

## 055 - Coordinador reutilizable de solicitudes de Cloud Sync

Las futuras fuentes de solicitudes de Cloud Sync usan un coordinador común para:

1. generar un request ID,
2. registrar la solicitud,
3. aplicar la política de decisión,
4. registrar la decisión,
5. ejecutar Cloud Sync únicamente cuando la decisión sea `RUN`.

El coordinador recibe un `CloudSyncSchedulerDecisionInput` completo y delega la
ejecución mediante una interfaz suspendida que conserva el mismo request ID y
trigger reason. No consulta ni posee estado de cuenta, conectividad, preferencias,
Room o Firestore. Cada caller debe construir el input con su estado real.

Esta decisión no agrega triggers automáticos, timer foreground, observer de
foreground, reacción a conectividad ni WorkManager. El flujo manual de Ajustes
permanece sin cambios porque todavía no comparte una fuente completa de estado con
los futuros triggers y no debe usar valores simulados ni duplicar logs.

## 056 - Preparación de estado runtime para scheduler de Cloud Sync

El estado runtime del scheduler se representa por separado del coordinador. Reúne
los flags requeridos por la política y los convierte de forma pura en
`CloudSyncSchedulerDecisionInput` para un trigger específico.

El coordinador no consulta ni posee este estado. Cada trigger futuro debe construir
`CloudSyncSchedulerRuntimeState` desde fuentes reales de la app, convertirlo a
decision input y llamar al coordinador.

Un adaptador pequeño permite que una ejecución aprobada por el coordinador delegue
en `ManualCloudSyncStateHolder.syncNow(requestId, reason)` sin mover ni duplicar la
lógica actual. El holder expone únicamente una lectura segura de su guard de
ejecución existente.

Esta preparación no agrega triggers automáticos, observers, timers ni WorkManager,
y no cambia el comportamiento visible de Ajustes.

## 057 - APP_FOREGROUND como primer trigger automático de Cloud Sync

Al entrar la app en foreground, MiFlujo construye estado runtime desde las fuentes
reales de conectividad, cuenta, preferencias, activación y ejecución, y solicita
Cloud Sync mediante el coordinador con reason `APP_FOREGROUND`.

Este trigger nunca realiza la primera activación: la política exige que
`cloudSyncActivated` ya sea `true`. No requiere cambios locales pendientes porque
puede descargar cambios remotos creados en otro dispositivo.

La solicitud se emite como máximo una vez por entrada a foreground. Mientras el
estado de cuenta está cargando o existe una operación de cuenta, espera a que el
estado se estabilice sin timers, sleeps ni polling. Recomposición o emisiones
repetidas no crean solicitudes adicionales para la misma entrada.

Esta decisión no agrega WorkManager, timer foreground, reacción automática a
conectividad ni trabajo periódico en background. La sincronización manual de
Ajustes conserva su flujo y reason `MANUAL_SETTINGS`.

## 058 - Proveedor de cambios locales pendientes para scheduler

El scheduler dispone de un proveedor suspendido y barato para consultar si Room
contiene trabajo local pendiente de envío. La consulta usa el campo existente
`sync_status` y considera pendientes:

```text
PENDING_UPLOAD
PENDING_DELETE
SYNC_ERROR
```

`SYNCED` y `LOCAL_ONLY` no cuentan como trabajo pendiente. `LOCAL_ONLY` conserva
su significado de dato local creado con Cloud Sync apagado o todavía no activado.

El proveedor existe para que futuros triggers como `FOREGROUND_PENDING_TIMER` y
`WORK_MANAGER_BACKUP` puedan omitir ejecuciones cuando no haya trabajo local.
`APP_FOREGROUND` sigue sin requerir pendientes porque puede descargar cambios
remotos de otro dispositivo.

Esta decisión no agrega timer, WorkManager, trigger por conectividad ni nuevas
solicitudes automáticas. Tampoco cambia el esquema Room ni el comportamiento del
motor de Cloud Sync.

## 059 - WorkManager como respaldo one-time de cambios locales pendientes

Cloud Sync usa WorkManager únicamente como red de seguridad para subir cambios
locales pendientes. Cada solicitud crea un `OneTimeWorkRequest` con:

```text
unique work name = cloud_sync_backup
ExistingWorkPolicy = KEEP
network constraint = CONNECTED
backoff = EXPONENTIAL
```

No se agrega trabajo periódico, no se ejecuta cada 90 segundos en background y no
se usa salir de la app como trigger.

El worker construye estado runtime real desde las preferencias de Cloud Sync, el
estado de activación, la cuenta cloud actual, el guard compartido de ejecución y
`CloudSyncPendingChangesProvider`. La conectividad se considera disponible dentro
del worker porque WorkManager solo lo inicia cuando se cumple `CONNECTED`; no se
mantiene un segundo monitor de red en background. `accountOperationRunning` es
`false` porque las operaciones de cuenta actuales pertenecen al ViewModel de
Ajustes y no existe un runner de cuenta en background.

La política del scheduler sigue siendo la fuente de verdad. `WORK_MANAGER_BACKUP`
solo ejecuta cuando Cloud Sync está habilitado, ya fue activado, la cuenta está
autorizada, no existe otro sync en ejecución y Room contiene `PENDING_UPLOAD`,
`PENDING_DELETE` o `SYNC_ERROR`. Nunca realiza la primera activación.

`CloudSyncRunCoordinator` vive en el app container y comparte un único
`AtomicBoolean` entre sync manual, `APP_FOREGROUND` y WorkManager. También conserva
los logs de inicio/fin y actualiza activación y timestamp únicamente para resultados
`SUCCESS` o `PARTIAL`. `ManualCloudSyncStateHolder` delega la ejecución a este
coordinador y mantiene el mismo estado visible de Ajustes.

El enqueue ocurre en un decorador del repositorio de movimientos, después de que
la escritura local termina correctamente. Crear o editar con Cloud Sync habilitado
y previamente activado asigna `PENDING_UPLOAD`; después se consulta Room y se
encola el trabajo único si existe algún estado pendiente. Delete usa el resultado
persistido de Room mediante el mismo proveedor. Con Cloud Sync apagado o todavía
no activado, crear/editar usa `LOCAL_ONLY` y no se encola trabajo. Restore por
reemplazo no encola WorkManager.

WorkManager no reemplaza `Sincronizar ahora` ni `APP_FOREGROUND`. Un resultado
exitoso o parcial termina en success; offline, otra ejecución activa, una operación
de cuenta activa o un fallo reintentable usan retry con backoff. Estados disabled,
not activated, sin pendientes, signed out o unauthorized terminan sin reintento.

## 060 - CONNECTIVITY_RECOVERED mientras la app está abierta

MiFlujo solicita Cloud Sync con reason `CONNECTIVITY_RECOVERED` únicamente cuando
la conectividad cambia de no disponible a disponible mientras la app está en
foreground. El estado inicial online solo inicializa el gate y no crea una
solicitud, porque `APP_FOREGROUND` ya cubre la entrada a la app.

El gate conserva un solo evento de recuperación pendiente si la cuenta todavía
está cargando o existe una operación de cuenta. Cuando ese estado queda listo,
emite una sola solicitud sin timers, polling ni sleeps. Emisiones repetidas de
conectividad disponible, recomposición y transiciones a offline no duplican la
solicitud. Un evento pendiente se descarta si la app pasa a background.

Este trigger requiere Cloud Sync habilitado, activación previa, cuenta autorizada
y ausencia de otra ejecución u operación de cuenta. No realiza la primera
activación y no requiere cambios locales pendientes, porque puede descargar
cambios remotos creados en otro dispositivo.

`CONNECTIVITY_RECOVERED` coexiste con el respaldo de WorkManager. No cancela ni
modifica su trabajo; `CloudSyncRunCoordinator` evita ejecuciones simultáneas.

## 061 - Restore local según estado actual de Cloud Sync

Restaurar un respaldo local ya no queda bloqueado permanentemente por haber
activado Cloud Sync alguna vez. Restore se bloquea únicamente mientras existe una
ejecución de sync, una operación de cuenta o Cloud Sync está habilitado, activado
y usa una cuenta autorizada.

Restore vuelve a estar disponible cuando Cloud Sync está desactivado, la sesión
está cerrada o la cuenta no está autorizada. Esto conserva el comportamiento
local-first y evita dejar atrapado al usuario después de probar Cloud Sync.

La restauración continúa siendo local y transaccional. No elimina datos remotos,
no solicita scheduler, no encola WorkManager y restaura movimientos como
`LOCAL_ONLY` sin convertirlos automáticamente en trabajo cloud pendiente.

## 062 - Estado de implementación de Cloud Sync en `main`

Después de publicar `v0.3.5`, `main` integra el trabajo de `v0.4.0`: Firebase
Auth con Google, autorización por UID, reglas de Firestore, sincronización de
movimientos, controles manuales y disparadores seguros de scheduler.

Cloud Sync sigue siendo opcional. Iniciar sesión o resultar autorizado no inicia
una sincronización; requiere habilitación local y una primera ejecución explícita.
Room continúa siendo la fuente observable de la UI. La app permanece utilizable
sin conexión, sin sesión y con Cloud Sync desactivado.

`v0.4.0` se publicó como release estable. Los documentos de plan y estrategia
deben leerse como diseño vigente y referencia de implementación, no como
indicación de que la funcionalidad sigue ausente del código de `main`.

## 063 - Retomar MiFlujo con ramas por módulo y UX de registro compacto (noviembre de 2026)

**Estado histórico de la captura:** propuesta en noviembre, posteriormente implementada en `catalogPreview`. Las decisiones de flujo siguen vigentes. Ver [seguimiento](work-in-progress.md).

- `main` es la referencia estable. Cambios únicamente documentales pueden realizarse directamente allí.
- El trabajo de código se agrupa por **módulos coherentes**, no por cambios pequeños individuales. Una rama puede reunir diversas iteraciones, commits y pruebas; al concluir se revisa mediante un PR hacia `main`.
- `dev` deja de ser una etapa obligatoria. Al comprobar el estado de GitHub, `dev` tenía cero commits exclusivos y estaba tres commits detrás de `main`. No se elimina automáticamente.
- Las issues son opcionales cuando el alcance es claro. Fusionar un módulo no implica publicar una release.
- Se prioriza como siguiente experimento `ux/quick-entry`: captura compacta en cápsula de dos líneas, dos controles de alternancia **únicos** (+/− y C$/US$), fecha compacta, categoría condicional, descripción y eventual registro consecutivo.
- El rediseño debe ser ligero, accesible, preservar validación y persistencia existentes y probarse con datos ficticios aislados de la instalación y Cloud Sync reales.
- Se detectó desfase de documentación/build: GitHub Release y README registran `v0.4.0`, mientras `app/build.gradle.kts` todavía contiene `versionName = "0.3.5"` y `versionCode = 5`. Verificar y resolver **antes de la próxima release**, no modificar silenciosamente como parte de actualización documental.

## 064 - Plan experimental de catálogo, comparaciones, metas y pagos (18 de diciembre de 2026)

**Aprobado para orientar el desarrollo experimental.** El [plan consolidado](experimental-plan.md)
recoge los requisitos, las razones de diseño, el orden y los criterios de validación.
Los cuatro experimentos se mantienen independientes para proteger la captura rápida y
los datos reales. La composición visual queda abierta a evaluación. La preparación para
producción requiere autorización independiente. Registrar los avances en el
[seguimiento del módulo](work-in-progress.md).
