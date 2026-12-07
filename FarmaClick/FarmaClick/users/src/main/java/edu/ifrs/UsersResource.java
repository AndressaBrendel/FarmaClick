
package edu.ifrs;

import java.util.List;
import java.util.Set;

import org.eclipse.microprofile.jwt.Claims;
import org.eclipse.microprofile.jwt.JsonWebToken;

import edu.ifrs.model.CadastroRequest;
import edu.ifrs.model.LoginRequest;
import edu.ifrs.model.User;
import edu.ifrs.model.UserResponse;
import edu.ifrs.service.UsuarioService;
import io.smallrye.jwt.build.Jwt;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/users")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class UsersResource {

    private static final String ISSUER = "users";

    @Inject
    UsuarioService usuarioService;

    @Inject
    JsonWebToken jwt;

    @POST
    @Path("/register")
    @PermitAll
    public UserResponse cadastrar(CadastroRequest request) {
        return usuarioService.cadastrar(request);
    }

    @POST
    @Path("/login")
    @PermitAll
    public TokenResponse login(LoginRequest request) {

        User user = usuarioService.autenticar(
            request.email(),
            request.password()
        );

        String token = Jwt.issuer(ISSUER)
            .upn(user.getEmail())
            .groups(Set.of(user.getRole()))
            .claim(Claims.email, user.getEmail())
            .claim("userId", user.id)
            .sign();

        return new TokenResponse(token);
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"CLIENTE", "ADMIN"})
    public UserResponse buscar(@PathParam("id") Long id) {

        if (!jwt.getGroups().contains("ADMIN")) {
            Object userIdClaim = jwt.getClaim("userId");

            if (userIdClaim == null
                    || !Long.valueOf(id).equals(
                        Long.valueOf(userIdClaim.toString()))) {
                throw new ForbiddenException(
                    "Você não tem permissão para consultar este usuário."
                );
            }
        }

        return usuarioService.buscarPorId(id);
    }

    @GET
    @RolesAllowed("ADMIN")
    public List<UserResponse> listar() {
        return usuarioService.listar();
    }

    public record TokenResponse(String token) {}
}

