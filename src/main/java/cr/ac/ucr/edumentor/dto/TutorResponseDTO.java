package cr.ac.ucr.edumentor.dto;

import cr.ac.ucr.edumentor.entity.Usuario;

// Lo que cualquier usuario puede ver de un tutor: sin correo ni carné
public record TutorResponseDTO(
        Long id,
        String nombre,
        String apellido,
        Double promedioCalificacion,
        Integer totalEvaluaciones
) {
    public static TutorResponseDTO desde(Usuario usuario) {
        return new TutorResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getPromedioCalificacion(),
                usuario.getTotalEvaluaciones()
        );
    }
}
