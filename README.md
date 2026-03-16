<img width="332" height="714" alt="Captura de pantalla 2026-03-16 105736" src="https://github.com/user-attachments/assets/3b1116a2-ca5c-4de3-affc-013fd817654e" />

<img width="309" height="704" alt="Captura de pantalla 2026-03-16 105753" src="https://github.com/user-attachments/assets/1f5598f9-8dd1-495f-b60b-175d42e0562a" />

<img width="359" height="780" alt="Captura de pantalla 2026-03-16 105910" src="https://github.com/user-attachments/assets/7fc8e009-1e93-4d9b-8bd9-01f1ece6b258" />
}
<img width="354" height="766" alt="Captura de pantalla 2026-03-16 105917" src="https://github.com/user-attachments/assets/94a9bb98-f5fe-438f-ba1c-23fb22021725" />

<img width="346" height="773" alt="Captura de pantalla 2026-03-16 105933" src="https://github.com/user-attachments/assets/1fafa861-6552-4f4b-8b32-e954d9d89942" />

<img width="334" height="760" alt="Captura de pantalla 2026-03-16 110059" src="https://github.com/user-attachments/assets/64228199-9529-4c28-8c05-81634a289e83" />

<img width="336" height="760" alt="Captura de pantalla 2026-03-16 110147" src="https://github.com/user-attachments/assets/96002df9-e539-48b9-9517-6bcb6e7adf9a" />

<img width="332" height="764" alt="Captura de pantalla 2026-03-16 110153" src="https://github.com/user-attachments/assets/516977da-974b-4fd8-83b0-482d73af4321" />

Funcionalidades

Pantalla de carga con animación de olas y verificación de conexión a Firebase en tiempo real
Dashboard principal con saldo disponible, total gastado, categorías de gastos paginadas y lista de tareas del día
Gestión de presupuesto con opción de sumar al saldo actual o reemplazarlo completamente
Categorías de gastos con íconos personalizados, creación y eliminación desde Firebase
Registro de gastos por categoría con descripción y fecha automática
Historial de gastos por categoría usando RecyclerView con patrón MVC
Calendario con notas por día, paginación y sincronización con Firebase
Noticias financieras integradas desde Gestión.pe mediante WebView
Saldo en rojo cuando el gasto supera el presupuesto disponible


🛠️ Tecnologías utilizadas
TecnologíaUsoJavaLenguaje principal de desarrolloAndroid StudioEntorno de desarrolloFirebase FirestoreBase de datos NoSQL en la nube (backend)RecyclerViewLista de historial de gastosWebViewIntegración de noticias financierasFigmaDiseño de interfaz de usuario

🗄️ Base de datos — Firebase Firestore
La app utiliza Firebase Firestore como backend en la nube. No requiere hosting adicional ya que Firebase provee la infraestructura de servidores de Google.
Colecciones
usuarios/
  └── usuario_principal
        └── presupuesto: Number

categorias/
  └── {id_automatico}
        ├── nombre: String
        ├── icono: String
        └── gastado: Number

gastos/
  └── {id_automatico}
        ├── categoriaId: String  ← clave foránea → categorias
        ├── monto: Number
        ├── descripcion: String
        └── fecha: String

eventos/
  └── {AAAA-MM-DD}
        └── notas: Array<String>
Relación 1 a N
Una categoría puede tener muchos gastos registrados. La relación se establece mediante el campo categoriaId en cada documento de la colección gastos, que apunta al ID de la categoría correspondiente — equivalente a una clave foránea en bases de datos relacionales.

🏗️ Arquitectura — Patrón MVC
El módulo de gastos implementa el patrón Modelo-Vista-Controlador:
CapaArchivoResponsabilidadModeloGasto.javaRepresenta un gasto individual con sus atributosVistaHistorialGastosActivity.javaMuestra la lista de gastos al usuarioControladorGastoAdapter.javaConecta el modelo con el RecyclerView

📂 Estructura del proyecto
app/src/main/java/com/senati/misfinanzas/
├── MainActivity.java
├── LoadingActivity.java
├── DashboardActivity.java
├── PresupuestoActivity.java
├── NuevaCategoriaActivity.java
├── RegistrarGastoActivity.java
├── HistorialGastosActivity.java
├── CalendarioActivity.java
├── Gasto.java                  ← Modelo MVC
└── GastoAdapter.java           ← Controlador MVC

app/src/main/res/
├── layout/
│   ├── activity_dashboard.xml
│   ├── activity_registrar_gasto.xml
│   ├── activity_historial_gastos.xml
│   ├── activity_calendario.xml
│   └── item_gasto.xml          ← Tarjeta del RecyclerView
└── drawable/
    └── (íconos de categorías: comida, transporte, salud, etc.)

⚙️ Configuración del proyecto
Requisitos previos

Android Studio Hedgehog o superior
SDK mínimo: API 29 (Android 10)
Cuenta de Google para Firebase

Pasos para ejecutar

Clona el repositorio:

bashgit clone https://github.com/lVUrliz07/mis-finanzas-app.git

Abre el proyecto en Android Studio.
Conecta tu proyecto a Firebase:

Ve a Tools → Firebase → Firestore
Descarga el archivo google-services.json y colócalo en la carpeta /app


Verifica las dependencias en build.gradle:

gradleimplementation platform('com.google.firebase:firebase-bom:33.0.0')
implementation 'com.google.firebase:firebase-firestore'
implementation 'androidx.recyclerview:recyclerview:1.3.2'

Ejecuta la app en un dispositivo físico o emulador con API 29+.


🔄 Operaciones CRUD implementadas
OperaciónDescripciónDóndeGETLeer presupuesto y categoríasDashboardActivityGETLeer historial de gastos por categoríaHistorialGastosActivityGETLeer eventos del calendarioCalendarioActivityPOSTCrear nueva categoríaNuevaCategoriaActivityPOSTRegistrar nuevo gastoRegistrarGastoActivityPOSTAgregar nota al calendarioCalendarioActivityPUTActualizar presupuesto y gastadoPresupuestoActivity, DashboardActivityDELETEEliminar categoríaDashboardActivityDELETEEliminar nota del calendarioCalendarioActivity

🎨 Paleta de colores
ColorHexUsoAzul principal#0077BEHeader, botones primariosTurquesa#00E3F8Acentos, íconos activosOscuro#1A2A3ATextos principalesArena#F9F1DFFondo de tarjetasFondo#F0F8FAFondo general de pantallasRojo alerta#FF5252Saldo negativo

👨‍💻 Desarrollado por
Proyecto académico desarrollado en SENATI — Carrera de Ingeniería de Software con IA
Curso: Diseño y Desarrollo de Aplicaciones Móviles — 2026
