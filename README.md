# 📱 Banco Japonesa - Sistema de Gestión de Clientes

## 📋 Descripción General

**Banco Japonesa** es una aplicación Android desarrollada en Java que permite gestionar información de clientes, capturar evidencias fotográficas y cargar documentación asociada. El sistema incluye funcionalidades de sincronización automática y registro de eventos.

---

## ⚙️ Principales Funcionalidades

### 1️⃣ Registro de Clientes
- **Formulario completo** con validación de campos:
    - CI (Cédula de Identidad)
    - Nombre Completo
    - Dirección
    - Teléfono
- **Captura de fotografías** usando la cámara del dispositivo:
    - 3 fotos de la casa del cliente (fotoCasa1, fotoCasa2, fotoCasa3)
- **Envío de datos** en formato JSON junto con las imágenes mediante Multipart
- **Endpoint**: Webhook.site para testing

### 2️⃣ Carga de Archivos Múltiples
- **Selector de archivos** desde el almacenamiento del dispositivo
- **Compresión automática** de múltiples archivos en formato ZIP
- **Tipos de archivo soportados**:
    - Documentos (PDF, DOCX, etc.)
    - Imágenes (JPG, PNG, etc.)
    - Videos (MP4, AVI, etc.)
- **Envío mediante Multipart** asociado al CI del cliente
- **Endpoint**: Webhook.site para testing

### 3️⃣ Sistema de Logs Local
- **Base de datos local** implementada con Room (SQLite)
- **Tabla**: `logs_app` con los siguientes campos:
    - `id` - Clave primaria autoincremental
    - `fechaHora` - Timestamp del evento
    - `descripcionError` - Descripción del error o evento
    - `claseOrigen` - Clase donde ocurrió el evento
- **Registro automático** de todos los errores capturados mediante try-catch
- **Trazabilidad completa** de eventos de la aplicación

### 4️⃣ Sincronización Automática
- **WorkManager** configurado para ejecución periódica
- **Frecuencia**: Cada 5 minutos
- **Proceso de sincronización**:
    1. Obtiene todos los registros de la tabla `logs_app`
    2. Envía los datos al servidor mediante Retrofit
    3. Elimina los registros locales tras confirmación exitosa
- **Reintentos automáticos** en caso de fallo de red
- **Endpoint**: Webhook.site para testing

---

## 🛠️ Tecnologías Utilizadas

- **Lenguaje**: Java
- **SDK Mínimo**: Android 7.0 (API 24)
- **SDK Target**: Android 14 (API 34)

### Librerías Principales:
- **Retrofit 2.9.0** - Cliente HTTP para comunicación con API
- **Room 2.6.1** - Base de datos local SQLite
- **WorkManager 2.9.0** - Tareas en segundo plano
- **Gson 2.10.1** - Serialización/Deserialización JSON
- **OkHttp 4.11.0** - Logging de requests HTTP
- **Material Components 1.11.0** - Diseño UI moderno

---

## 🏗️ Arquitectura del Proyecto

```
app/src/main/java/com/bancojaponesa/app/
├── data/
│   ├── local/
│   │   ├── AppDatabase.java          # Configuración Room
│   │   ├── LogApp.java                # Entidad de logs
│   │   └── LogAppDao.java             # DAO para operaciones
│   ├── remote/
│   │   ├── ApiService.java            # Definición de endpoints
│   │   ├── RetrofitClient.java        # Configuración Retrofit
│   │   ├── ClienteData.java           # Modelo de cliente
│   │   └── ApiResponse.java           # Modelo de respuesta
│   └── repository/
│       └── LogRepository.java         # Repositorio de logs
├── workers/
│   └── SyncLogsWorker.java            # Worker de sincronización
├── BancoJaponesaApp.java              # Application class
├── MainActivity.java                   # Pantalla principal
├── RegistroClienteActivity.java       # Registro de clientes
└── CargaArchivosActivity.java         # Carga de archivos
```

---

## 📦 Características Técnicas

### Manejo de Permisos
- **Cámara**: Solicitud en runtime para captura de fotos
- **Almacenamiento**: Permisos para lectura de archivos
- **Internet**: Para envío de datos al servidor

### Seguridad
- **FileProvider**: Acceso seguro a archivos entre aplicaciones
- **Validación de formularios**: Verificación de campos obligatorios
- **Try-Catch**: Manejo robusto de excepciones en todas las operaciones

### UI/UX
- **Material Design 3**: Interfaz moderna y consistente
- **ViewBinding**: Acceso type-safe a las vistas
- **ProgressBar**: Indicadores visuales de carga
- **Validación en tiempo real**: Feedback inmediato al usuario

---

## 🚀 Instalación y Configuración

### Requisitos Previos
- Android Studio Hedgehog | 2023.1.1 o superior
- JDK 17
- Dispositivo Android o Emulador con API 24+

### Pasos de Instalación

1. **Clonar el repositorio**
```bash
git clone https://github.com/TU-USUARIO/programacion2-segundaparcial.git
cd programacion2-segundaparcial
```

2. **Abrir en Android Studio**
    - File > Open
    - Seleccionar la carpeta del proyecto
    - Esperar a que Gradle sincronice

3. **Configurar Webhook.site**
    - Ir a https://webhook.site/
    - Copiar tu ID único
    - Abrir `ApiService.java`
    - Reemplazar `"your-webhook-id"` con tu ID en las 3 líneas `@POST`

4. **Compilar y Ejecutar**
    - Build > Rebuild Project
    - Run > Run 'app'
    - Seleccionar dispositivo

---

## 📸 Capturas de Pantalla

### Pantalla Principal
Menú principal con acceso a las funcionalidades principales.

### Registro de Cliente
Formulario completo con captura de fotografías de la casa del cliente.

### Carga de Archivos
Selector múltiple de archivos con compresión automática a ZIP.

---

## 🧪 Testing

### Pruebas Realizadas

#### Test 1: Registro de Cliente
- ✅ Validación de campos obligatorios
- ✅ Captura de 3 fotografías
- ✅ Envío exitoso de datos JSON + imágenes
- ✅ Verificación en webhook.site

#### Test 2: Carga de Archivos
- ✅ Selección múltiple de archivos
- ✅ Compresión correcta en formato ZIP
- ✅ Envío exitoso del archivo comprimido
- ✅ Verificación en webhook.site

#### Test 3: Sistema de Logs
- ✅ Registro automático de eventos
- ✅ Almacenamiento correcto en base de datos
- ✅ Consulta mediante Database Inspector

#### Test 4: Sincronización
- ✅ Ejecución cada 5 minutos
- ✅ Envío de logs al servidor
- ✅ Eliminación de registros después de sync
- ✅ Manejo de errores y reintentos

---

## 📝 Endpoints de API

Todos los endpoints apuntan a **Webhook.site** para fines de testing:

| Endpoint | Método | Descripción | Parámetros |
|----------|--------|-------------|------------|
| `/{webhook-id}` | POST | Registrar cliente | JSON + 3 imágenes (Multipart) |
| `/{webhook-id}` | POST | Cargar archivos | CI + archivo ZIP (Multipart) |
| `/{webhook-id}` | POST | Sincronizar logs | Array de objetos LogApp (JSON) |

---

## 🔄 WorkManager - Sincronización Automática

### Configuración
- **Periodicidad**: 5 minutos
- **Flex Interval**: 1 minuto
- **Constraint**: Requiere conexión a Internet (NetworkType.CONNECTED)
- **Policy**: KEEP (mantiene el trabajo existente si ya está programado)

### Proceso de Sincronización
1. El Worker se ejecuta cada 5 minutos
2. Consulta todos los logs de la base de datos
3. Si hay logs, los envía al servidor
4. Si la respuesta es exitosa (HTTP 200-299):
    - Elimina los logs de la base de datos local
    - Registra el éxito en los logs
5. Si hay error:
    - Registra el error en los logs
    - WorkManager reintenta automáticamente

---

## 🐛 Solución de Problemas Comunes

### Error: "Cannot resolve symbol 'databinding'"
**Solución**: Verificar que ViewBinding está habilitado en build.gradle.kts

### Error: "FileProvider not found"
**Solución**: Verificar que existe `res/xml/file_paths.xml`

### La cámara no funciona
**Solución**:
- Verificar permisos en AndroidManifest.xml
- Probar en dispositivo físico (emulador puede tener problemas)

### WorkManager no sincroniza
**Solución**:
- Verificar conexión a Internet
- Revisar Logcat para mensajes de error
- Confirmar que el webhook ID está configurado

---

## 👨‍💻 Autor

**Nombre**: Jose Ariel Arce Aquino
**Materia**: Programación 2
**Parcial**: Segunda Parcial

Proyecto desarrollado para la **Segunda Parcial de Programación 2**

---

## 📄 Licencia

Este proyecto es de uso académico y educativo.

---

## 🔗 Links Útiles
d
- [Documentación de Room](https://developer.android.com/training/data-storage/room)
- [Documentación de Retrofit](https://square.github.io/retrofit/)
- [Documentación de WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Webhook.site](https://webhook.site/)

---

## 📊 Requerimientos Cumplidos

| # | Requerimiento | Estado |
|---|---------------|--------|
| 1 | Formulario de registro con captura de 3 fotos | ✅ Completado |
| 2 | Carga múltiple de archivos con compresión ZIP | ✅ Completado |
| 3 | Base de datos local con Room (logs_app) | ✅ Completado |
| 4 | WorkManager sincronización cada 5 minutos | ✅ Completado |

---

**Última actualización**: Noviembre 2024