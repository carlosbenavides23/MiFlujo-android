# Plan experimental de MiFlujo

**Aprobado el 18 de diciembre de 2026 · [Decisión 064](decisions.md)**

Este documento reúne las decisiones funcionales y técnicas para la siguiente etapa.
El [seguimiento](work-in-progress.md) registra qué se ha implementado y verificado.
La aprobación del plan no implica que las funciones estén disponibles en producción.

- **Aprobado** incluye las reglas, valores iniciales y límites descritos en cada funcionalidad.
- **Provisional** identifica referencias de diseño y alternativas que se evaluarán durante el desarrollo.
- **Diferido** identifica decisiones que requieren evidencia posterior o autorización independiente.

## Alcance y arquitectura aprobados

> Abro, registro dinero, veo cómo va el mes, cierro.

MiFlujo debe funcionar desde la primera apertura, sin cuenta, conexión ni configuración
previa. Mostrar primero las acciones frecuentes y revelar la personalización y las
opciones avanzadas en contexto. Las preferencias no pueden desactivar las garantías de integridad.

- Conservar Compose, Material 3, ViewModel, casos de uso, repositorios y Room como fuente observable. Las escrituras pasan por repositorios. Mantener las reglas de cálculo independientes de la pantalla para poder comprobarlas con fechas y datos conocidos.
- Trabajar en instalaciones y almacenamiento aislados, con datos ficticios y sin acceso a servicios reales. Una rama por sí sola no aísla la aplicación. Aprovechar [catalogLab y catalogPreview](customizable-categories.md) para validación funcional e integración visual respectivamente, según sus capacidades. No borrar datos previos de las variantes.
- Mantener independientes el catálogo candidato, los datos experimentales de metas y los de pagos. Comparaciones solo lee movimientos. Compartir tipos, formato de dinero, fechas, iconos y componentes visuales sin exigir que otro experimento esté terminado. Preferir las dependencias actuales. La distribución final de archivos, clases y bases queda abierta.
- Mantener C$ y US$ separados en entradas, saldos y resultados. Usar importes en unidades menores con `Long`, validar precisión y límites y detectar desbordamientos. Evitar cálculos monetarios en coma flotante. Redondear solo donde corresponda al resultado mostrado o sugerido.
- Usar identidades portables estables para entidades y operaciones. Los identificadores locales de Room no son identidades compartidas. Distinguir fecha civil efectiva de instante de registro. Las acciones repetidas o concurrentes deben producir una sola escritura por operación lógica.
- Preservar la ergonomía de Quick Entry, su borrador, cola provisional, edición, teclado y confirmación en lote. Evitar lecturas de metas, programación de avisos o cálculos comparativos en la ruta de captura. Metas y pagos no crean, editan ni eliminan movimientos, no alteran el saldo y quedan fuera del reporte financiero.

Los modelos siguientes describen información y relaciones necesarias. Los nombres de campos,
la organización de tablas y las versiones de esquema se resolverán al desarrollar cada etapa.

## Categorías predeterminadas

**Aprobado.** Ocho fichas normales de un solo nivel, con ámbito `BOTH`, grupo `OTHER`
y `iconColor = null` para seguir el tema. Estos valores coinciden con los del editor
experimental. Los ingresos mantienen su tratamiento de ingreso. Las claves ya existen en
`CatalogIcons.kt`.

| Orden inicial | Categoría | Icono |
| ---: | --- | --- |
| 1 | Alimentación | `restaurant` |
| 2 | Electricidad | `electricity` |
| 3 | Agua | `water` |
| 4 | Internet | `internet` |
| 5 | Transporte | `directions_bus` |
| 6 | Combustible | `local_gas_station` |
| 7 | Salud | `medical_services` |
| 8 | Gastos personales | `shopping_bag` |

**Modelo y preferencias.** Reutilizar la ficha del catálogo con UUID, nombre, ámbito,
grupo, icono, color opcional, orden, archivo y revisión. Permitir las mismas operaciones
que en cualquier categoría personalizable, incluidos cambio de nombre, icono, color,
archivo y restauración manual. Mantener el orden contextual por uso reciente del selector.
El orden inicial sirve de referencia sin uso previo.

### Inicialización y compatibilidad

| Situación | Resultado exigido |
| --- | --- |
| Instalación nueva | Las ocho fichas disponibles desde la primera selección, con UUID estables comunes entre instalaciones. |
| Instalación existente sin el conjunto inicial | Incorporar solo las fichas faltantes, preservando las personalizadas y los movimientos. |
| UUID inicial existente | Conservar nombre, orden, icono, color y estado de archivo, incluso si ya no coincide el nombre. |
| Ficha personal equivalente con otro UUID | Omitir el duplicado. Si está archivada, respetar el archivo. No fusionar ni reasignar referencias. |
| Reinicio, reintento o actualización posterior | Mantener el resultado de la inicialización, incluidas omisiones. No recrear fichas por ausencia o cambio de nombre. |
| Restauración futura con catálogo | Respetar el catálogo restaurado. Un catálogo vacío deliberadamente es distinto de un formato antiguo sin catálogo. |

Resolver primero por identidad. Para prevenir duplicados iniciales entre categorías
personales, comparar nombres de forma conservadora (espacios, mayúsculas y normalización
Unicode). Una subcategoría histórica «Agua» no sustituye a la nueva categoría «Agua».
El nombre no se convierte en identidad ni en una restricción general de edición.
Aplicar la inicialización de forma transaccional e idempotente. Registrar su aplicación
por catálogo, incluidas omisiones, mediante un marcador versionado o solución equivalente.
Su representación portable queda diferida.

Conservar las referencias de `LegacyCategoryCatalog` a Ingreso general, Costos fijos,
Mantenimiento, Otros y las subcategorías Agua, Luz e Internet. Excluirlas de nuevas
selecciones, incluso si fueron renombradas. Verificar la regla al guardar y en el selector.
Distinguir historial y archivo internamente solo si hace falta para cumplir estas reglas.
No crear una interfaz para copiar categorías históricas.

- Al editar un movimiento, mostrar y conservar la relación histórica original si se mantienen el tipo y la clasificación. Cambiar el importe o detalle no borra la subcategoría. Una sustitución explícita elimina la referencia anterior y valida la nueva selección.
- En Quick Entry experimental, tanto ingreso como egreso admiten categoría nula. «Sin categoría» es una presentación de esa ausencia. No persistir una ficha ficticia. La producción heredada mantiene sus [reglas de egresos y costos fijos](business-rules.md) hasta la transición autorizada.
- Mantener las referencias para el historial, reportes e importaciones. Excluir una ficha de nuevas selecciones no invalida un registro previo.

## Comparaciones mensuales

**Aprobado.** Ofrecer la comparación dentro de Reporte, conservando el resumen mensual
como vista inicial. El usuario puede elegir dos meses de distintos años, invertirlos,
seleccionar moneda y alternar meses completos o períodos equivalentes.

**Modelo derivado.** Dos intervalos de fechas, moneda, cantidad de movimientos visibles,
ingresos, egresos, flujo neto y desglose por tipo e identidad de categoría. Comparar
solo movimientos persistidos visibles por fecha contable. Excluir borradores, cola,
eliminados y tombstones. No almacenar resultados en nuevas tablas.

- **Inicio.** Mes seleccionado frente al anterior. Dos meses cerrados usan sus calendarios completos. Si interviene el mes en curso, usar días equivalentes por defecto.
- **Días equivalentes.** Desde el día 1 hasta el menor entre el día de corte y la duración de ambos meses. El 31 de marzo frente a febrero abarca 28 o 29 días en ambos. Mostrar los intervalos efectivos. En modo completo advertir si el mes sigue abierto. No proyectar resultados.
- **Opciones.** Permitir cambiar la base, por ejemplo al mismo mes del año anterior, ordenar las categorías por diferencia y ocultar filas sin variación. Nunca convertir ni sumar monedas.

Para cada moneda, calcular neto como ingresos menos egresos. Si A es el valor analizado
y B la base, mostrar la diferencia monetaria con signo `A − B`. Con base positiva y
sin cruce de signo, la variación es `100 × (A − B) / B`, calculada con precisión decimal
y mostrada inicialmente con un decimal. Interpretar un aumento de egresos como mayor gasto.
Comunicar dirección y significado también mediante texto.

| Caso | Presentación |
| --- | --- |
| Ningún registro en ambos intervalos para la moneda | Estado vacío independiente de la otra moneda. |
| Solo un intervalo con registros | Mostrar importes disponibles y señalar la ausencia. Evitar inferir una caída del 100 % por falta de registros. |
| Ambos con registros y un indicador ausente | Ese indicador vale cero. De 100 a 0 corresponde −100 %. |
| Base cero | De 0 a 0, sin cambios. De 0 a un importe positivo, nuevo importe. De 0 a neto negativo, nuevo déficit. Sin división por cero. |
| Neto con base negativa o cambio de signo | Diferencia monetaria y explicación del déficit, equilibrio o paso a superávit y viceversa. Omitir el porcentaje convencional. |

Unir las categorías presentes en ambos períodos por UUID y tipo. Mantener archivadas,
agrupar renombradas por identidad y separar homónimas. Una categoría presente solo en
un lado se identifica como nueva en el período o sin actividad en el otro. No unir una
subcategoría heredada con una categoría moderna por nombre. Contabilizar por separado
«Sin categoría» y referencias no resueltas sin perder ni duplicar importes.

Reutilizar el cálculo de `CalculateFlexibleMonthlyReport` y sus adaptadores para ambos
intervalos con una lectura coherente. En `CatalogPreviewApp`, tomar las identidades antes
de la adaptación a grupos tradicionales, que reúne varias categorías en «Otros».
Los desgloses deben reconciliar con los totales de cada moneda y tipo.

## Metas de ahorro

**Aprobado.** Varias metas independientes, con vista general y detalle individual.
Representan el progreso declarado por el usuario. No reservan fondos ni funcionan como
cuentas. Evitar presentar la suma de metas como ahorro disponible.

| Concepto | Datos y reglas |
| --- | --- |
| Meta | UUID, nombre, objetivo positivo, moneda, fecha objetivo opcional, icono y color personalizables, archivo, nota opcional y fechas de registro. |
| Operación | UUID, meta, tipo, variación en unidades menores, fecha efectiva, instante de registro, nota y referencia de corrección cuando corresponda. |
| Progreso | Suma de operaciones individuales, única fuente de verdad. El progreso inicial distinto de cero también genera una operación. |

- **Creación.** C$ inicialmente, progreso cero, sin fecha y color del tema. Permitir elegir moneda y personalización. Proteger la moneda cuando ya hay historial.
- **Acciones principales.** Aportar incrementa el progreso y Reducir lo disminuye. Ambas aceptan importes positivos. El ajuste directo es secundario y registra la diferencia entre el valor deseado y el actual. Rechazar ajustes sin cambio y resultados negativos.
- **Historial.** Mostrar aportaciones, reducciones, ajustes y correcciones. Validar el saldo y escribir en una misma transacción. Evitar dobles envíos y reversiones repetidas.
- **Cumplimiento.** Alcanzar o superar el objetivo completa la meta. Mostrar el excedente y el porcentaje real aunque el indicador se llene al 100 %. Si el progreso vuelve a quedar por debajo, la meta vuelve a estar activa. Una fecha superada es información, no un estado independiente ni un bloqueo.
- **Gestión.** Permitir editar, archivar, recuperar y eliminar. Archivar conserva el historial. Eliminar exige confirmación explícita que identifique la meta y advierta de la pérdida de todo su historial. Cancelar conserva ambos. Confirmar elimina ambos de forma atómica sin afectar otras metas ni movimientos.

### Ritmo sugerido

Con fecha futura, calcular `restante = máximo(objetivo − progreso, 0)` y los días
naturales reales entre hoy y la fecha objetivo. La referencia diaria es el restante
dividido por esos días. La sugerencia semanal equivale a siete días de ritmo y la mensual
al ritmo proporcional de un mes calendario. No contar oportunidades discretas de
aportación ni asumir meses uniformes de 30 días. Calcular con precisión y redondear
al final en unidades menores. Recalcular al cambiar fecha, objetivo, progreso o día actual.

Mostrar inicialmente la sugerencia mensual en el resumen y ambas, semanal y mensual,
en el detalle. Permitir personalizar su presentación. Sin fecha o con objetivo cumplido,
omitir sugerencias. Si vence hoy, mostrar lo que falta hoy. Si pasó la fecha, informar
del restante y permitir continuar o cambiar la fecha. Nunca dividir por cero.

**Por concretar durante la implementación.** Fijar y documentar qué intervalo de
calendario representa el mes de referencia, el redondeo y cómo mostrar un ritmo que
supere lo que falta en plazos cortos. Verificar febrero, años bisiestos y fin de mes.

## Pagos recurrentes

**Aprobado.** Seguimiento semiautomático de suscripciones, servicios y otras obligaciones.
Cada vencimiento requiere una decisión del usuario. El paso del tiempo solo modifica
qué se muestra o recuerda. Confirmar durante el experimento registra la resolución del
vencimiento, sin ejecutar un pago bancario ni crear un egreso.

| Concepto | Información y comportamiento |
| --- | --- |
| Programación | UUID, nombre, moneda, modalidad e importe fijo o estimación opcional, primer vencimiento, frecuencia, intervalo, ancla, fin opcional, estado y revisión. Admite nota, icono, color y preferencias de aviso. |
| Vencimiento | Identidad estable y única dentro de la programación, fecha contractual, datos previstos de esa ocasión, moneda, importe real y fecha efectiva si se confirma, resolución, revisión e información de corrección. |
| Recordatorio | Preferencias de entrega y siguiente aviso, incluido el aplazamiento. El estado del trabajo de Android no determina si la obligación existe o está pagada. |

### Calendario y gestión

- Iniciar en C$ y frecuencia mensual. Admitir semanal, cada 14 días, mensual, bimestral, trimestral, semestral, anual e intervalos personalizados en días, semanas o meses. Distinguir dos fechas al mes, como 15 y último día, de un ciclo de 14 días. Permitir un fin por fecha o número de repeticiones.
- Calcular con `java.time` desde el ancla original. Si un día no existe, usar el último válido y recuperar el ancla posteriormente. El 31 de enero lleva al 28 o 29 de febrero y luego al 31 de marzo. El 29 de febrero anual lleva al 28 en años comunes. Distinguir día fijo de último día del mes.
- **Activa, pausada o cancelada** describe la programación. Pausar suspende nuevas ocasiones y avisos futuros. Reactivar continúa desde la siguiente fecha válida sin generar obligaciones durante la pausa. Cancelar termina la serie. Conservar historial y vencimientos anteriores sin resolver para su revisión explícita.
- **Próximo, pendiente hoy y vencido** se deducen de la fecha para cada ocasión abierta. **Confirmado y omitido** son resoluciones persistentes. Omitir solo afecta esa ocasión. Permitir corregir una resolución explícitamente con trazabilidad.
- Los cambios de frecuencia o importe se aplican hacia adelante. Conservar el historial y diferenciar ocasiones sucesivas aunque alguna siga pendiente. Recuperar los vencimientos de ausencias prolongadas sin emitir una notificación por cada evento antiguo.
- **Fijo.** Confirmar por el importe previsto. En la aplicación permitir revisar una variación puntual sin modificar automáticamente los siguientes importes.
- **Variable.** La estimación opcional debe identificarse como tal. Siempre abrir una interfaz para introducir o revisar el importe real positivo antes de confirmar.

### Inicio, avisos y privacidad

| Comportamiento | Valor inicial y opciones |
| --- | --- |
| Inicio | Mostrar desde un día antes, el día del vencimiento y mientras quede pendiente. Priorizar vencidos y agrupar varios avisos. Configurar anticipación independientemente del aviso externo. |
| Aviso externo | Al habilitar avisos, notificar el día del vencimiento. Hora preferida inicial 9:00 a. m. local, configurable. Canal propio discreto. |
| Avisos anticipados y repeticiones posteriores | Ambos desactivados inicialmente. Permitir configuración global y excepciones por pago. |
| Aplazar | Cambiar solo la siguiente entrega externa. Ofrecer intervalos habituales o fecha y hora. La obligación sigue en Inicio y conserva su vencimiento. Descartar la notificación tampoco la resuelve. |
| Importe fijo | Confirmación directa desde la acción de notificación por defecto cuando Android permita protegerla y el dispositivo esté desbloqueado. Permitir activar confirmación adicional. |
| Dispositivo bloqueado o protección no disponible | Ocultar datos sensibles y exigir desbloqueo. Usar revisión dentro de la aplicación si no se puede garantizar la acción protegida. |
| Permiso denegado o canal desactivado | Conservar Inicio, consulta y operaciones locales. Explicar cómo habilitar avisos en contexto. |

Solicitar permiso al activar avisos, sin interrumpir la primera apertura. Retirar avisos
obsoletos al resolver, modificar o cancelar. Una notificación atrasada debe volver a
comprobar identidad, revisión, importe y estado antes de actuar.

### Ejecución y concurrencia

- Usar WorkManager, ya incluido, sin requerir red. Permite trabajo persistente tras un cierre normal o reinicio. La hora es aproximada por Doze, ahorro de batería, cuotas y restricciones del fabricante. No prometer entregas durante una detención forzada.
- Reconciliar desde Room al abrir o reanudar, al cambiar reglas, resoluciones o avisos y ante cambios de reloj o zona. Inicio debe reflejar los vencimientos aunque el trabajo de fondo nunca se haya ejecutado. Evaluar trabajo único para el próximo aviso y revisión de respaldo, sin programar una serie infinita.
- Garantizar una sola ocasión por identidad lógica y una sola resolución vigente mediante restricciones persistentes y actualización transaccional condicionada al estado y revisión esperados. Proteger tanto la generación como la confirmación concurrente desde pantalla y notificación. Un reintento no vuelve a aplicar el cambio ni afecta otra ocasión. El trabajo único de Android por sí solo no garantiza esto.
- Usar acciones explícitas con `PendingIntent` inmutables y distinguibles por acción y ocasión. Los extras por sí solos no distinguen identidades. Cuando se necesite pantalla, abrir la actividad directamente. Verificar las capacidades de desbloqueo y evitar mutaciones desde la pantalla bloqueada.

## Referencias visuales provisionales

Evaluar la distribución en la interfaz experimental siguiendo [DESIGN.md](../DESIGN.md).
Preservar la legibilidad de importes y signos, contraste, texto ampliado, accesibilidad,
temas claro y oscuro y áreas táctiles adecuadas. Las siguientes composiciones son un
punto de partida para pruebas manuales, sin fijar una navegación ni geometría definitiva.

- Conservar Inicio, Movimientos y Reporte en la barra inferior y **+ Agregar** como acceso a Quick Entry. Explorar accesos compactos a Metas y Pagos después del resumen, una fila discreta de recordatorios y preferencias globales en Ajustes.
- En Reporte, explorar Resumen y Comparar, dos selectores de mes, intercambio, control de intervalo y moneda, filas de importes y barras horizontales accesibles.
- En Metas, comenzar con progreso **lineal en la lista y circular en el detalle**, importe acumulado, objetivo, restante y sugerencias. Dar protagonismo a Aportar y Reducir. El ajuste directo queda en segundo plano.
- En Pagos, agrupar vencidos, próximos, pausados e historial. Dar acceso al detalle de la serie y a las acciones sobre cada ocasión. Las notificaciones variables pueden abrir una revisión compacta.

## Orden de ejecución y criterios de validación

El orden organiza el desarrollo sin crear dependencias funcionales entre experimentos.
Cada etapa debe conservar los datos previos y registrar en el [seguimiento](work-in-progress.md)
qué se verificó, en qué entorno y qué falta por evaluar.

| Etapa | Criterio para revisar el resultado |
| --- | --- |
| 1. Consolidar la base experimental | Contrastar ramas y cambios locales, determinar la base a integrar, verificar aislamiento y establecer la referencia funcional y de rendimiento de Quick Entry. |
| 2. Categorías predeterminadas | Comprobar instalación nueva y existente, repetición e interrupción, equivalencias, archivo, renombre y edición histórica tras reabrir. Ninguna duplicación, reaparición o pérdida de referencias. |
| 3. Comparaciones mensuales | Contrastar con datos conocidos por moneda, fechas límite, meses desiguales, ceros, déficit, categorías archivadas o ausentes. Invertir los meses invierte la diferencia monetaria. Los desgloses cuadran. |
| 4. Metas de ahorro | Verificar suma de operaciones, retiros simultáneos, correcciones, exceso, fechas reales y sugerencias. Cancelar y confirmar la eliminación, reabrir y comprobar aislamiento de otras metas y movimientos. |
| 5. Pagos recurrentes | Validar primero calendario, después persistencia y concurrencia, luego avisos e Inicio. Probar doble confirmación, acciones antiguas, aplazamiento, pausa, reactivación y ausencia prolongada. Ningún movimiento automático. |
| 6. Integración visual conjunta | Evaluar navegación, comprensión, accesibilidad y estados vacíos. Comparar apertura de Quick Entry, teclado, selector y cola con la referencia y comprobar que se conservan borradores. |
| 7. Preparación para producción | **Requiere autorización independiente.** Definir entonces las comprobaciones exhaustivas de actualización, migraciones, respaldo, sincronización, recuperación y compatibilidad. |

**Validación proporcional.** Priorizar pruebas automatizadas de dominio con fechas
controladas y datos ficticios para dinero, redondeo, calendario e invariantes. Verificar
transacciones, restricciones, concurrencia, interrupciones y reapertura con Room en
Android aislado. Para iteraciones exclusivamente visuales priorizar compilación,
instalación aislada y evaluación manual. Evitar repetir auditorías completas sin cambios
en el riesgo.

En pagos combinar simulación de trabajo diferido con dispositivo real. Cubrir, según la
función afectada, canales desde API 26, acciones protegidas desde API 31, permisos desde
API 33, detención forzada en API 35 y cuotas en API 36. Comprobar bloqueo, desconexión,
cierre, reinicio, cambios horarios, ahorro de batería y restricciones del fabricante.
Un resultado unitario no acredita entrega real de notificaciones.

## Trabajo diferido y compatibilidad

- **Producción.** Mantener [Room financiera v3](data-model.md), respaldo v2 con lectura v1/v2 y Cloud Sync vigente. La base candidata de movimientos con catálogo v6 y el [JSON experimental v4](catalog-backup-format.md) tienen evolución propia. No deducir de sus números la próxima versión de producción.
- **Room y respaldo.** Decidir el esquema final, las migraciones y cómo transportar inicialización, archivo, metas con operaciones, series y vencimientos. Distinguir datos ausentes de listas vacías y explicar qué se reemplaza antes de restaurar. Preservar UUID, relaciones y [bloqueos de restauración](cloud-safe-restore.md). Reconstruir avisos locales. Excluir permisos, trabajos del sistema y comparaciones derivadas.
- **Cloud Sync.** Conservar autorización por UID, activación explícita, revisiones, pendientes y tombstones. Revisar [contratos de catálogo](catalog-firestore-contract.md) y [transición coordinada](customizable-categories.md) antes del corte. Resolver el orden de inicialización frente a catálogos remotos, eliminaciones, operaciones concurrentes que podrían producir progreso negativo y confirmaciones incompatibles de la misma ocasión en distintos dispositivos. La unicidad local no resuelve esos conflictos.
- **Integraciones futuras.** Dejar fuera la vinculación de metas con Quick Entry y de pagos con movimientos. Antes de registrar o vincular un egreso, resolver pagos registrados manualmente, duplicados, edición, eliminación y recuperación ante fallos. Diferir también PDF comparativo, proyecciones y tendencias ampliadas.

## Investigación técnica de referencia

- [YearMonth](https://developer.android.com/reference/java/time/YearMonth) permite calcular días reales y años bisiestos desde la API mínima actual. [lib-recur](https://github.com/dmfs/lib-recur) es una alternativa para interoperabilidad. La [RFC 5545](https://www.rfc-editor.org/rfc/rfc5545#section-3.3.10) omite fechas inválidas, mientras que los pagos deben ajustarlas y recuperar el ancla.
- [Trabajo persistente](https://developer.android.com/develop/background-work/background-tasks/persistent), [retrasos y restricciones](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work), [trabajo único](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work) y [pruebas de WorkManager](https://developer.android.com/develop/background-work/background-tasks/testing/persistent/integration-testing). Los recordatorios no requieren [alarmas exactas](https://developer.android.com/develop/background-work/services/alarms).
- Android documenta [canales](https://developer.android.com/develop/ui/compose/notifications/channels), [permiso de notificación](https://developer.android.com/develop/ui/compose/notifications/notification-permission), [acciones con desbloqueo](https://developer.android.com/reference/android/app/Notification.Action.Builder#setAuthenticationRequired(boolean)) e [identidad de PendingIntent](https://developer.android.com/reference/android/app/PendingIntent). Revisar restricciones de [Android 12](https://developer.android.com/about/versions/12/behavior-changes-12), [Android 15](https://developer.android.com/about/versions/15/behavior-changes-all) y [Android 16](https://developer.android.com/about/versions/16/behavior-changes-all).
- Reutilizar [indicadores de progreso](https://developer.android.com/develop/ui/compose/components/progress) y [selectores de fecha](https://developer.android.com/develop/ui/compose/components/datepickers) de Material 3. Las relaciones y operaciones pertenecen a [Room](https://developer.android.com/reference/androidx/room/Transaction). Reservar [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) como alternativa para preferencias si llega a justificarse.
- Para el diseño futuro, considerar [transacciones de Firestore](https://firebase.google.com/docs/firestore/manage-data/transactions) y [comportamiento sin conexión](https://firebase.google.com/docs/firestore/manage-data/enable-offline). Las transacciones de cliente requieren conexión y la última escritura sobre un documento puede reemplazar cambios concurrentes.
