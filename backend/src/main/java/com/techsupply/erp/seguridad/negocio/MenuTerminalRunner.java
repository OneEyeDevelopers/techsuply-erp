package com.techsupply.erp.seguridad.negocio;

import com.techsupply.erp.comun.tipos.Secuencia;
import com.techsupply.erp.comun.tipos.SecuenciaRepository;
import com.techsupply.erp.seguridad.datos.UsuarioRepository;
import com.techsupply.erp.seguridad.dominio.Autorizacion;
import com.techsupply.erp.seguridad.dominio.EstadoAutorizacion;
import com.techsupply.erp.seguridad.dominio.TipoUsuario;
import com.techsupply.erp.seguridad.dominio.Usuario;
import java.time.Instant;
import java.util.List;
import java.util.Scanner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("cli")
public class MenuTerminalRunner implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final SecuenciaRepository secuenciaRepository;
    private final Scanner scanner;

    public MenuTerminalRunner(
            UsuarioRepository usuarioRepository,
            SecuenciaRepository secuenciaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.secuenciaRepository = secuenciaRepository;
        this.scanner = new Scanner(System.in);
    }

    @Override
    @Transactional
    public void run(String... args) {
        System.out.println("\n=== TechSupply ERP - Menú de prueba ===");
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            String opcion = leer("Selecciona una opción: ");
            try {
                continuar = ejecutar(opcion);
            } catch (RuntimeException exception) {
                System.out.println("No se pudo completar la operación: "
                        + exception.getMessage());
            }
        }
        System.out.println("Menú finalizado.");
    }

    private boolean ejecutar(String opcion) {
        return switch (opcion) {
            case "1" -> {
                mostrarEstadoConexion();
                yield true;
            }
            case "2" -> {
                listarUsuarios();
                yield true;
            }
            case "3" -> {
                probarSecuencia();
                yield true;
            }
            case "4" -> {
                probarAutorizacion();
                yield true;
            }
            case "5" -> {
                probarBloqueoUsuario();
                yield true;
            }
            case "0" -> false;
            default -> {
                System.out.println("Opción no válida.");
                yield true;
            }
        };
    }

    private void mostrarMenu() {
        System.out.println("""

                1. Verificar conexión y resumen
                2. Listar usuarios
                3. Generar siguiente número de documento
                4. Probar autorización y segregación de funciones
                5. Probar registro de intento fallido
                0. Salir
                """);
    }

    private void mostrarEstadoConexion() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<Secuencia> secuencias = secuenciaRepository.findAll();
        System.out.printf("Conexión JPA activa. Usuarios: %d, secuencias: %d%n",
                usuarios.size(), secuencias.size());
    }

    private void listarUsuarios() {
        List<Usuario> usuarios = usuarioRepository.findAllByOrderByUsernameAsc();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios registrados.");
            return;
        }
        usuarios.forEach(usuario -> System.out.printf(
                "- %s | correo=%s | tipo=%s | activo=%s | intentos=%d%n",
                usuario.getUsername(), usuario.getCorreo(), usuario.getTipo(),
                usuario.isActivo(), usuario.getIntentosFallidos()));
    }

    private void probarSecuencia() {
        List<Secuencia> secuencias = secuenciaRepository.findAllByOrderByTipoDocumentoAsc();
        if (secuencias.isEmpty()) {
            System.out.println("No hay secuencias configuradas.");
            return;
        }
        for (int index = 0; index < secuencias.size(); index++) {
            System.out.printf("%d. %s%n", index + 1, secuencias.get(index).getTipoDocumento());
        }
        int seleccion = leerEntero("Selecciona una secuencia: ");
        if (seleccion < 1 || seleccion > secuencias.size()) {
            System.out.println("Secuencia no válida.");
            return;
        }
        Secuencia secuencia = secuencias.get(seleccion - 1);
        long siguiente = secuencia.siguiente();
        secuenciaRepository.save(secuencia);
        System.out.printf("Siguiente documento: %s%d%n",
                secuencia.getPrefijo() == null ? "" : secuencia.getPrefijo(), siguiente);
    }

    private void probarAutorizacion() {
        List<Usuario> usuarios = usuarioRepository.findAllByOrderByUsernameAsc();
        if (usuarios.size() < 2) {
            System.out.println("Se requieren al menos dos usuarios.");
            return;
        }
        Usuario solicitante = usuarios.get(0);
        Usuario autorizador = usuarios.get(1);
        Autorizacion autorizacion = new Autorizacion(
                com.techsupply.erp.seguridad.dominio.AccionAutorizable.AJUSTE_INVENTARIO,
                "DEMO", 1L, "Prueba desde menú", solicitante);
        autorizacion.autorizar(autorizador);
        System.out.printf("Autorización %s: solicitante=%s, autorizador=%s%n",
                autorizacion.getEstado(), solicitante.getUsername(), autorizador.getUsername());
    }

    private void probarBloqueoUsuario() {
        String username = leer("Username: ");
        Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
        if (usuario == null) {
            System.out.println("Usuario no encontrado.");
            return;
        }
        usuario.registrarIntentoFallido();
        usuarioRepository.save(usuario);
        System.out.printf("Intentos fallidos de %s: %d. Bloqueado: %s%n",
                usuario.getUsername(), usuario.getIntentosFallidos(),
                usuario.estaBloqueado(Instant.now()));
    }

    private String leer(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        try {
            return Integer.parseInt(leer(mensaje));
        } catch (NumberFormatException exception) {
            return -1;
        }
    }
}
