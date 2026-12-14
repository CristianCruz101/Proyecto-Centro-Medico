# Sistema de Gestión – Centro Médico Manizales (prototipo Java)

## Requisitos
- JDK 17 o superior.
- Terminal o IDE compatible con Java.

## Compilar y ejecutar
Desde la carpeta raíz:

```bash
javac -encoding UTF-8 -d out src/main/java/com/centromedico/Aplicacion.java
java -cp out com.centromedico.Aplicacion
```

## Usuarios de demostración
- Paciente: paciente@demo.com / 1234
- Médico: medico@demo.com / 1234
- Administrador: admin@demo.com / 1234

También es posible registrar pacientes desde el menú inicial.

## Persistencia
Los datos se guardan localmente en `centro-medico.dat` mediante serialización de objetos Java. Es una persistencia demostrativa, no apta para información clínica real ni para producción.

## Funcionalidades
Registro e inicio de sesión de demostración; roles; consulta de médicos y horarios; solicitud y cancelación de citas; consulta de citas; registro de solicitudes de emergencia; asignación manual de prioridad y actualización de estado por administración.

## Restricciones
No genera diagnósticos ni recomendaciones médicas, no incluye pagos ni integraciones externas. La prioridad de las emergencias la asigna manualmente un administrador.

## Seguridad
Las credenciales son demostrativas y se almacenan de forma simplificada. Antes de un uso real se requiere hash de contraseñas, autenticación robusta, control de acceso, cifrado, auditoría, copias de seguridad y cumplimiento de las normas aplicables a datos de salud.
