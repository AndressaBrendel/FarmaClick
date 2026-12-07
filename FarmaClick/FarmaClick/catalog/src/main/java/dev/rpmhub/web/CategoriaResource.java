
package dev.rpmhub.web;

import dev.rpmhub.model.Categoria;

import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/categorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoriaResource {

    @GET
    public Response listar() {
        return Response.ok(Categoria.listAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Categoria categoria = Categoria.findById(id);

        if (categoria == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(categoria).build();
    }

    @POST
    @Transactional
    @RolesAllowed("ADMIN")
    public Response cadastrar(Categoria categoria) {

        if (categoria == null || categoria.getNome() == null
                || categoria.getNome().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("O nome da categoria é obrigatório.")
                    .build();
        }

        categoria.persist();

        return Response.status(Response.Status.CREATED)
                .entity(categoria)
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @RolesAllowed("ADMIN")
    public Response atualizar(
            @PathParam("id") Long id,
            Categoria dados) {

        if (dados == null || dados.getNome() == null
                || dados.getNome().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("O nome da categoria é obrigatório.")
                    .build();
        }

        Categoria categoria = Categoria.findById(id);

        if (categoria == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        categoria.setNome(dados.getNome());
        categoria.setDescricao(dados.getDescricao());

        return Response.ok(categoria).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("ADMIN")
    public Response excluir(@PathParam("id") Long id) {
        boolean excluido = Categoria.deleteById(id);

        if (!excluido) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.noContent().build();
    }
}
