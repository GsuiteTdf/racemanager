package com.racemanager.api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.racemanager.api.usuario.Rol;
import com.racemanager.api.usuario.RolRepository;
import com.racemanager.api.usuario.Usuario;
import com.racemanager.api.usuario.UsuarioRepository;

/**
 * Crea el primer administrador a partir de variables de entorno, sin guardar credenciales
 * en Git: {@code RACEMANAGER_ADMIN_EMAIL} y {@code RACEMANAGER_ADMIN_PASSWORD} (mínimo 12
 * caracteres). Si el usuario ya existe no lo modifica. Sin variables, no hace nada.
 */
@Component
@Order(2)
public class AdministradorInicial implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdministradorInicial.class);
    private static final int LONGITUD_MINIMA = 12;

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdministradorInicial(UsuarioRepository usuarios, RolRepository roles, PasswordEncoder encoder,
            @Value("${racemanager.admin-inicial.email:}") String email,
            @Value("${racemanager.admin-inicial.password:}") String password) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
        this.email = email == null ? "" : email.trim();
        this.password = password == null ? "" : password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isEmpty() || password.isEmpty()) {
            return;
        }
        if (password.length() < LONGITUD_MINIMA || password.length() > 72) {
            LOG.warn("RACEMANAGER_ADMIN_PASSWORD debe tener entre {} y 72 caracteres: no se crea el administrador",
                LONGITUD_MINIMA);
            return;
        }
        if (usuarios.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }
        Rol admin = roles.findByCodigo(Rol.ADMIN)
            .orElseGet(() -> roles.save(new Rol(Rol.ADMIN, "Administrador")));
        Usuario usuario = new Usuario(email, encoder.encode(password), "Administrador");
        usuario.agregarRol(admin);
        usuarios.save(usuario);
        LOG.info("Administrador inicial creado");
    }
}
