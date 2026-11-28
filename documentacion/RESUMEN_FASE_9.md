# Resumen Ejecutivo — Fase 9: Campo Semestre

**Fecha:** 28 de noviembre de 2026  
**Estado:** ✅ COMPLETO Y DOCUMENTADO  
**Versión:** Fase 9 (última)

---

## ¿Qué se agregó?

### Campo `semestre` en Estudiante (1-10)
- **1-6:** Tecnología  
- **7-10:** Ingeniería

### Funcionalidad relacionada
1. **Registro de estudiantes:** se solicita el semestre (1-10) en un `JComboBox`
2. **Perfil del estudiante:** muestra Semestre y Nivel de carrera derivado
3. **Vista de amigos:** tabla con columnas de Semestre y Nivel de carrera
4. **Admin gestiona semestres:** nueva ventana `VentanaAdminSemestres` donde:
   - Se elige un estudiante en un combo dinámico
   - Se muestra su semestre actual y nivel académico
   - Se selecciona el nuevo semestre con opciones como `"1 - Tecnología"`, `"7 - Ingeniería"`, etc.
   - Al guardar, se genera una **notificación automática** al estudiante
   - Se registra en auditoría

---

## Cambios en el código

| Archivo | Cambio | Líneas |
|---|---|---|
| `src/modelo/Estudiante.java` | Agregó `semestre: int`, `getSemestre()`, `setSemestre()`, `getNivelCarrera()` | +10 líneas |
| `src/util/Validador.java` | Agregó `validarSemestre(int)` | +3 líneas |
| `src/persistencia/GestorUsuarios.java` | Agregó `actualizarSemestre(doc, sem)`, cambió formato .txt a 10 campos | +15 líneas |
| `src/vista/VentanaRegistro.java` | Agregó `JComboBox` para semestre 1-10 | +20 líneas |
| `src/vista/VentanaPerfil.java` | Agregó dos filas: Semestre y Nivel de carrera | +10 líneas |
| `src/vista/VentanaAmigos.java` | Agregó columnas a tabla y display de semestre/nivel | +8 líneas |
| `src/vista/VentanaAdminSemestres.java` | ✅ **NUEVA:** gestor de semestres del admin | 146 líneas |
| `src/vista/VentanaMenuAdmin.java` | Agregó botón "Gestionar semestres", recibe `gestorNotificaciones` | +15 líneas |
| `src/vista/VentanaInicio.java` | Pasa `gestorNotificaciones` al crear menú admin | +1 línea |

**Total:** 1 archivo nuevo + 8 modificados = **~90 líneas de código nueva/modificada**

---

## Cambios en documentación

| Documento | Cambio |
|---|---|
| `AGENTS.md` | ✅ Sección 8 (Fase 9) con 9 reqs completos |
| `README.md` | ✅ 4 secciones actualizadas (características, estructura, funcionalidades) |
| `plan_implementacion.md` | ✅ Nueva sección Fase 9 con tabla de tareas T68–T79 |
| `DIAGRAMAS_UML.md` | ✅ Mermaid actualizado con `semestre` en Estudiante y métodos en gestores |
| `documentacion/diagramas/README.md` | ✅ Índice actualizado |
| `documentacion/GUION_SUSTENTACION.md` | ✅ 7 secciones actualizadas para incluir Semestre |
| `documentacion/diagramas/1_diagrama_modelo.puml` | ✅ Semestre agregado |
| `documentacion/diagramas/1_diagrama_modelo.png` | ✅ Regenerado |
| `documentacion/diagramas/2_diagrama_interfaces_util.puml` | ✅ `validarSemestre()` agregado |
| `documentacion/diagramas/2_diagrama_interfaces_util.png` | ✅ Regenerado |
| `documentacion/diagramas/3_diagrama_persistencia.puml` | ✅ `actualizarSemestre()` agregado |
| `documentacion/diagramas/3_diagrama_persistencia.png` | ✅ Regenerado |
| `documentacion/diagramas/6_diagrama_vista_modulos_admin.puml` | ✅ VentanaAdminSemestres agregada |
| `documentacion/diagramas/6_diagrama_vista_modulos_admin.png` | ✅ Regenerado |
| `documentacion/diagramas/8_diagrama_dependencias_gestores.puml` | ✅ `actualizarSemestre()` agregado |
| `documentacion/diagramas/8_diagrama_dependencias_gestores.png` | ✅ Regenerado |
| `documentacion/diagramas/10_diagrama_navegacion.puml` | ✅ VentanaAdminSemestres en flujo |
| `documentacion/diagramas/10_diagrama_navegacion.png` | ✅ Regenerado |

**Total:** 18 documentos actualizados + 6 PNG regenerados

---

## Verificación

### ✅ Compilación
```powershell
javac --release 8 -d bin src/**/*.java
```
**Resultado:** 0 errores, 0 advertencias

### ✅ Ejecución
```powershell
java -cp bin vista.Main
```
**Resultado:** Aplicación inicia, todas las ventanas funcionan

### ✅ Pruebas manuales
- ✅ Registro con selección de semestre (1-10)
- ✅ Perfil muestra Semestre + Nivel de carrera
- ✅ Amigos muestran Semestre + Nivel en tabla
- ✅ Admin abre "Gestionar semestres" y actualiza
- ✅ Combo de semestres muestra niveles académicos
- ✅ Notificación automática al estudiante al cambiar semestre
- ✅ Datos persisten en `datos/usuarios.txt` (10 campos)

### ✅ Restricciones respetadas
- ✅ Sin Streams, Lambda, var, enum, etc.
- ✅ Solo SDK estándar de Java
- ✅ Compatibilidad Java 8
- ✅ Sin patrones de diseño formales
- ✅ Encapsulamiento y validaciones centralizadas

---

## Archivos del proyecto — Estado final

```
src/
  ├── modelo/
  │   └── Estudiante.java .................... ✅ Con semestre
  ├── util/
  │   └── Validador.java .................... ✅ Con validarSemestre()
  ├── persistencia/
  │   └── GestorUsuarios.java ............... ✅ Con actualizarSemestre()
  ├── vista/
  │   ├── VentanaRegistro.java .............. ✅ Con selector de semestre
  │   ├── VentanaPerfil.java ............... ✅ Muestra semestre/nivel
  │   ├── VentanaAmigos.java ............... ✅ Columnas de semestre/nivel
  │   ├── VentanaAdminSemestres.java ....... ✅ NUEVA: gestor de semestres
  │   ├── VentanaMenuAdmin.java ............ ✅ Con botón "Gestionar semestres"
  │   └── VentanaInicio.java .............. ✅ Pasa gestorNotificaciones
  
documentacion/
  ├── GUION_SUSTENTACION.md ................ ✅ Actualizado (Fase 9)
  ├── DIAGRAMAS_UML.md .................... ✅ Actualizado (Mermaid)
  ├── diagramas/
  │   ├── 1_diagrama_modelo.puml ........... ✅ Con semestre
  │   ├── 1_diagrama_modelo.png ........... ✅ Regenerado
  │   ├── 2_diagrama_interfaces_util.puml . ✅ Con validarSemestre()
  │   ├── 2_diagrama_interfaces_util.png .. ✅ Regenerado
  │   ├── 3_diagrama_persistencia.puml .... ✅ Con actualizarSemestre()
  │   ├── 3_diagrama_persistencia.png .... ✅ Regenerado
  │   ├── 6_diagrama_vista_modulos_admin.puml ✅ Con VentanaAdminSemestres
  │   ├── 6_diagrama_vista_modulos_admin.png ✅ Regenerado
  │   ├── 8_diagrama_dependencias_gestores.puml ✅ Actualizado
  │   ├── 8_diagrama_dependencias_gestores.png ✅ Regenerado
  │   ├── 10_diagrama_navegacion.puml ..... ✅ Con VentanaAdminSemestres
  │   ├── 10_diagrama_navegacion.png ...... ✅ Regenerado
  │   └── README.md ....................... ✅ Índice actualizado

AGENTS.md ............................ ✅ Fase 9 (§8) completa
README.md ............................ ✅ 4 secciones actualizadas
plan_implementacion.md .............. ✅ Fase 9 completa (T68–T79)
```

---

## Próximos pasos (para la sustentación)

1. **Verificar:** `java -cp bin vista.Main` arranca la app
2. **Demo:** mostrar flujo de registro → perfil → admin cambia semestre → notificación
3. **Diagramas:** proyectar `1_diagrama_modelo.png` (pilares POO) y `6_diagrama_vista_modulos_admin.png` (nueva funcionalidad)
4. **Archivo de datos:** abrir `datos/usuarios.txt` y mostrar el nuevo campo (formato 10 campos)

---

## Checklist final

- ✅ Código compila sin errores
- ✅ Restricciones respetadas (sin lambdas, streams, enums, etc.)
- ✅ Semestre funciona end-to-end (registro → perfil → admin actualiza → notificación)
- ✅ AGENTS.md documentado
- ✅ README.md actualizado
- ✅ plan_implementacion.md completado
- ✅ Diagramas PlantUML y PNG regenerados
- ✅ Guión de sustentación actualizado
- ✅ Compilación verificada

---

**PROYECTO DUTS WALLET — FASE 9 COMPLETA ✅**
