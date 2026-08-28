package com.squad13.apimonolito.DTO.auth.res;

import com.squad13.apimonolito.models.user.Papel;
import com.squad13.apimonolito.models.user.Usuario;

public record MeUserDTO(
        Long id,
        String name,
        String email,
        Papel papel
) {

    public static MeUserDTO from(Usuario user) {
        return new MeUserDTO(
                user.getId(),
                user.getNome(),
                user.getEmail(),
                user.getPapel()
        );
    }
}
