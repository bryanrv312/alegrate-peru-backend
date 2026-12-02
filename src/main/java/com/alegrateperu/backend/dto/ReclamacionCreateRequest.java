package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.TipoSolicitudReclamo;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReclamacionCreateRequest {

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100, message = "Los nombres no pueden exceder 100 caracteres")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100, message = "Los apellidos no pueden exceder 100 caracteres")
    private String apellidos;

    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "^[0-9]{8}$", message = "El DNI debe tener exactamente 8 dígitos")
    private String dni;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo debe tener un formato válido")
    @Size(max = 150, message = "El correo no puede exceder 150 caracteres")
    private String correo;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^[0-9]{9}$", message = "El teléfono debe tener exactamente 9 dígitos")
    private String telefono;

    private Boolean esMayorEdad;

    @Size(max = 150, message = "El nombre del apoderado no puede exceder 150 caracteres")
    private String nombreApoderado;

    @NotNull(message = "El tipo de solicitud es obligatorio")
    private TipoSolicitudReclamo tipoSolicitud;

    @Size(max = 100, message = "El código de referencia no puede exceder 100 caracteres")
    private String codigoReferencia;

    @DecimalMin(value = "0.00", message = "El monto reclamado no puede ser negativo")
    private BigDecimal montoReclamadoPen;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no puede exceder 150 caracteres")
    private String titulo;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    @NotBlank(message = "El pedido es obligatorio")
    private String pedido;

    @NotNull(message = "Debe aceptar la política de privacidad")
    @AssertTrue(message = "Debe aceptar la política de privacidad")
    private Boolean aceptaPrivacidad;
}
