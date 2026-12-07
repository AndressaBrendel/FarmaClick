
package edu.ifrs.service;

import java.util.List;

import edu.ifrs.model.CadastroRequest;
import edu.ifrs.model.User;
import edu.ifrs.model.UserResponse;
import edu.ifrs.security.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class UsuarioService {

    @Transactional
    public UserResponse cadastrar(CadastroRequest request) {

        if (request == null
                || request.name() == null
                || request.email() == null
                || request.password() == null
                || request.name().isBlank()
                || request.email().isBlank()
                || request.password().length() < 6) {
            throw new BadRequestException("Dados de cadastro inválidos");
        }

        String email = request.email().trim().toLowerCase();

        if (User.find("email", email).firstResult() != null) {
            throw new WebApplicationException(
                "Este e-mail já está cadastrado",
                409
            );
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(PasswordHasher.hash(request.password()));
        user.setRole("CLIENTE");

        user.persist();

        return UserResponse.from(user);
    }

    public User autenticar(String email, String password) {

        if (email == null || password == null
                || email.isBlank() || password.isBlank()) {
            throw new BadRequestException("Informe e-mail e senha");
        }

        User user = User.find(
            "email",
            email.trim().toLowerCase()
        ).firstResult();

        if (user == null
                || !PasswordHasher.verify(password, user.getPassword())) {
            throw new WebApplicationException(
                "E-mail ou senha inválidos",
                401
            );
        }

        return user;
    }

    public UserResponse buscarPorId(Long id) {

        User user = User.findById(id);

        if (user == null) {
            throw new NotFoundException("Usuário não encontrado");
        }

        return UserResponse.from(user);
    }

    public List<UserResponse> listar() {
        return User.<User>listAll()
            .stream()
            .map(UserResponse::from)
            .toList();
    }
}
