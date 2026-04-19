package com.erp.fabrika.dto;

import com.erp.fabrika.entity.RoleName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Kullanici adi bos olamaz.")
    @Size(min = 3, max = 64, message = "Kullanici adi 3 ile 64 karakter arasinda olmalidir.")
    private String username;

    @NotBlank(message = "Sifre bos olamaz.")
    @Size(min = 8, max = 128, message = "Sifre en az 8 karakter olmalidir.")
    private String password;

    @NotEmpty(message = "En az bir rol secilmelidir.")
    private Set<@NotNull(message = "Rol null olamaz.") RoleName> roles;
}
