# 📱 Mis Finanzas - Control de Gastos

Aplicación móvil profesional para la gestión financiera personal, desarrollada como proyecto académico en **SENATI**. La app permite un control detallado de ingresos y egresos con una interfaz moderna y sincronización en tiempo real.

---

## 🎨 Vista Previa del Proyecto
<p align="center">
  <img src="https://github.com/user-attachments/assets/3b1116a2-ca5c-4de3-affc-013fd817654e" width="23%" />
  <img src="https://github.com/user-attachments/assets/1f5598f9-8dd1-495f-b60b-175d42e0562a" width="23%" />
  <img src="https://github.com/user-attachments/assets/7fc8e009-1e93-4d9b-8bd9-01f1ece6b258" width="23%" />
  <img src="https://github.com/user-attachments/assets/94a9bb98-f5fe-438f-ba1c-23fb22021725" width="23%" />
</p>
<p align="center">
  <img src="https://github.com/user-attachments/assets/1fafa861-6552-4f4b-8b32-e954d9d89942" width="23%" />
  <img src="https://github.com/user-attachments/assets/64228199-9529-4c28-8c05-81634a289e83" width="23%" />
  <img src="https://github.com/user-attachments/assets/96002df9-e539-48b9-9517-6bcb6e7adf9a" width="23%" />
  <img src="https://github.com/user-attachments/assets/516977da-974b-4fd8-83b0-482d73af4321" width="23%" />
</p>

---

## ✨ Funcionalidades Principales

* **Pantalla de carga:** Animación de olas con verificación de conexión a Firebase.
* **Dashboard Inteligente:** Visualización de saldo disponible, total gastado y categorías paginadas.
* **Gestión de Presupuesto:** Configuración flexible de metas financieras mensuales.
* **Categorización Personalizada:** Creación de categorías con íconos dinámicos desde la nube.
* **Control de Gastos:** Registro detallado con descripción y fecha automática.
* **Historial Visual:** Uso de `RecyclerView` y patrón MVC para un historial fluido.
* **Calendario Integrado:** Notas por día sincronizadas con Firebase para recordatorios.
* **Noticias en Vivo:** Integración de noticias financieras de Gestión.pe mediante `WebView`.
* **Alertas de Saldo:** Indicadores visuales en rojo cuando se excede el presupuesto.

---

## 🛠️ Tecnologías Utilizadas

* **Lenguaje:** Java (Android Nativo)
* **IDE:** Android Studio Hedgehog
* **Base de Datos:** Firebase Firestore (NoSQL en tiempo real)
* **Diseño UI/UX:** Figma
* **Arquitectura:** Patrón MVC (Modelo-Vista-Controlador)
* **Componentes:** RecyclerView, WebView, Animaciones Lottie/Custom.

---

## 🏗️ Arquitectura y Estructura

### Patrón MVC implementado:
* **Modelo:** `Gasto.java` (Atributos del objeto gasto).
* **Vista:** `HistorialGastosActivity.java` (Interfaz de usuario).
* **Controlador:** `GastoAdapter.java` (Lógica de conexión de datos).

### Estructura de Archivos:
```text
app/src/main/java/com/senati/misfinanzas/
├── MainActivity.java
├── LoadingActivity.java
├── DashboardActivity.java
├── PresupuestoActivity.java
├── NuevaCategoriaActivity.java
├── RegistrarGastoActivity.java
├── HistorialGastosActivity.java
├── CalendarioActivity.java
├── Gasto.java (Modelo)
└── GastoAdapter.java (Controlador)
