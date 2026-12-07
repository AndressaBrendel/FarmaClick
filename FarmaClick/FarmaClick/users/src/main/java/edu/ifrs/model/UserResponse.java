
package edu.ifrs.model;

public record UserResponse(
    Long id,
    String name,
    String email,
    String role
) {
    public static UserResponse from(User user) {
        return new UserResponse(
            user.id,
            user.getName(),
            user.getEmail(),
            user.getRole()
        );
    }
}
