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

El presente documento constituye la Especificación de Requisitos de Software (ERS) para el proyecto CulturApp, una aplicación móvil de \<n> módulos que permite a la comunidad artística, gestores culturales y público en general de la ciudad de Morelia publicar, consultar evetos artísticos. Esta especificación sigue los lineamientos del estándar IEEE 830-1998.

== 1.1 Propósito

El propósito de este documento es definir de manera clara y completa los requisitos funcionales y no funcionales del sistema CulturApp. Sirve como referencia técnica para el desarrollo, pruebas y mantenimiento de la aplicación.

Este documento está dirigido a:
- El desarrollador principal del proyecto.
- Jurado y autoridades que supervisan o evalúan el proyecto.
- Futuros colaboradores que deseen contribuir al mantenimiento o extensión del sistema.

== 1.2 Alcance

- *Nombre del producto:* CulturApp.
- *Descripción:* Aplicación móvil con Kotlin multiplatform (Android y iOS) que presenta una plataforma de intercambio cultural mediante la publicación y consulta de los distintos eventos artísticos y culturales de la ciudad de Morelia y al rededores. Permite a los usuarios explorar eventos, consultar sus horarios y ubicaciones, busqueda de toda la oferta cultural y artística disponible mediante palabras claves, etiquetas y categorías, guardado y compartido de tales eventos mediante enlaces directos (Android Native Link).
- *Entorno afectado:* El sistema está previsto para su uso dentro de la capital michacána, pero se preveé un sistema más amplio donde las distintas ciudades y pueblos de gran actividad y auge cultural, puedan compartir y consultar sus propios eventos.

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

- *Eventos:* Eventos (presentaciones, cursos, talleres o conferencias) culturales y/o artíticos en donde se desarrollen actividades creativas o académicas abiertas a todo público o a uno muy particular definido.
- *CRUD:* Término que engloba las cuatro operaciones básicas de los usuarios finales de una BD, Create (crear), Read (leer), Update (actualizar) y Delete (borrar).
- *Kotlin:* Lenguaje de programación de Google que permite un desarrollo móvil multiplataforma.
- *BD:* Base de datos. Sistema de almacenamiento estructurado para la persistencia de datos.
- *Protocolo mailto\::* Esquema de URL que permite abrir el cliente de correo electrónico del usuario con campos pre-llenados (destinatario, asunto, cuerpo).
- *Responsive:* Diseño adaptable que ajusta la disposición de los elementos de la interfaz según el tamaño de pantalla del dispositivo.
- *Servidor:* Computadora o programa que provee servicios, recursos o datos a otras computadoras (clientes) a través de una red.
- *Toggle:* Interruptor o control de alternancia que permite activar o desactivar una opción con un solo clic o toque.
- *Chip button:* Botón estandar para la visualización de etiquetas y/o categorías en desarrollo de interfaz de usuario.
- *Date picker:* Selector de fechas estandar en desarrollo de interfaces de usuario.
- *Button sheet:* Panel informativo desde la parte inferior que muestra la información del elemento seleccionado.
- *Lazy components:* Son el sucesor directo de los Recycler view que permiten mostrar elementos repetitivos en formato estandar optimizando los recursos al mostrar tales elementos en forma de "posts" o "cards".
- *Firebase:* Framework utilizado para la gestión de los datos y la autenticación al sistema.
- *Usuario gestor:* Usuario que crea, modifica y elimina sus propios eventos. Este puede ser una persona o una organización/agrupación.
- *Usuario público:* Usuario que consulta los distintos eventos culturales disponibles.
- *Localstorage:* Protocolo de los dispositivos móviles para el almacenado de información local persistente.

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

CulturApp actualmente es un producto independiente que opera como una aplicación móvil autogestionado, donde los usuarios se registran únicamente para un CRUD de los eventos que alimentarán la plataforma, mientras que para la consulta y consumo de tales eventos los usuarios no deberán registrarse; sin embargo, sí se guardarán sus preferencias mediante la persistencia de datos mediante la API móvil usada.

El sistema interactúa con los siguientes entornos:
- *Gestor Firebase:* entorno del guardado y consulta de datos.
- *Entorno local del dispositivo móvil:* el dispositivo donde se ejecutará y guardarán los datos y preferencias persistentes de todos los usuarios.

== 2.2 Funcionalidad del producto

Las funcionalidades principales del sistema son:

+ *Visualización de eventos más próximos:* La página principal de la aplicación mostrará los eventos más próximos en general y, si las tiene indicadas, según sus preferencias guardadas (módulo principal). Los elementos mostrados son lazy components con título del evento, una foto de portada, una breve descripción y las categorias mostradas en formato chip button.
+ *Barra de búsqueda:* Permitirá buscar por categoría, título, descripción, costo y fecha mediante un date picker (modulo principal).
+ *Selección de Filtros:* Preferencias del usuario que podrán ser persistentes en donde se filtre la visualización de los eventos de manera personalizada por categoría, costo o duración, con persistencia en `localStorage` (modulo configuración).
+ *Botón ¿Quieres publicar un evento?:* Inicio de sesión, si es que ya se hizo el registro, que deberá ser con las capacides de autenticación de Google Firebase (modulo configuración)
+ *Campos de registro post-autenticación:* Deberá pedirse al usuario gestor el nombre usado para sus eventos (indicando que es el nombre artístico), número(s) de celular y correo(s), categorías de sus eventos, foto de perfil que será recortada a cuadrado, sede si aplica, opcional (modulo registro de usuario).
+ *Campos de registro de evento:* Deberá pedirse Título del evento, carrusel de fotografías (max 6, mín 0), gestor que lo publica, categorías, fecha de inicio, fecha de fin (si aplica), duración y descripción del evento, dirección y "Ubicar en el mapa". Nótese que los eventos no se subirán automáticamente con su solo registro, deberá pasar esta información por un equipo administrador de la plataforma CulturApp con el fin de cumplir con las normas de conducta y adecuación establecidos de los eventos publicados (modulo registro de evento).
+ *Visualización de perfil:* Muestra los datos del usuario gestor (modulo gestor) conformados por: Nombre, Foto, Descripción, Categorías, sede en un minimapa si aplica. (modulo gestor).
+ *Visualización de mapa:* Zoom (pellizco táctil) y paneo (arrastre con mouse o dedo) con límites de desplazamiento. Mediante íconos con los colores de la plataforma indicando las ubicaciones de los distintos eventos (modulo mapa).
+ *Selección de evento:* Al hacer clic en un ícono en el mapa, se muestra el panel informativo como un bottom sheet con la información detallada del evento y se centra la vista automáticamente, deslizable hacia arriba para ver la información completa y botón "Ver detalle" que abre su Visualización de evento (modulo mapa).
+ *Visualización de evento: * Pantalla completa del card del eventro con la información proporcionada por el gestor: Título del evento, carrusel de fotografías (max 6, mín 0), gestor que lo publica, categorías, fecha de inicio, fecha de fin (si aplica), duración y descripción del evento, y botón "Ver en el mapa" que abre su Seleccion de evento en el mapa (modulo evento).
+ *Botón Compartir:* Generación de enlaces que compartan en Messenger, e-mail o Whatsapp que redirijan a la Visualización del evento (modulo evento y modulo mapa en Selección de evento).
+ *Enlace directo:* Al abrir la aplicación con enlace con Android Native Links, se selecciona y muestra automáticamente la Visualización del evento correspondiente (modulo evento).
+ *MVC:* Model View Controller: arquitectura de desarrollo de software que trata de manejar las vistas de los modelos de datos mediante un componente intermedio llamado controlador.

== 2.3 Características de los usuarios

Se identifican dos tipos de usuarios:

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

== 2.4 Restricciones

- *Lenguaje de desarrollo:* Kotlin multiplatform.
- *Gestión de BD:* Usa la API de firebase así como sus mecanismos de almacenar y consultar la información almacenada.
- *Datos estáticos:* Hay persistencia local de las preferencias del usuario.
- *Compatibilidad:* Inicialmente será ejecutado en dispositivos android, sin embargo la elección de kotlin multiplataforma permite la expansión de la app en sistemas iOS.
- *Información personal:* No se requerirá información adicional personal de ninguno de los usuarios, ni si quiera geolocalización, pues las ubicaciones en el mapa serán indicadas manualmente por el usuario gestor.

== 2.5 Suposiciones y dependencias

- Se asume que los dispositivos móviles tengan una version de android 5.0 en adelante, ya que versiones anteriores no son compatibles. En 2026 los dispositivos con Android 4.4 o inferior representan tan solo el 0.5% del mercado global según las estadísticas del mismo Google.
- Para la gestión interna de la plataforma, se supone un equipo de administradores de mínimo una persona que se encargue de filtrar el flujo de nuevos eventos entrantes, y cambios realizados por los usuarios gestores.

== 2.6 Evolución previsible del sistema

- Expandir el sistema a otras ciudades y pueblos de gran actividad y auge cultural, puedan compartir y consultar sus propios eventos.

- Implementar un botón de traducción para la accesibilidad del público extranjero.

- Implementación de un modo oscuro para mejorar la accesibilidad visual.

- Versión web de la plataforma que comparte tanto la identidad visual como las funciones que realiza.

= 3. Requisitos específicos

== 3.1 Requisitos comunes de las interfaces

=== 3.1.1 Interfaces de usuario

- Uso de colores \<c1>, \<c2>, etc, como parte de la identidad visual de la plataforma.
- *Barra de navegación fija:* Barra de navegación inferior fija para navegar entre el modulo principal (centro), modulo mapa (izquierda) y modulo
- *Área del mapa:* Ocupa toda la pantalla disponible. Muestra todos los eventos mas próximos y según el filtro aplicado. Soporta zoom y navegación.
- *Área de eventos:* Muestra los lazy components del resultado de los filtros de eventos definidos por el usuario.
- *Panel informativo:*
  - En escritorio: panel lateral izquierdo de 380px de ancho.
  - En móvil: bottom sheet arrastrable desde la parte inferior, con altura colapsada de 130px.
- *Colores:*
  - Primario: \<c1> ().
  - Acento: \<c2> ().
  - Selección: \<c3> ()
- *Modales:* Ventanas emergentes centradas para las distintas acciones que no requieren desarrollo de un módulo completo.

=== 3.1.2 Interfaces de hardware

El sistema actualmente corre en cualquier dispositivo android con versión 5.0 o superior.

=== 3.1.3 Interfaces de software

El producto integra las siguientes bibliotecas de software:

- *\<dependencia1>:* desc1.
- *\<dependencia2>:* desc2.
- *Firebase:* Gestor de datos nativo del ecosistema de Google.

=== 3.1.4 Interfaces de comunicación

El sistema no requiere comunicación con servidores externos para su funcionamiento principal. Las únicas interacciones de red son:

- *Carga inicial:* Carga estática de iconos y demás elementos visuales propias de la interfaz de usuario de la plataforma.
- *Carga de elementos de los eventos y sus creadores:* Consulta de elementos al storage de Firebase cargadas y procesadas de acuerdo al MVC.

// Aqui termina la redaccion incompleta del ERS de CulturApp

== 3.2 Requisitos funcionales

=== 3.2.1 RF1: Visualización del mapa SVG

#tabla-rf("1", "Visualización del mapa SVG", rnf: "Rendimiento, Fiabilidad, Portabilidad, Mantenibilidad")

El sistema debe cargar el archivo `res/mapa.svg` mediante `fetch`, inyectar su contenido en el contenedor `#marco-mapa` del DOM y generar etiquetas de texto centradas sobre cada polígono o path del grupo `#edificios` del SVG. Las etiquetas deben mostrar el nombre visible del edificio. Se deben excluir los elementos con IDs que contengan \"Corel\" o \"\_259989\" (Etiquetas del diseño original del mapa vectorizado).

=== 3.2.2 RF2: Zoom y paneo del mapa

#tabla-rf("2", "Zoom y paneo del mapa", rnf: "Rendimiento, Portabilidad")

El sistema debe permitir:
- *Zoom con rueda del mouse:* Factor de 1.1x por incremento, con rango de 1x a 8x, centrado en la posición del cursor.
- *Zoom por pellizco táctil:* Dos dedos para acercar/alejar, con desplazamiento simultáneo.
- *Paneo con arrastre:* Clic sostenido y arrastre (mouse) o deslizar un dedo (táctil).
- *Límites de desplazamiento:* El mapa no debe poder desplazarse más del 50% fuera del área visible en cualquier dirección.
- *Escalado de etiquetas:* Las etiquetas de edificios deben escalar inversamente al zoom para mantener legibilidad (rango de ajuste: escala 2 a 4).

=== 3.2.3 RF3: Selección de edificio

#tabla-rf("3", "Selección de edificio", rnf: "Rendimiento, Portabilidad")

Al hacer clic en un polígono o path del grupo `#edificios`, el sistema debe:
+ Restaurar el estilo del edificio previamente seleccionado (relleno naranja `#FAA954`, borde gris `#373435`).
+ Resaltar el edificio seleccionado (relleno amarillo `#F5C04A`, borde verde `#4CAF50`, grosor 5).
+ Centrar la vista en el edificio seleccionado con animación de 0.4s, ajustando el zoom a un mínimo de 4x.
+ Considerar el ancho del panel lateral (380px en escritorio) al calcular el centro visible.
+ Actualizar el hash de la URL con el ID del edificio.

=== 3.2.4 RF4: Panel informativo

#tabla-rf("4", "Panel informativo", rnf: "Rendimiento, Portabilidad, Mantenibilidad")

Al seleccionar un edificio, el sistema debe mostrar un panel con:
- Imagen del edificio (si existe en el catálogo de imágenes).
- Título con el nombre visible del edificio.
- Botón para compartir.
- Badges con las categorías/tags del edificio (ej. \"Salones de clases\", \"Cafetería\", \"Biblioteca\").
- Descripción textual del edificio.
- Listado de aulas en formato de acordeón (si el edificio tiene horarios).
- Listado de departamentos con horarios de atención (si aplica, ej. edificio A).

El panel debe cerrarse con el botón de cierre, la tecla Escape o el botón de retroceso.

=== 3.2.5 RF5: Consulta de horarios por aula

#tabla-rf("5", "Consulta de horarios por aula", rnf: "Rendimiento, Fiabilidad, Mantenibilidad")

Dentro del panel informativo, cada aula debe mostrarse como un elemento de acordeón. Al expandirlo, se deben presentar pestañas por día de la semana (L, M, Mi, J, V, S) que muestren una tabla con columnas: Hora, Materia y Maestro. Las entradas deben ordenarse cronológicamente por hora de inicio. Los días sin clases registradas no deben generar pestaña.

=== 3.2.6 RF6: Búsqueda de edificios, aulas y categorías

#tabla-rf("6", "Búsqueda de edificios, aulas y categorías", rnf: "Rendimiento, Fiabilidad")

El campo de búsqueda del encabezado debe:
- Filtrar en tiempo real sobre la lista de edificios, aulas y categorías (tags) al escribir.
- Mostrar un máximo de 20 resultados en un desplegable.
- Ordenar resultados por prioridad: edificios primero, luego aulas, luego categorías; dentro de cada grupo, por posición de la coincidencia.
- Soportar navegación por teclado: flechas arriba/abajo para moverse, Enter para seleccionar, Escape para cerrar.
- Al seleccionar un resultado, centrar la vista en el edificio correspondiente y abrir el panel informativo. Si el resultado es un aula, expandir automáticamente su acordeón.

=== 3.2.7 RF7: Modo oscuro

#tabla-rf("7", "Modo oscuro", prioridad: "Media/Deseado", rnf: "Fiabilidad, Portabilidad")

El sistema debe ofrecer un toggle de modo oscuro en el menú de opciones que:
- Active/desactive la clase `modo-oscuro` en el `<body>`.
- Agregue una capa SVG semitransparente `rgba(0,0,0,0.45)` sobre el mapa.
- Persista la preferencia del usuario en `localStorage` con la clave `darkMode`.
- Restaure el estado guardado al recargar la página.

=== 3.2.8 RF8: Compartir ubicación

#tabla-rf("8", "Compartir ubicación", prioridad: "Media/Deseado", rnf: "Seguridad, Portabilidad")

El sistema debe permitir compartir un enlace directo a un edificio mediante:
- *WhatsApp:* Apertura de `https://wa.me/` con la URL codificada.
- *Copiar al portapapeles:* Copia del enlace con retroalimentación visual (\"Copiado\" durante 1.5s).

El enlace debe contener el hash del edificio (ej. `#ac`) y al abrirlo, el sistema debe seleccionar y mostrar automáticamente el edificio.

=== 3.2.9 RF9: Enlace directo a edificio

#tabla-rf("9", "Enlace directo a edificio", rnf: "Fiabilidad, Rendimiento")

Al cargar la aplicación, si la URL contiene un hash válido (que corresponda a un ID existente en el SVG), el sistema debe:
+ Esperar a que los horarios se hayan cargado.
+ Seleccionar y resaltar el edificio correspondiente.
+ Mostrar su panel informativo.

=== 3.2.10 RF10: Contribución de fotos

#tabla-rf("10", "Contribución de fotos", prioridad: "Baja/Opcional", rnf: "Seguridad")

El sistema debe ofrecer un formulario modal con los campos: nombre artístico (máximo 20 caracteres), edificio (selección del catálogo) y descripción (máximo 50 caracteres). Al enviar, debe abrir el cliente de correo del usuario con un correo pre-llenado dirigido a `l24121302@morelia.tecnm.mx` (inicialmente el único desarrollador responsable del sistema). Se debe validar que todos los campos estén completos y dentro de los límites antes de proceder.

=== 3.2.11 RF11: Panel adaptable a dispositivos móviles

#tabla-rf("11", "Panel adaptable a dispositivos móviles", rnf: "Rendimiento, Portabilidad")

En dispositivos con ancho de pantalla ≤768px, el panel informativo debe comportarse como un bottom sheet:
- Iniciar en estado colapsado (130px visibles desde el borde inferior).
- Permitir arrastre vertical mediante gestos táctiles.
- Expandirse al arrastrar hacia arriba o al tocar el asa de arrastre.
- Colapsarse al arrastrar hacia abajo.
- Cerrarse completamente si se arrastra más allá del 50% de la altura colapsada.

=== 3.2.12 RF12: Créditos de fotos

#tabla-rf("12", "Créditos de fotos", prioridad: "Baja/Opcional", rnf: "Mantenibilidad")

El sistema debe mostrar un modal con la lista de fotos incluidas en el mapa, mostrando para cada una: miniatura, nombre del edificio, descripción y autor.

== 3.3 Requisitos no funcionales

=== 3.3.1 Requisitos de rendimiento

- El mapa SVG debe cargarse e inyectarse en el DOM en menos de 2 segundos en una conexión de 5 Mbps.
- Las interacciones de zoom y paneo deben ejecutarse a 60 fps sin caídas perceptibles.
- La búsqueda debe filtrar y mostrar resultados en menos de 100ms tras cada pulsación de tecla.
- La actualización de etiquetas durante el zoom debe ejecutarse solo cuando la escala efectiva cambie (optimización con cache de última escala).

=== 3.3.2 Requisitos de seguridad

- El formulario de contribución de fotos debe validar la longitud de los campos en el cliente antes de generar el enlace `mailto:`.
- No se almacena información personal del usuario en el sistema.
- El contenido del SVG inyectado proviene de un archivo local controlado; no se inyecta contenido de fuentes externas no confiables.
- Los enlaces compartidos solo contienen el hash del edificio, sin información sensible.

=== 3.3.3 Requisitos de fiabilidad

- El sistema debe funcionar correctamente sin conexión a internet una vez cargados los archivos estáticos (modo offline tras carga inicial).
- Si el archivo de horarios no se puede cargar, el mapa debe seguir siendo funcional con toda su interactividad, omitiendo únicamente la información de aulas.
- Si un hash de la URL no corresponde a un edificio válido, el sistema debe ignorarlo sin generar errores visibles.

=== 3.3.4 Requisitos de disponibilidad

- El sistema debe estar disponible el 99% del tiempo, dependiendo únicamente de la disponibilidad del servidor web estático donde se aloje.
- Al ser una aplicación estática sin backend, no existen puntos únicos de fallo en la lógica de la aplicación.

=== 3.3.5 Requisitos de mantenibilidad

- *Actualización de horarios:* El archivo `res/horarios.json` debe ser actualizado por el desarrollador al inicio de cada semestre académico.
- *Actualización del mapa:* Ante cambios en la infraestructura del campus, el mapa SVG debe re-exportarse desde CorelDRAW y limpiarse con `node res/preparar-svg.js`.
- *Código:* Todo el código fuente (variables, funciones, comentarios, IDs) debe estar en español para facilitar el mantenimiento por parte del equipo local.
- *Estructura:* La aplicación se mantiene en un solo archivo JavaScript (`app.js`) y un solo archivo CSS (`styles.css`) para simplificar la gestión.

=== 3.3.6 Requisitos de portabilidad

- El sistema debe funcionar en los navegadores Chrome, Firefox, Safari y Edge en sus últimas dos versiones.
- Debe ser completamente funcional en dispositivos móviles (iOS y Android) y en escritorio.
- El diseño debe ser responsivo con punto de quiebre a 768px.
- No debe depender de extensiones del navegador ni de plugins.
- El uso de JavaScript ES5 garantiza que el código se ejecute directamente en cualquier entorno compatible.

== 3.4 Otros requisitos

=== 3.4.1 Requisitos culturales

- Toda la interfaz debe estar en español, incluyendo textos, placeholders, alertas y tooltips.
- Se deben utilizar los colores institucionales del Instituto Tecnológico de Morelia (guinda `#751614` y naranja `#EF9002`).
- La misión y visión del proyecto deben estar accesibles desde el modal \"Acerca de\".

=== 3.4.2 Requisitos de accesibilidad

- Los elementos interactivos deben contar con atributos `title` descriptivos.
- El documento HTML debe declarar `lang="es"` para asistencia de lectores de pantalla.
- Los controles del mapa deben ser operables tanto con mouse como con pantalla táctil.
