package cl.duoc.msusuarios.dto;

// Respuesta del paso 1. En producción el código se enviaría por correo;
// como el proyecto no tiene servidor de correo, se devuelve para la demostración.
public record CodigoRecuperacionResponse(String mensaje, String codigoDemo) {
}
