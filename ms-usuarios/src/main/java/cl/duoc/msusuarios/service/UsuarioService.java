package cl.duoc.msusuarios.service;

import cl.duoc.msusuarios.dto.ActualizarPerfilRequest;
import cl.duoc.msusuarios.dto.CodigoRecuperacionResponse;
import cl.duoc.msusuarios.dto.LoginRequest;
import cl.duoc.msusuarios.dto.RegistroRequest;
import cl.duoc.msusuarios.dto.RestablecerPasswordRequest;
import cl.duoc.msusuarios.dto.SolicitarCodigoRequest;
import cl.duoc.msusuarios.dto.UsuarioResponse;
import cl.duoc.msusuarios.exception.CredencialesInvalidasException;
import cl.duoc.msusuarios.exception.RecursoNoEncontradoException;
import cl.duoc.msusuarios.exception.ReglaNegocioException;
import cl.duoc.msusuarios.model.Usuario;
import cl.duoc.msusuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MINUTOS_VALIDEZ_CODIGO = 10;

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    // Compara la contraseña escrita con el hash guardado.
    // Se usa el mismo mensaje para correo y contraseña, así no se revela qué correos existen.
    public UsuarioResponse login(LoginRequest request) {
        Usuario usuario = repository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos");
        }
        return UsuarioResponse.desde(usuario);
    }

    public UsuarioResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + email);
        }
        Usuario nuevo = new Usuario(
                request.nombre().trim(),
                email,
                passwordEncoder.encode(request.password()),
                request.rol()
        );
        return UsuarioResponse.desde(repository.save(nuevo));
    }

    // Modificar perfil: nombre y correo; la contraseña solo cambia si se envía la actual correcta
    public UsuarioResponse actualizarPerfil(Long id, ActualizarPerfilRequest request) {
        Usuario usuario = buscarPorId(id);
        String email = request.email().trim().toLowerCase();

        if (!email.equals(usuario.getEmail()) && repository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + email);
        }

        boolean cambiaPassword = request.nuevaPassword() != null && !request.nuevaPassword().isBlank();
        if (cambiaPassword) {
            if (request.passwordActual() == null
                    || !passwordEncoder.matches(request.passwordActual(), usuario.getPasswordHash())) {
                throw new ReglaNegocioException("La contraseña actual no es correcta");
            }
            if (request.nuevaPassword().length() < 6) {
                throw new ReglaNegocioException("La nueva contraseña debe tener al menos 6 caracteres");
            }
            usuario.setPasswordHash(passwordEncoder.encode(request.nuevaPassword()));
        }

        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        return UsuarioResponse.desde(repository.save(usuario));
    }

    // Recuperación, paso 1: genera un código de 6 dígitos que vence en 10 minutos.
    // Se guarda solo su hash. Sin servidor de correo, el código se devuelve para la demostración.
    public CodigoRecuperacionResponse solicitarCodigo(SolicitarCodigoRequest request) {
        String email = request.email().trim().toLowerCase();
        Usuario usuario = repository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay una cuenta con el correo " + email));

        String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
        usuario.setCodigoRecuperacionHash(passwordEncoder.encode(codigo));
        usuario.setCodigoRecuperacionVence(LocalDateTime.now().plusMinutes(MINUTOS_VALIDEZ_CODIGO));
        repository.save(usuario);

        return new CodigoRecuperacionResponse(
                "Código generado. En producción se enviaría por correo a " + email + ".",
                codigo
        );
    }

    // Recuperación, paso 2: valida el código y cambia la contraseña
    public void restablecerPassword(RestablecerPasswordRequest request) {
        String email = request.email().trim().toLowerCase();
        Usuario usuario = repository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay una cuenta con el correo " + email));

        if (usuario.getCodigoRecuperacionHash() == null
                || usuario.getCodigoRecuperacionVence() == null
                || LocalDateTime.now().isAfter(usuario.getCodigoRecuperacionVence())) {
            throw new ReglaNegocioException("El código venció o no fue solicitado");
        }
        if (!passwordEncoder.matches(request.codigo(), usuario.getCodigoRecuperacionHash())) {
            throw new ReglaNegocioException("El código no es correcto");
        }

        usuario.setPasswordHash(passwordEncoder.encode(request.nuevaPassword()));
        usuario.setCodigoRecuperacionHash(null);
        usuario.setCodigoRecuperacionVence(null);
        repository.save(usuario);
    }

    private Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + id));
    }
}
