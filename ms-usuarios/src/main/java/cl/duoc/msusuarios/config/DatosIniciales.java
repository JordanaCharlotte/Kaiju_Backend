package cl.duoc.msusuarios.config;

import cl.duoc.msusuarios.model.Rol;
import cl.duoc.msusuarios.model.Usuario;
import cl.duoc.msusuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


// Usuarios ficticios de prueba, uno por cada perfil del caso Kaiju (solo la primera vez)
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DatosIniciales(UsuarioRepository repository, PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Crea los 4 usuarios de prueba (uno por rol) si todavía no existen.
    // Se revisa uno por uno para que una base antigua reciba el usuario del rol nuevo.
    @Override
    public void run(String... args) {
        // Una base creada antes del rol AUDITOR tiene la columna "rol" limitada a los 3 roles antiguos.
        // Se pasa a texto para que acepte el rol nuevo (si ya es texto, no cambia nada).
        jdbcTemplate.execute("ALTER TABLE usuarios ALTER COLUMN rol SET DATA TYPE VARCHAR(30)");

        crearSiNoExiste("Administrador Kaiju", "admin@kaiju.cl", "admin123", Rol.ADMINISTRADOR);
        crearSiNoExiste("Vendedor Kaiju", "vendedor@kaiju.cl", "vendedor123", Rol.VENDEDOR);
        crearSiNoExiste("Encargado Inventario", "inventario@kaiju.cl", "inventario123", Rol.ENCARGADO_INVENTARIO);
        crearSiNoExiste("Auditor Kaiju", "auditor@kaiju.cl", "auditor123", Rol.AUDITOR);
    }

    private void crearSiNoExiste(String nombre, String email, String password, Rol rol) {
        if (!repository.existsByEmail(email)) {
            repository.save(new Usuario(nombre, email, passwordEncoder.encode(password), rol));
        }
    }
}
