package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.MetodoPagoVisible;
import com.alegrateperu.backend.entity.enums.MonedaCodigo;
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
public class DonacionCreateRequest {

    @NotNull(message = "El ID de la causa es obligatorio")
    private Long causaId;

    @NotBlank(message = "El nombre del donante es obligatorio")
    @Size(max = 120, message = "El nombre del donante no puede exceder 120 caracteres")
    private String nombreDonante;

    @NotBlank(message = "El correo del donante es obligatorio")
    @Email(message = "El correo del donante debe tener un formato válido")
    @Size(max = 150, message = "El correo del donante no puede exceder 150 caracteres")
    private String correoDonante;

    @Pattern(regexp = "^$|^[0-9]{9}$", message = "El teléfono debe tener exactamente 9 dígitos")
    private String telefonoDonante;

    @Size(max = 500, message = "El mensaje no puede exceder 500 caracteres")
    private String mensaje;

    private Boolean esAnonimo;

    @NotNull(message = "La moneda es obligatoria")
    private MonedaCodigo moneda;

    @NotNull(message = "El monto bruto es obligatorio")
    @DecimalMin(value = "1.00", message = "El monto bruto mínimo es 1.00")
    private BigDecimal montoBruto;

    @NotNull(message = "El método de pago es obligatorio")
    private MetodoPagoVisible metodoPagoVisible;

    @Size(max = 500, message = "La URL del comprobante no puede exceder 500 caracteres")
    private String urlComprobante;
}
