package com.ecommerce.auth.infraestructure.driver_adapter.jpa_repository;

import com.ecommerce.auth.domain.model.Usuario;
import com.ecommerce.auth.domain.model.gateway.UsuarioGateway;
import com.ecommerce.auth.infraestructure.mapper.MapperUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository //indica que la clase almacena, guarda, elimina en la base de datos, tiene sql
//esa clase hace las consultas a la BD

@RequiredArgsConstructor
public class UsuarioDataGatewayImpl implements UsuarioGateway {


    //los final requieren un constructor
    private final MapperUsuario mapperUsuario;
    private final UsuarioDataJpaRepository repository;

    @Override
    public Usuario guardar(Usuario usuario) {
        UsuarioData usuarioData = mapperUsuario.toData(usuario);
        return mapperUsuario.toUsuario(repository.save(usuarioData));
    }

    @Override
    public void eliminarPorID(Long id) {

        try{
            repository.deleteById(id);
        }catch(Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }


    @Override
    public Usuario buscarPorID(Long id) {
        //cada vez q se realice una consulta a la BD se debe capturar cualquier excepcion
        //da un optional que es el obj usuario
        //forma 1
        //se le debe implementar un try catch para el exception
        //var usuarioData = repository.findById(id).get();
        //return mapperUsuario.toUsuario(usuarioData);

        //forma 2
        return repository.findById(id)
                .map(usuarioData -> mapperUsuario.toUsuario(usuarioData))
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    }

    @Override
    public Usuario actualizarUsuario(Usuario usuario) {
        //se valida si el usuario existe o no existe
        //primero mapear el usuario
        // JPA recibe entidades
        UsuarioData usuarioData = mapperUsuario.toData(usuario);

        if (!repository.existsById(usuario.getId())) {
           throw new RuntimeException("Usuario con Id " + usuario.getId() + "no existe");
        }
        //sirve para guardar y actualizar. si no hay ID, crea. Si existe, actualiza
        return mapperUsuario.toUsuario(repository.save(usuarioData));

    }

    @Override
    public Usuario buscarPorEmail(String email){
        return repository.findByEmail(email)
                .map(usuarioData -> mapperUsuario.toUsuario(usuarioData))
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    }
}
