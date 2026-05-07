#import "@local/gama:1.0.0":*
#show: body => documento(
  "Especificación de requisitos de software",
  "CulturApp: centralización de la oferta cultural de Morelia",
  autores: (
    (
      nombre: "Luis Gerardo López Hernández",
      correo: "gamaerry@gmail.com"
    ),
  ),
  "Mayo del 2026",
  body, 
  incluir-bibliografia: false
)

// Función reutilizable para tablas de dos columnas con estilo ERS
#let tabla-ers(titulo, ..pares) = {
  figure(
    caption: titulo,
    block(width: 90%)[
      #table(
        columns: (auto, 1fr),
        stroke: 0.7pt,
        align: left,
        fill: (rgb("EAF2F5"), none),
        inset: (x: 8pt),
        ..pares.pos()
      )
    ]
  )
}

// Función para tablas de requisitos funcionales
#let tabla-rf(numero, nombre, tipo: "Requisito", fuente: "Análisis del sistema", prioridad: "Alta/Esencial", rnf: "") = {
  let tipo-checks = if tipo == "Requisito" {
    [🗹 Requisito\ ☐ Restricción]
  } else {
    [☐ Requisito\ 🗹 Restricción]
  }
  let prioridad-checks = if prioridad == "Alta/Esencial" {
    [🗹 Alta/Esencial\ ☐ Media/Deseado\ ☐ Baja/Opcional]
  } else if prioridad == "Media/Deseado" {
    [☐ Alta/Esencial\ 🗹 Media/Deseado\ ☐ Baja/Opcional]
  } else {
    [☐ Alta/Esencial\ ☐ Media/Deseado\ 🗹 Baja/Opcional]
  }
  tabla-ers(
    [RF #numero],
    [Número de requisito], [RF #numero],
    [Nombre de requisito], [#nombre],
    [Tipo], tipo-checks,
    [Fuente del requisito], [#fuente],
    [Prioridad del requisito], prioridad-checks,
    [RNF asociados], [#rnf],
  )
}

= 1. Introducción

El presente documento constituye la Especificación de Requisitos de Software (ERS) para el proyecto CulturApp, una aplicación móvil de siete módulos (Principal, Mapa, Configuración, Evento, Gestor, Registro de usuario y Registro de evento) que permite a la comunidad artística, gestores culturales y público en general de la ciudad de Morelia publicar y consultar eventos artísticos. Esta especificación sigue los lineamientos del estándar IEEE 830-1998.

== 1.1 Propósito

El propósito de este documento es definir de manera clara y completa los requisitos funcionales y no funcionales del sistema CulturApp. Sirve como referencia técnica para el desarrollo, pruebas y mantenimiento de la aplicación.

Este documento está dirigido a:
- El desarrollador principal del proyecto.
- Jurado y autoridades que supervisan o evalúan el proyecto.
- Futuros colaboradores que deseen contribuir al mantenimiento o extensión del sistema.

== 1.2 Alcance

- *Nombre del producto:* CulturApp.
- *Descripción:* Aplicación móvil con Kotlin Multiplatform (Android y iOS) que presenta una plataforma de intercambio cultural mediante la publicación y consulta de los distintos eventos artísticos y culturales de la ciudad de Morelia y alrededores. Permite a los usuarios explorar eventos, consultar sus horarios y ubicaciones, búsqueda de toda la oferta cultural y artística disponible mediante palabras clave, etiquetas y categorías, guardado y compartido de tales eventos mediante enlaces directos (Android App Links).
- *Entorno afectado:* El sistema está previsto para su uso dentro de la capital michoacana, pero se prevé un sistema más amplio donde las distintas ciudades y pueblos de gran actividad y auge cultural puedan compartir y consultar sus propios eventos.

== 1.3 Personal involucrado

#tabla-ers(
  [Personal 1],
  [Nombre], [Luis Gerardo López Hernández],
  [Rol], [Desarrollador principal],
  [Categoría profesional], [Estudiante de Ingeniería en Sistemas Computacionales],
  [Responsabilidades], [Diseño, desarrollo, pruebas y mantenimiento del sistema completo],
  [Información de contacto], [gamaerry\@gmail.com],
)

== 1.4 Definiciones, acrónimos y abreviaturas

- *Eventos:* Eventos (presentaciones, cursos, talleres o conferencias) culturales y/o artísticos en donde se desarrollen actividades creativas o académicas abiertas a todo público o a uno muy particular definido.
- *CRUD:* Término que engloba las cuatro operaciones básicas de los usuarios finales de una BD: Create (crear), Read (leer), Update (actualizar) y Delete (borrar).
- *Kotlin:* Lenguaje de programación desarrollado por JetBrains y adoptado oficialmente por Google para el desarrollo de Android. Su variante Kotlin Multiplatform permite compartir lógica de negocio entre Android e iOS.
- *MVC:* Model-View-Controller. Patrón arquitectónico de software que separa la lógica de negocio (Model), la presentación (View) y el control del flujo de datos (Controller). CulturApp adopta este patrón como base de su arquitectura.
- *BD:* Base de datos. Sistema de almacenamiento estructurado para la persistencia de datos.
- *Android App Links:* Mecanismo nativo de Android que permite asociar URLs HTTPS con una aplicación instalada, de modo que al abrir un enlace se lanza directamente la app en la pantalla correspondiente en lugar del navegador.
- *Protocolo mailto\::* Esquema de URL que permite abrir el cliente de correo electrónico del usuario con campos pre-llenados (destinatario, asunto, cuerpo).
- *Responsive:* Diseño adaptable que ajusta la disposición de los elementos de la interfaz según el tamaño de pantalla del dispositivo.
- *Servidor:* Computadora o programa que provee servicios, recursos o datos a otras computadoras (clientes) a través de una red.
- *Toggle:* Interruptor o control de alternancia que permite activar o desactivar una opción con un solo clic o toque.
- *Chip button:* Botón estándar para la visualización de etiquetas y/o categorías en desarrollo de interfaz de usuario.
- *Carrusel:* Componente de interfaz que muestra una colección de imágenes de forma horizontal, permitiendo deslizarse entre ellas. Máximo 6 fotografías por evento.
- *Date picker:* Selector de fechas estándar en desarrollo de interfaces de usuario.
- *Bottom sheet:* Panel informativo que emerge desde la parte inferior de la pantalla y muestra la información del elemento seleccionado. Puede estar colapsado (mostrando solo un resumen) o expandido (mostrando el detalle completo).
- *Lazy components:* Componentes de lista de Jetpack Compose que optimizan el uso de recursos al renderizar únicamente los elementos visibles en pantalla. Equivalentes modernos a los RecyclerView, presentan eventos en formato de "cards".
- *Firebase:* Plataforma de desarrollo de aplicaciones de Google que provee servicios en la nube para autenticación de usuarios (Firebase Auth), base de datos en tiempo real (Firestore) y almacenamiento de archivos multimedia (Firebase Storage).
- *DataStore:* API de Android Jetpack para persistencia de datos de preferencias de usuario en el dispositivo local, sucesor de SharedPreferences. Es el mecanismo utilizado en CulturApp para guardar filtros y preferencias del usuario público.
- *Usuario gestor:* Usuario que crea, modifica y elimina sus propios eventos. Este puede ser una persona o una organización/agrupación. Requiere registro y autenticación.
- *Usuario público:* Usuario que consulta los distintos eventos culturales disponibles. No requiere registro ni autenticación.
- *Usuario administrador:* Miembro del equipo de CulturApp que revisa, aprueba o rechaza los eventos enviados por los gestores antes de su publicación en la plataforma.

== 1.5 Referencias

#figure(
  caption: [Referencias del proyecto],
  block(width: 100%)[
    #table(
      columns: (auto, 1fr, auto, auto),
      stroke: 0.7pt,
      align: left,
      fill: (_, y) => if y == 0 { rgb("EAF2F5") },
      inset: (x: 8pt),
      [*Referencia*], [*Título*], [*Fecha*], [*Autor*],
      [REF-01], [#underline(text(fill: blue)[#link("https://standards.ieee.org/standard/830-1998.html")[IEEE Recommended Practice for Software Requirements Specifications]])], [1998], [IEEE],
      [REF-02], [#underline(text(fill: blue)[#link("https://cultura.morelia.gob.mx/inicio/")[Portal de la Secretaría de cultura de morelia]])], [2025], [Secretaría de cultura de Morelia],
      [REF-03], [#underline(text(fill: blue)[#link("https://firebase.google.com/docs")[Firebase Documentation]])], [2025], [Google],
      [REF-04], [#underline(text(fill: blue)[#link("https://firebase.google.com/docs/firestore")[Cloud Firestore Documentation]])], [2025], [Google],
      [REF-05], [#underline(text(fill: blue)[#link("https://firebase.google.com/docs/auth")[Firebase Authentication Documentation]])], [2025], [Google],
      [REF-06], [#underline(text(fill: blue)[#link("https://firebase.google.com/docs/storage")[Firebase Storage Documentation]])], [2025], [Google],
      [REF-07], [#underline(text(fill: blue)[#link("https://www.jetbrains.com/compose-multiplatform/")[Compose Multiplatform — JetBrains]])], [2025], [JetBrains],
      [REF-08], [#underline(text(fill: blue)[#link("https://developer.android.com/develop/ui/compose/documentation")[Jetpack Compose Documentation]])], [2025], [Google],
    )
  ]
)

== 1.6 Resumen

El resto de este documento se organiza de la siguiente manera:

- *Sección 2 - Descripción general:* presenta la perspectiva del producto, sus funcionalidades principales, las características de los usuarios, restricciones de diseño, suposiciones y la evolución previsible.
- *Sección 3 - Requisitos específicos:* detalla los requisitos de interfaces, los requisitos funcionales y los requisitos no funcionales (rendimiento, seguridad, fiabilidad, disponibilidad, mantenibilidad y portabilidad).
- *Sección 4 - Apéndices:* información complementaria.

= 2. Descripción general

== 2.1 Perspectiva del producto

CulturApp es un producto independiente que opera como una aplicación móvil autogestionada, donde los usuarios gestores se registran para realizar un CRUD de los eventos que alimentarán la plataforma. Los usuarios públicos pueden consultar eventos sin necesidad de registro; sin embargo, sus preferencias de filtrado se guardarán localmente mediante DataStore en el dispositivo.

El sistema interactúa con los siguientes entornos:
- *Gestor Firebase:* entorno del guardado y consulta de datos.
- *Entorno local del dispositivo móvil:* el dispositivo donde se ejecutará y guardarán los datos y preferencias persistentes de todos los usuarios.

== 2.2 Funcionalidad del producto

Las funcionalidades principales del sistema son:

+ *Visualización de eventos más próximos:* La página principal de la aplicación mostrará los eventos más próximos en general y, si las tiene indicadas, según sus preferencias guardadas (módulo principal). Los elementos mostrados son lazy components con título del evento, una foto de portada, una breve descripción y las categorias mostradas en formato chip button.
+ *Barra de búsqueda:* Permitirá buscar por categoría, título, descripción, costo y fecha mediante un date picker (modulo principal).
+ *Selección de Filtros:* Preferencias del usuario que podrán ser persistentes en donde se filtre la visualización de los eventos de manera personalizada por categoría, costo o duración, con persistencia mediante DataStore en el dispositivo (modulo configuración).
+ *Botón ¿Quieres publicar un evento?:* Inicio de sesión mediante las capacidades de autenticación de Google Firebase Auth; si el gestor ya está registrado accede directamente, de lo contrario inicia el flujo de registro (modulo configuración).
+ *Campos de registro post-autenticación:* Deberá pedirse al usuario gestor el nombre artístico usado para sus eventos, número(s) de celular y correo(s) de contacto, categorías de sus eventos, foto de perfil recortada a formato cuadrado, y sede física si aplica (modulo registro de usuario).
+ *Campos de registro de evento:* Deberá pedirse Título del evento, carrusel de fotografías (max 6, mín 0), gestor que lo publica, categorías, fecha de inicio, fecha de fin (si aplica), duración y descripción del evento, dirección y "Ubicar en el mapa". Nótese que los eventos no se subirán automáticamente con su solo registro, deberá pasar esta información por un equipo administrador de la plataforma CulturApp con el fin de cumplir con las normas de conducta y adecuación establecidos de los eventos publicados (modulo registro de evento).
+ *Visualización de perfil:* Muestra los datos del usuario gestor (modulo gestor) conformados por: Nombre, Foto, Descripción, Categorías, sede en un minimapa si aplica. (modulo gestor).
+ *Visualización de mapa:* Zoom (pellizco táctil) y paneo (arrastre con dedo) con límites de desplazamiento. Mediante íconos con los colores de la plataforma indicando las ubicaciones de los distintos eventos (modulo mapa).
+ *Selección de evento:* Al hacer clic en un ícono en el mapa, se muestra el panel informativo como un bottom sheet con la información detallada del evento y se centra la vista automáticamente, deslizable hacia arriba para ver la información completa y botón "Ver detalle" que abre su Visualización de evento (modulo mapa).
+ *Visualización de evento:* Pantalla completa del detalle del evento con la información proporcionada por el gestor: título, carrusel de fotografías (máx. 6, mín. 0), perfil del gestor que lo publica, categorías, fecha de inicio, fecha de fin (si aplica), duración, descripción y botón "Ver en el mapa" que abre su selección en el módulo mapa (modulo evento).
+ *Botón Compartir:* Generación de enlaces que permiten compartir el evento vía Messenger, correo electrónico o WhatsApp, redirigiendo a la Visualización del evento (modulo evento y modulo mapa).
+ *Enlace directo:* Al abrir la aplicación con un Android App Link, se selecciona y muestra automáticamente la Visualización del evento correspondiente (modulo evento).

== 2.3 Características de los usuarios

Se identifican tres tipos de usuarios:

#tabla-ers(
  [Usuario tipo 1],
  [Tipo de usuario], [Usuario público],
  [Formación], [Cualquiera],
  [Habilidades], [Uso básico de internet y dispositivos móviles],
  [Actividades], [Localizar y filtrar eventos culturales, consultar horarios y buscar actividades],
)

#tabla-ers(
  [Usuario tipo 2],
  [Tipo de usuario], [Usuario gestor],
  [Formación], [Cualquiera],
  [Habilidades], [Gestión básica cultural y redes sociales],
  [Actividades], [Crear, modificar y eliminar eventos y actividades culturales],
)

#tabla-ers(
  [Usuario tipo 3],
  [Tipo de usuario], [Usuario administrador],
  [Formación], [Miembro del equipo CulturApp],
  [Habilidades], [Moderación de contenido y criterio cultural],
  [Actividades], [Revisar, aprobar o rechazar los eventos enviados por los gestores antes de su publicación],
)

== 2.4 Restricciones

- *Lenguaje de desarrollo:* Kotlin Multiplatform (KMP).
- *Arquitectura:* El sistema adopta el patrón MVC para separar la lógica de negocio de la presentación. La capa Model se comunica con Firebase; la capa View se construye con Jetpack Compose; la capa Controller gestiona el flujo de datos entre ambas.
- *Gestión de BD:* Se utilizan los servicios Firebase Auth (autenticación), Firestore (base de datos) y Firebase Storage (archivos multimedia). La conexión a internet es obligatoria para cargar y publicar eventos.
- *Persistencia local:* Las preferencias y filtros del usuario público se almacenan en el dispositivo mediante DataStore.
- *Compatibilidad:* Inicialmente será ejecutado en dispositivos Android, sin embargo la elección de Kotlin Multiplatform permite la expansión del sistema a iOS.
- *Información personal de usuarios públicos:* No se requerirá registro ni información personal de los usuarios públicos, ni siquiera geolocalización; las ubicaciones en el mapa son indicadas manualmente por el usuario gestor al registrar el evento.

== 2.5 Suposiciones y dependencias

- Se asume que los dispositivos móviles cuentan con Android 5.0 (API 21) o superior, ya que versiones anteriores no son compatibles con Kotlin Multiplatform ni con Jetpack Compose. En 2026, los dispositivos con Android 4.4 o inferior representan tan solo el 0.5% del mercado global según estadísticas de Google.
- El sistema depende de los servicios en la nube de Firebase (Firestore, Auth y Storage). Una interrupción en dichos servicios impediría la carga y publicación de eventos, aunque las preferencias guardadas localmente seguirán disponibles.
- Para la gestión interna de la plataforma se supone un equipo administrador de mínimo una persona encargada de revisar el flujo de nuevos eventos y cambios realizados por los usuarios gestores.

== 2.6 Evolución previsible del sistema

- Expandir el sistema a otras ciudades y pueblos de gran actividad y auge cultural, puedan compartir y consultar sus propios eventos.

- Implementar un botón de traducción para la accesibilidad del público extranjero.

- Implementación de un modo oscuro para mejorar la accesibilidad visual.

- Versión web de la plataforma que comparte tanto la identidad visual como las funciones que realiza.

- Permitir a los usuarios públicos guardar sus eventos favoritos tal y como lo encontraron, siendo esta la única manera de guardar eventos pasados ya no disponibles en la plataforma.

= 3. Requisitos específicos

== 3.1 Requisitos comunes de las interfaces

=== 3.1.1 Interfaces de usuario

- La identidad visual de la plataforma se construye sobre tres colores base y sus derivados.
- *Barra de navegación fija:* Barra de navegación inferior fija para navegar entre el módulo mapa (izquierda), módulo principal/inicio (centro) y módulo configuración/perfil (derecha).
- *Área del mapa:* Ocupa toda la pantalla disponible. Muestra todos los eventos más próximos y según el filtro aplicado. Soporta zoom y paneo.
- *Área de eventos:* Muestra los lazy components resultado de los filtros definidos por el usuario.
- *Panel informativo:*
  - En móvil: bottom sheet arrastrable desde la parte inferior, con altura colapsada de 130px.
  - En futura versión web: panel lateral izquierdo de 380px de ancho.
- *Paleta de colores:*
  - Primario: `#4A001F` (vino oscuro — fondos principales, encabezados, botones de acción).
  - Acento: `#6D807F` (gris pizarra — elementos secundarios, bordes, texto auxiliar).
  - Selección: `#8B3456` (vino medio — derivado del primario, usado en estados activos y seleccionados).
- *Modales:* Ventanas emergentes centradas para las acciones que no requieren el desarrollo de un módulo completo.

=== 3.1.2 Interfaces de hardware

El sistema corre en cualquier dispositivo Android con versión 5.0 (API 21) o superior.

=== 3.1.3 Interfaces de software

El producto integra las siguientes bibliotecas y servicios de software:

- *Jetpack Compose Multiplatform:* Framework de UI declarativa de JetBrains para construir interfaces nativas en Android e iOS desde una base de código compartida.
- *Firebase Auth:* Servicio de autenticación de Google utilizado para el registro e inicio de sesión de los usuarios gestores mediante cuenta de Google.
- *Firebase Firestore:* Base de datos documental en la nube utilizada para almacenar y consultar la información de eventos y perfiles de gestores.
- *Firebase Storage:* Servicio de almacenamiento de archivos de Google utilizado para guardar las fotografías de eventos y perfiles de gestores.
- *Kotlin Coroutines:* Biblioteca oficial de Kotlin para el manejo de operaciones asíncronas, utilizada en todas las llamadas a Firebase y operaciones de red.
- *Coil:* Biblioteca de carga y caché de imágenes asíncrona para Compose, utilizada para mostrar fotografías de eventos y perfiles.
- *DataStore:* API de Android Jetpack para la persistencia local de preferencias del usuario público (filtros y configuración).

=== 3.1.4 Interfaces de comunicación

El sistema se comunica con los servicios en la nube de Firebase para todas las operaciones de datos. Se requiere conexión a internet activa para cargar y publicar eventos. Las interacciones de red son:

- *Autenticación:* Comunicación con Firebase Auth para el registro e inicio de sesión de usuarios gestores mediante OAuth 2.0 con cuenta de Google.
- *Consulta de eventos:* Llamadas a Firestore para obtener la lista de eventos aprobados, incluyendo sus metadatos (título, fechas, categorías, descripción, ubicación).
- *Carga de imágenes:* Descarga de fotografías de eventos y perfiles desde Firebase Storage, con caché local gestionada por Coil para minimizar solicitudes repetidas.
- *Publicación de eventos:* Escritura en Firestore y subida de imágenes a Firebase Storage al registrar o modificar un evento (solo usuarios gestores autenticados).
- *Preferencias locales:* Las preferencias del usuario público se leen y escriben exclusivamente en el dispositivo mediante DataStore, sin tráfico de red.

== 3.2 Requisitos funcionales

=== 3.2.1 RF1: Listado de eventos próximos

#tabla-rf("1", "Listado de eventos próximos", rnf: "Rendimiento, Fiabilidad")

Al iniciar el módulo principal, el sistema debe:
+ Consultar la colección `eventos` de Firestore y recuperar únicamente los documentos con campo `estado == "aprobado"`, ordenados por `fecha_inicio` de forma ascendente.
+ Excluir del resultado los eventos cuya `fecha_fin` (o `fecha_inicio`, si no tiene fin) sea anterior a la fecha y hora actuales del dispositivo.
+ Si el usuario tiene filtros guardados en DataStore (clave `filtros_usuario`), aplicarlos sobre el resultado antes de renderizar.
+ Renderizar cada evento como un lazy component (card vertical) que muestre: foto de portada cargada con Coil, título, descripción breve truncada a 120 caracteres, fecha de inicio formateada y categorías como chip buttons con color acento `#6D807F`.
+ Si no hay eventos que cumplan los criterios, mostrar un estado vacío con mensaje informativo (p. ej. "No hay eventos próximos disponibles").

=== 3.2.2 RF2: Búsqueda de eventos

#tabla-rf("2", "Búsqueda de eventos", rnf: "Rendimiento, Fiabilidad")

La barra de búsqueda del módulo principal debe:
+ Filtrar en tiempo real sobre el conjunto de eventos ya cargado en memoria (sin realizar nuevas llamadas a Firestore por cada pulsación).
+ Evaluar cada término escrito contra los campos: `titulo`, `descripcion` y `categorias` del evento.
+ Ofrecer filtro por rango de costo mediante un selector con tres opciones: "Gratuito", "De pago" y "Todos".
+ Ofrecer filtro por fecha mediante un date picker nativo de Jetpack Compose que permita seleccionar una fecha concreta o un rango inicio–fin.
+ Actualizar el listado de lazy components en menos de 150 ms tras cada interacción del usuario.
+ Al limpiar la búsqueda, restaurar el listado al estado inicial con los filtros persistentes activos (RF3), si los hay.
+ Mostrar un estado vacío con mensaje explicativo si la búsqueda no produce resultados.

=== 3.2.3 RF3: Filtros persistentes del usuario público

#tabla-rf("3", "Filtros persistentes del usuario público", rnf: "Fiabilidad, Rendimiento")

El módulo de configuración debe exponer un panel de filtros que:
+ Permita selección múltiple de categorías del catálogo (colección `categorias` de Firestore).
+ Permita seleccionar el tipo de costo: "Gratuito", "De pago" o "Todos" (valor predeterminado).
+ Permita seleccionar un rango de duración estimada: "Menos de 1 hora", "1–3 horas", "Más de 3 horas" o "Cualquiera" (valor predeterminado).
+ Al confirmar, serializar las selecciones y guardarlas en DataStore bajo la clave `filtros_usuario`.
+ Al iniciar la aplicación, leer DataStore antes de la primera consulta a Firestore y aplicar los filtros almacenados tanto al listado (RF1) como al mapa (RF9) de forma transparente.
+ Proveer un botón "Limpiar filtros" que elimine la entrada `filtros_usuario` de DataStore y restaure todos los selectores a sus valores predeterminados.

=== 3.2.4 RF4: Autenticación del usuario gestor

#tabla-rf("4", "Autenticación del usuario gestor", rnf: "Seguridad, Fiabilidad")

El flujo de autenticación se inicia al tocar el botón "¿Quieres publicar un evento?" y debe:
+ Invocar el flujo de Google Sign-In provisto por Firebase Auth mediante el SDK oficial. No se implementa autenticación por correo/contraseña.
+ Si la autenticación es exitosa, consultar la colección `gestores` de Firestore usando el UID del usuario como clave de documento:
  - Si el documento existe, navegar directamente al módulo gestor (RF7 y RF8).
  - Si el documento no existe, navegar al módulo de registro post-autenticación (RF5).
+ Si el usuario cancela el flujo o ocurre un error, mostrar un SnackBar con mensaje descriptivo y permanecer en el módulo de configuración.
+ La sesión autenticada persiste entre reinicios de la app mediante el token de Firebase Auth. El cierre de sesión explícito está disponible en el módulo de configuración y elimina el token almacenado.

=== 3.2.5 RF5: Registro de perfil del gestor

#tabla-rf("5", "Registro de perfil del gestor", rnf: "Seguridad, Fiabilidad")

El formulario de registro post-autenticación debe solicitar y validar en el cliente los siguientes campos antes de escribir en Firestore:

- *Nombre artístico* (obligatorio): cadena de texto, máximo 60 caracteres.
- *Teléfonos de contacto* (mínimo uno obligatorio): lista dinámica de campos con validación de formato telefónico mexicano (`+52XXXXXXXXXX` o `10 dígitos`).
- *Correos de contacto* (mínimo uno obligatorio): lista dinámica de campos con validación de formato e-mail estandar.
- *Categorías* (mínimo una obligatoria): selección múltiple del catálogo recuperado de la colección `categorias` de Firestore, presentadas como chip buttons.
- *Foto de perfil* (obligatoria): seleccionada desde la galería del dispositivo, recortada a proporción 1:1 con un editor de recorte antes de subirse a Firebase Storage en la ruta `perfiles/{uid}.jpg`.
- *Sede física* (opcional): nombre y dirección de texto libre.

Al completar el registro, escribir el documento `gestores/{uid}` en Firestore con todos los campos y navegar al módulo gestor.

=== 3.2.6 RF6: Registro de evento

#tabla-rf("6", "Registro de evento", rnf: "Seguridad, Fiabilidad")

El formulario de registro de evento debe solicitar y validar en el cliente los siguientes campos antes de escribir en Firestore:

- *Título* (obligatorio): cadena de texto, máximo 80 caracteres.
- *Fotografías* (0 a 6): el gestor selecciona imágenes desde la galería del dispositivo; cada imagen se comprime a calidad JPEG 85% y se sube a Firebase Storage en la ruta `eventos/{id_evento}/{n}.jpg`. Se permite reordenar y eliminar fotos antes de confirmar.
- *Gestor publicador*: asignado automáticamente al UID del gestor autenticado; no es editable.
- *Categorías* (mínimo una obligatoria): selección múltiple del catálogo.
- *Fecha de inicio* (obligatoria): date picker nativo; no puede ser anterior a la fecha actual.
- *Fecha de fin* (opcional): date picker; no puede ser anterior a la fecha de inicio.
- *Duración estimada* (obligatoria): selector de horas y minutos.
- *Descripción* (obligatoria): área de texto, máximo 500 caracteres.
- *Dirección* (obligatoria): campo de texto libre.
- *Ubicación en el mapa* (obligatoria): el gestor posiciona un pin en un mapa interactivo; las coordenadas resultantes se almacenan como `GeoPoint` en Firestore.

Al confirmar, crear el documento en la colección `eventos` con campo `estado = "pendiente"`. El evento no se publica automáticamente; queda en cola de moderación. Se muestra al gestor un diálogo de confirmación informando que el evento está en revisión.

=== 3.2.7 RF7: Gestión de eventos propios del gestor

#tabla-rf("7", "Gestión de eventos propios del gestor", rnf: "Seguridad, Fiabilidad")

El módulo gestor debe mostrar un listado de todos los documentos en la colección `eventos` cuyo campo `uid_gestor` coincida con el UID autenticado. Para cada evento se muestra su título, fecha de inicio y estado actual. Las operaciones disponibles son:

- *Editar:* Abre el formulario del RF6 pre-poblado con los datos del evento. Al guardar cambios en campos de contenido (título, descripción, imágenes, categorías, fechas, ubicación), el campo `estado` vuelve a `"pendiente"` para una nueva revisión.
- *Eliminar:* Presenta un diálogo de confirmación; al aceptar, elimina el documento de Firestore y todos los archivos de Firebase Storage asociados al evento (`eventos/{id_evento}/`). La operación es irreversible.
- *Ver motivo de rechazo:* Si el estado es `"rechazado"`, muestra un modal con el campo `motivo_rechazo` escrito por el administrador.

=== 3.2.8 RF8: Visualización de perfil del gestor

#tabla-rf("8", "Visualización de perfil del gestor", rnf: "Rendimiento")

La pantalla de perfil del gestor debe mostrar:
+ Foto de perfil cuadrada cargada desde Firebase Storage mediante Coil, con placeholder del color primario `#4A001F` mientras carga.
+ Nombre artístico.
+ Categorías en formato chip button con color acento `#6D807F`.
+ Teléfonos de contacto como elementos tappables que invocan el intent `tel:` del sistema.
+ Correos de contacto como elementos tappables que invocan el intent `mailto:` del sistema.
+ Sede en un mapa estático no interactivo si fue registrada.

Este perfil es visible también para los usuarios públicos al acceder desde la Visualización del evento (RF11). El gestor autenticado dispone de un botón "Editar perfil" que pre-popula los campos del formulario del RF5 con sus datos actuales; los cambios se sincronizan en Firestore al confirmar.

=== 3.2.9 RF9: Visualización del mapa de eventos

#tabla-rf("9", "Visualización del mapa de eventos", rnf: "Rendimiento, Portabilidad")

El módulo mapa debe:
+ Mostrar un mapa interactivo centrado inicialmente en las coordenadas de Morelia, Michoacán (19.7028° N, 101.1924° O), con nivel de zoom predeterminado de 13.
+ Representar cada evento aprobado mediante un marcador posicionado en su `GeoPoint` almacenado en Firestore. El ícono del marcador usa el color primario `#4A001F`.
+ Aplicar los filtros persistentes del usuario (RF3) sobre los marcadores visibles: los eventos que no cumplan los filtros no se renderizan en el mapa.
+ Responder a gestos de zoom por pellizco táctil (dos dedos) y paneo por deslizamiento de un dedo.
+ No solicitar, usar ni mostrar la geolocalización del dispositivo del usuario.

=== 3.2.10 RF10: Selección de evento en el mapa

#tabla-rf("10", "Selección de evento en el mapa", rnf: "Rendimiento, Portabilidad")

Al tocar un marcador en el módulo mapa, el sistema debe:
+ Centrar la vista del mapa sobre el marcador con una animación de transición de 400 ms.
+ Desplegar un bottom sheet desde la parte inferior con el resumen del evento: foto de portada, título, fecha de inicio formateada y categorías como chip buttons.
+ El bottom sheet inicia en estado colapsado con 130 dp visibles. El usuario puede arrastrarlo hacia arriba para ver el resumen completo, o tocarlo para expandirlo.
+ Mostrar un botón "Ver detalle" que navega a la Visualización completa del evento (RF11).
+ Cerrar el bottom sheet al presionar el botón de retroceso del sistema, al tocar fuera del panel, o al arrastrarlo hacia abajo más del 50% de su altura colapsada.

=== 3.2.11 RF11: Visualización completa del evento

#tabla-rf("11", "Visualización completa del evento", rnf: "Rendimiento, Fiabilidad")

La pantalla de detalle del evento debe presentar, en el siguiente orden:
+ Carrusel de fotografías deslizable horizontalmente. Si el evento no tiene fotos, mostrar un placeholder con el color primario `#4A001F` y el título superpuesto.
+ Título del evento.
+ Fila con la foto miniatura del gestor y su nombre artístico; al tocarlos, navega al perfil del gestor (RF8).
+ Categorías en formato chip button.
+ Fecha de inicio y, si aplica, fecha de fin, ambas formateadas en español.
+ Duración estimada.
+ Descripción completa con scroll vertical.
+ Dirección textual del evento.
+ Botón "Ver en el mapa" que navega al módulo mapa y despliega el bottom sheet de este evento (RF10).
+ Botón "Compartir" que ejecuta el flujo del RF12.

=== 3.2.12 RF12: Compartir evento

#tabla-rf("12", "Compartir evento", rnf: "Portabilidad")

El botón "Compartir" disponible en el RF11 y en el bottom sheet del RF10 debe:
+ Construir un Android App Link con el formato `https://v0-culturapp-android-app-links-f098u04t3.vercel.app/evento/{id}`, donde `{id}` es el identificador del documento en Firestore.
+ Invocar el intent nativo de Android `ACTION_SEND` con el enlace como texto plano, presentando el selector estándar del sistema operativo con todas las apps disponibles (WhatsApp, Messenger, correo, etc.). CulturApp no filtra ni restringe las opciones del selector.
+ En dispositivos sin CulturApp instalada, el enlace se abre en el navegador mostrando la información básica del evento desde la capa web asociada al dominio del App Link.

=== 3.2.13 RF13: Enlace directo a evento (Android App Link)

#tabla-rf("13", "Enlace directo a evento (Android App Link)", rnf: "Fiabilidad, Rendimiento")

Al lanzar la aplicación mediante un Android App Link, el sistema debe:
+ Extraer el identificador del evento del segmento de ruta de la URL (`/evento/{id}`).
+ Consultar Firestore para recuperar el documento `eventos/{id}`.
+ Si el documento existe y su campo `estado == "aprobado"`, navegar directamente a la Visualización completa del evento (RF11), omitiendo la pantalla inicial.
+ Si el ID no existe en Firestore, el evento está en estado distinto de `"aprobado"`, o la consulta falla por falta de conexión, navegar al módulo principal mostrando un SnackBar con mensaje informativo no técnico.
+ El flujo completo, desde el lanzamiento de la app hasta la pantalla del evento, debe completarse en menos de 3 segundos en conexión 4G.

== 3.3 Requisitos no funcionales

=== 3.3.1 Requisitos de rendimiento

- El listado inicial de eventos (RF1) debe estar visible y desplazable en menos de 3 segundos desde el inicio de la app, medido en una conexión 4G de al menos 10 Mbps.
- Los resultados de búsqueda (RF2) y la actualización de filtros (RF3) deben reflejarse en el listado en menos de 150 ms por interacción.
- El desplazamiento de los lazy components del listado debe mantenerse a 60 fps sin caídas perceptibles.
- Las imágenes ya descargadas por Coil deben servirse desde caché local con un tiempo de recarga inferior a 50 ms.
- Las animaciones de transición entre módulos y la expansión del bottom sheet (RF10) no deben superar los 400 ms de duración.
- El flujo completo de un Android App Link (RF13) debe resolverse en menos de 3 segundos en conexión 4G.

=== 3.3.2 Requisitos de seguridad

- Toda comunicación con Firebase se realiza sobre HTTPS/TLS. No se permiten conexiones HTTP en ningún caso.
- Las reglas de seguridad de Firestore deben garantizar que solo los usuarios autenticados con un documento en la colección `gestores` puedan escribir en `eventos` y `gestores`. Los usuarios no autenticados tienen permiso de lectura exclusivamente sobre eventos con `estado == "aprobado"`.
- Las reglas de Firebase Storage deben impedir que un gestor lea o sobreescriba archivos cuya ruta pertenezca al UID de otro gestor.
- Todos los campos de los formularios de RF5 y RF6 son validados en el cliente antes de enviar a Firestore, rechazando cadenas vacías, formatos inválidos y valores fuera de límites.
- No se almacena ni transmite información personal de los usuarios públicos en ningún sistema, local ni remoto.
- Los Android App Links se configuran con verificación de dominio mediante el archivo `assetlinks.json` alojado en el dominio de la aplicación, previniendo que otras apps intercepten los enlaces.

=== 3.3.3 Requisitos de fiabilidad

- Las preferencias y filtros del usuario público, guardados mediante DataStore, deben estar disponibles sin conexión a internet en todo momento.
- Si la consulta a Firestore falla por ausencia de red, el módulo principal muestra el último listado cacheado por el SDK de Firestore (caché offline habilitada). En ausencia de caché, muestra un estado de error sin crashear la aplicación.
- Si una imagen no se puede descargar desde Firebase Storage, Coil muestra un placeholder con el color acento `#6D807F` sin bloquear la carga del resto del contenido.
- La sesión del gestor persiste entre reinicios de la app hasta que el usuario cierre sesión explícitamente o Firebase Auth revoque el token.
- Si el Android App Link (RF13) contiene un ID de evento inválido, la app navega al módulo principal sin exponer mensajes de error técnicos al usuario.

=== 3.3.4 Requisitos de disponibilidad

- La disponibilidad del sistema de datos depende del SLA de Firebase: Google garantiza un 99.95% de uptime para Firestore y Firebase Auth.
- Las preferencias locales del usuario público están disponibles el 100% del tiempo al almacenarse en el dispositivo mediante DataStore.
- La consulta y publicación de eventos requieren conexión activa a internet. La aplicación informa al usuario de forma no intrusiva (SnackBar) cuando detecta ausencia de red, sin bloquear las funciones que no lo requieren.

=== 3.3.5 Requisitos de mantenibilidad

- *Arquitectura:* El código fuente se organiza en los paquetes `model` (entidades y repositorios de Firestore), `view` (composables de Jetpack Compose) y `controller` (ViewModels con lógica de negocio), siguiendo el patrón MVC declarado en §2.4.
- *Idioma:* Nombres de variables, funciones, clases y comentarios del código fuente deben escribirse en español para facilitar el mantenimiento por el equipo local.
- *Catálogo de categorías:* Se gestiona como colección `categorias` en Firestore, permitiendo añadir, modificar o eliminar categorías sin necesidad de actualizar ni redistribuir la app.
- *Moderación:* El flujo de revisión de eventos (pendiente → aprobado/rechazado) se ejecuta desde Firebase Console o una herramienta interna de administración. Las normas de conducta y criterios de publicación se documentan en el archivo `NORMAS.md` del repositorio y se revisan al inicio de cada ciclo.
- *Dependencias:* Las versiones de todas las bibliotecas se declaran en el catálogo de versiones `libs.versions.toml` de Gradle para garantizar versiones consistentes y facilitar actualizaciones controladas.

=== 3.3.6 Requisitos de portabilidad

- La aplicación es compatible con Android 5.0 (API 21) o superior, cubriendo más del 99.5% del mercado Android en 2026.
- La lógica de negocio (paquetes `model` y `controller`) es 100% compartida entre Android e iOS mediante Kotlin Multiplatform. La capa `view` se construye con Compose Multiplatform, minimizando el código específico por plataforma.
- La interfaz se diseña en unidades `dp` y `sp`, garantizando la correcta visualización en dispositivos con pantallas de entre 4" y 7" y distintas densidades de píxeles.
- No se utilizan APIs exclusivas de fabricantes de dispositivos; solo APIs estándar del SDK de Android y del runtime de Kotlin.
- La expansión futura a iOS (sección 2.6) requerirá únicamente la configuración del SDK de Firebase para iOS y la sustitución de Android App Links por Apple Universal Links, sin modificaciones en la lógica de negocio.

== 3.4 Otros requisitos

=== 3.4.1 Requisitos culturales

- Toda la interfaz debe estar en español, incluyendo textos de botones, etiquetas, mensajes de error, placeholders y atributos `contentDescription` de accesibilidad.
- La paleta de colores `#4A001F` (primario), `#6D807F` (acento) y `#8B3456` (selección) debe emplearse de forma consistente en todos los módulos como identidad visual de CulturApp.
- El modal "Acerca de", accesible desde el módulo de configuración, debe exponer la misión y visión del proyecto y los datos de contacto del equipo.
- El contenido de los eventos publicados debe adherirse a las normas culturales de CulturApp, que excluyen contenido ofensivo, discriminatorio o ajeno al ámbito artístico y cultural. El cumplimiento es responsabilidad del flujo de moderación administrado por el usuario administrador.

=== 3.4.2 Requisitos de accesibilidad

- Todos los elementos interactivos (botones, chip buttons, marcadores del mapa, cards de eventos) deben incluir un atributo `contentDescription` descriptivo para el lector de pantalla TalkBack de Android.
- El contraste entre texto y fondo debe ser de al menos 4.5:1 conforme al estándar WCAG 2.1 nivel AA. Verificar especialmente texto blanco sobre el color primario `#4A001F` y texto sobre el acento `#6D807F`.
- El tamaño mínimo de todas las áreas táctiles debe ser de 48 × 48 dp, conforme a las guías de Material Design.
- Los tamaños de texto deben especificarse en unidades `sp` para respetar el escalado de fuente configurado por el usuario en el sistema operativo Android.
- El bottom sheet (RF10) debe cerrarse también mediante el botón de retroceso del sistema (gesto de navegación o botón físico), sin depender exclusivamente del gesto táctil de arrastre.

= 4. Apéndices

== 4.1 Capturas de pantalla
#figure(
  image("pagina principal.png", width: 53%),
  caption: [Módulo principal de CulturApp con el listado inicial de eventos próximos y la barra de navegación inferior.]
)

#figure(
  image("mapa de eventos.png", width: 55%),
  caption: [Módulo mapa con la distribución geográfica de los eventos culturales mediante marcadores interactivos.]
)

#figure(
  image("informacion del evento particular en el mapa.png", width: 55%),
  caption: [Bottom sheet del módulo mapa al seleccionar un evento, mostrando su información resumida y acciones disponibles.]
)

#figure(
  image("filtrado de eventos y configuracion del usuario.png", width: 55%),
  caption: [Módulo de configuración con filtros persistentes de eventos y opciones de personalización del usuario.]
)

#figure(
  image("gestion de eventos.png", width: 55%),
  caption: [Módulo de gestión de eventos del usuario gestor, con acceso a registro, edición y eliminación de publicaciones.]
)

#figure(
  image("perfil del gestor o autor.png", width: 55%),
  caption: [Pantalla de perfil del gestor o autor del evento, con datos de contacto, categorías y presentación pública.]
)

#figure(
  image("modulo_perfil.png", width: 55%),
  caption: [Módulo de perfil del usuario gestor con la información general de su cuenta dentro de la plataforma.]
)
