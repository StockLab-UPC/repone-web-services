package pe.stocklab.repone.shared.error;

/** Single error format returned by every microservice. */
public record ErrorResponse(String code, String message, String correlationId) {}
