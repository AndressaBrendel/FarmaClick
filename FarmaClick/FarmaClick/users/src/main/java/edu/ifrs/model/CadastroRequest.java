
package edu.ifrs.model;

public record CadastroRequest(
    String name,
    String email,
    String password
) {}
