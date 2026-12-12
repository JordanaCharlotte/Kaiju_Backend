package cl.duoc.msusuarios.model;

// Perfiles del caso Kaiju
public enum Rol {
    ADMINISTRADOR,
    VENDEDOR,
    ENCARGADO_INVENTARIO,
    AUDITOR          // solo consulta: ve inventario, historial y alertas, no modifica nada
}
