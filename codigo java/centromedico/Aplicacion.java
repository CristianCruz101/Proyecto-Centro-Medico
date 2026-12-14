package com.centromedico;
import java.io.*;
import java.util.*;

enum Rol { PACIENTE, MEDICO, ADMINISTRADOR }
enum EstadoCita { PROGRAMADA, CANCELADA, ATENDIDA }
enum EstadoEmergencia { PENDIENTE, EN_ATENCION, ATENDIDA, FALSA_ALARMA, CERRADA }

class Usuario implements Serializable {
    private static final long serialVersionUID=1L;
    final String id, correo, clave; String nombre; final Rol rol;
    Usuario(String id,String nombre,String correo,String clave,Rol rol){this.id=id;this.nombre=nombre;this.correo=correo;this.clave=clave;this.rol=rol;}
    boolean validarClave(String c){return clave.equals(c);}
}
class Medico implements Serializable {
    private static final long serialVersionUID=1L;
    final String id,nombre,especialidad; final List<String> horarios=new ArrayList<>();
    Medico(String id,String n,String e){this.id=id;nombre=n;especialidad=e;}
}
class Cita implements Serializable {
    private static final long serialVersionUID=1L;
    final String id,pacienteId,medicoId,fechaHora; EstadoCita estado=EstadoCita.PROGRAMADA;
    Cita(String i,String p,String m,String f){id=i;pacienteId=p;medicoId=m;fechaHora=f;}
    public String toString(){return id+" | paciente="+pacienteId+" | medico="+medicoId+" | "+fechaHora+" | "+estado;}
}
class SolicitudEmergencia implements Serializable {
    private static final long serialVersionUID=1L;
    final String id,nombre,contacto,descripcion; String prioridad="Sin asignar"; EstadoEmergencia estado=EstadoEmergencia.PENDIENTE;
    SolicitudEmergencia(String i,String n,String c,String d){id=i;nombre=n;contacto=c;descripcion=d;}
    public String toString(){return id+" | "+nombre+" | "+descripcion+" | prioridad="+prioridad+" | "+estado;}
}
class Repositorio implements Serializable {
    private static final long serialVersionUID=1L;
    final List<Usuario> usuarios=new ArrayList<>(); final List<Medico> medicos=new ArrayList<>();
    final List<Cita> citas=new ArrayList<>(); final List<SolicitudEmergencia> emergencias=new ArrayList<>();
    static Repositorio cargar(String ruta){try(ObjectInputStream in=new ObjectInputStream(new FileInputStream(ruta))){return (Repositorio)in.readObject();}catch(Exception e){Repositorio r=new Repositorio();r.inicializar();return r;}}
    void guardar(String ruta){try(ObjectOutputStream out=new ObjectOutputStream(new FileOutputStream(ruta))){out.writeObject(this);}catch(IOException e){System.out.println("No se pudieron guardar los datos: "+e.getMessage());}}
    void inicializar(){usuarios.add(new Usuario("U1","Paciente Demo","paciente@demo.com","1234",Rol.PACIENTE));usuarios.add(new Usuario("U2","Medico Demo","medico@demo.com","1234",Rol.MEDICO));usuarios.add(new Usuario("U3","Administrador","admin@demo.com","1234",Rol.ADMINISTRADOR));Medico m=new Medico("M1","Dra. Laura Gómez","Medicina general");m.horarios.addAll(List.of("2026-12-15 09:00","2026-12-15 10:00","2026-12-16 11:00"));medicos.add(m);}
}
class ServicioCentroMedico {
    final Repositorio r; ServicioCentroMedico(Repositorio r){this.r=r;}
    Usuario login(String correo,String clave){return r.usuarios.stream().filter(u->u.correo.equalsIgnoreCase(correo)&&u.validarClave(clave)).findFirst().orElse(null);}
    boolean registrar(String n,String c,String p){if(n.isBlank()||c.isBlank()||p.isBlank()||r.usuarios.stream().anyMatch(u->u.correo.equalsIgnoreCase(c)))return false;r.usuarios.add(new Usuario("U"+(r.usuarios.size()+1),n,c,p,Rol.PACIENTE));return true;}
    boolean cita(Usuario p,String mid,String fecha){Medico m=r.medicos.stream().filter(x->x.id.equals(mid)).findFirst().orElse(null);if(p.rol!=Rol.PACIENTE||m==null||!m.horarios.contains(fecha))return false;boolean ocupado=r.citas.stream().anyMatch(x->x.medicoId.equals(mid)&&x.fechaHora.equals(fecha)&&x.estado==EstadoCita.PROGRAMADA);if(ocupado)return false;r.citas.add(new Cita("C"+(r.citas.size()+1),p.id,mid,fecha));return true;}
    boolean cancelar(Usuario p,String id){Cita c=r.citas.stream().filter(x->x.id.equals(id)&&x.pacienteId.equals(p.id)&&x.estado==EstadoCita.PROGRAMADA).findFirst().orElse(null);if(c==null)return false;c.estado=EstadoCita.CANCELADA;return true;}
    boolean emergencia(String n,String tel,String desc){if(n.isBlank()||tel.isBlank()||desc.isBlank())return false;r.emergencias.add(new SolicitudEmergencia("E"+(r.emergencias.size()+1),n,tel,desc));return true;}
    boolean gestionar(String id,String prioridad,EstadoEmergencia estado){SolicitudEmergencia e=r.emergencias.stream().filter(x->x.id.equals(id)).findFirst().orElse(null);if(e==null)return false;e.prioridad=prioridad;e.estado=estado;return true;}
}
public class Aplicacion {
    static final Scanner sc=new Scanner(System.in); static final String ARCHIVO="centro-medico.dat";
    static final Repositorio repo=Repositorio.cargar(ARCHIVO); static final ServicioCentroMedico servicio=new ServicioCentroMedico(repo);
    static String leer(String m){System.out.print(m);return sc.nextLine().trim();}
    public static void main(String[] args){boolean salir=false;System.out.println("SISTEMA DE GESTIÓN - CENTRO MÉDICO MANIZALES");System.out.println("Demo: paciente@demo.com, medico@demo.com o admin@demo.com | clave 1234");while(!salir){System.out.println("\n1 Iniciar sesión | 2 Registrar paciente | 0 Salir");switch(leer("Opción: ")){case "1"->login();case "2"->System.out.println(servicio.registrar(leer("Nombre: "),leer("Correo: "),leer("Clave: "))?"Registro exitoso":"No se pudo registrar");case "0"->{repo.guardar(ARCHIVO);salir=true;}default->System.out.println("Opción no válida");}}repo.guardar(ARCHIVO);}
    static void login(){Usuario u=servicio.login(leer("Correo: "),leer("Clave: "));if(u==null){System.out.println("Credenciales incorrectas");return;}switch(u.rol){case PACIENTE->paciente(u);case MEDICO->medico();case ADMINISTRADOR->admin();}repo.guardar(ARCHIVO);}
    static void paciente(Usuario u){boolean fin=false;while(!fin){System.out.println("\nPACIENTE: "+u.nombre+"\n1 Médicos y horarios  2 Solicitar cita  3 Mis citas  4 Cancelar cita  5 Registrar emergencia  0 Cerrar sesión");switch(leer("Opción: ")){case "1"->listarMedicos();case "2"->{listarMedicos();System.out.println(servicio.cita(u,leer("ID médico: "),leer("Fecha y hora exacta: "))?"Cita registrada":"Horario no disponible o inválido");}case "3"->repo.citas.stream().filter(c->c.pacienteId.equals(u.id)).forEach(System.out::println);case "4"->System.out.println(servicio.cancelar(u,leer("ID de cita: "))?"Cita cancelada":"No se encontró una cita activa propia");case "5"->{System.out.println(servicio.emergencia(u.nombre,leer("Teléfono: "),leer("Descripción: "))?"Solicitud registrada":"Complete los campos");System.out.println("Si es una urgencia real, contacte los servicios oficiales de emergencia o acuda a urgencias.");}case "0"->fin=true;default->System.out.println("Opción no válida");}}}
    static void medico(){System.out.println("AGENDA MÉDICA (demostración)");Medico m=repo.medicos.stream().filter(x->x.id.equals("M1")).findFirst().orElse(null);if(m!=null){System.out.println(m.nombre+" | "+m.especialidad);m.horarios.forEach(h->System.out.println("Horario: "+h));System.out.println("Citas asignadas:");repo.citas.stream().filter(c->c.medicoId.equals(m.id)).forEach(System.out::println);}}
    static void admin(){boolean fin=false;while(!fin){System.out.println("\nADMINISTRADOR\n1 Pacientes 2 Médicos/horarios 3 Agregar médico 4 Agregar horario 5 Citas 6 Emergencias 7 Gestionar emergencia 0 Salir");switch(leer("Opción: ")){case "1"->repo.usuarios.stream().filter(u->u.rol==Rol.PACIENTE).forEach(u->System.out.println(u.id+" "+u.nombre+" "+u.correo));case "2"->listarMedicos();case "3"->repo.medicos.add(new Medico(leer("ID: "),leer("Nombre: "),leer("Especialidad: ")));case "4"->{Medico m=repo.medicos.stream().filter(x->x.id.equals(leer("ID médico: "))).findFirst().orElse(null);if(m!=null)m.horarios.add(leer("Fecha y hora (AAAA-MM-DD HH:MM): "));else System.out.println("Médico no encontrado");}case "5"->repo.citas.forEach(System.out::println);case "6"->repo.emergencias.forEach(System.out::println);case "7"->{String id=leer("ID emergencia: "),p=leer("Prioridad manual (Alta/Media/Baja): ");System.out.println("1 Pendiente 2 En atención 3 Atendida 4 Falsa alarma 5 Cerrada");EstadoEmergencia e=switch(leer("Estado: ")){case "2"->EstadoEmergencia.EN_ATENCION;case "3"->EstadoEmergencia.ATENDIDA;case "4"->EstadoEmergencia.FALSA_ALARMA;case "5"->EstadoEmergencia.CERRADA;default->EstadoEmergencia.PENDIENTE;};System.out.println(servicio.gestionar(id,p,e)?"Actualizada":"ID inexistente");}case "0"->fin=true;default->System.out.println("Opción no válida");}}}
    static void listarMedicos(){repo.medicos.forEach(m->{System.out.println(m.id+" | "+m.nombre+" | "+m.especialidad);m.horarios.forEach(h->System.out.println("  "+h));});}
}
