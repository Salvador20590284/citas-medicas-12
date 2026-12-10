package com.salvador.auth.services;

import com.salvador.auth.dto.UsuarioRequest;
import com.salvador.auth.dto.UsuarioResponse;
import com.salvador.auth.dto.UsuarioUpdateRequest;

import java.util.Set;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse actualizar(String username, UsuarioUpdateRequest request);

    void eliminar(String username);
}
