
package dev.rpmhub.web;

import dev.rpmhub.model.Medicamento;
import dev.rpmhub.model.Categoria;

import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/medicamentos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MedicamentosResource {

    @GET
    public Response listar() {
        return Response.ok(Medicamento.listAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Medicamento medicamento = Medicamento.findById(id);

        if (medicamento == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(medicamento).build();
    }

    @GET
    @Path("/buscar")
    public Response buscarPorNome(@QueryParam("nome") String nome) {

        if (nome == null || nome.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Informe o nome do medicamento.")
                    .build();
        }

        return Response.ok(
                Medicamento.find("LOWER(nome) LIKE LOWER(?1)",
                        "%" + nome + "%").list()
        ).build();
    }

    @GET
    @Path("/categoria/{id}")
    public Response buscarPorCategoria(@PathParam("id") Long id) {

        Categoria categoria = Categoria.findById(id);

        if (categoria == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(
                Medicamento.find("categoria", categoria).list()
        ).build();
    }

    @POST
    @Transactional
    @RolesAllowed("ADMIN")
    public Response cadastrar(Medicamento medicamento) {

        if (medicamento.getCategoria() != null) {
            Categoria categoria = Categoria.findById(
                    medicamento.getCategoria().getId()
            );

            if (categoria == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Categoria não encontrada.")
                        .build();
            }

            medicamento.setCategoria(categoria);
        }

        medicamento.persist();

        return Response.status(Response.Status.CREATED)
                .entity(medicamento)
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @RolesAllowed("ADMIN")
    public Response atualizar(
            @PathParam("id") Long id,
            Medicamento dados) {

        Medicamento medicamento = Medicamento.findById(id);

        if (medicamento == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        medicamento.setNome(dados.getNome());
        medicamento.setDescricao(dados.getDescricao());
        medicamento.setPreco(dados.getPreco());
        medicamento.setQuantidadeEstoque(dados.getQuantidadeEstoque());

        if (dados.getCategoria() != null) {
            Categoria categoria = Categoria.findById(
                    dados.getCategoria().getId()
            );

            if (categoria == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Categoria não encontrada.")
                        .build();
            }

            medicamento.setCategoria(categoria);
        }

        return Response.ok(medicamento).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("ADMIN")
    public Response excluir(@PathParam("id") Long id) {

        boolean excluido = Medicamento.deleteById(id);

        if (!excluido) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.noContent().build();
    }
}
