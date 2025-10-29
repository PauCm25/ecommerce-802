package com.ecommerce.auth.domain.usecase;

import com.ecommerce.auth.domain.model.Usuario;
import com.ecommerce.auth.domain.model.gateway.EncrypterGateway;
import com.ecommerce.auth.domain.model.gateway.UsuarioGateway;
import lombok.RequiredArgsConstructor;


//logica de negocio
//try catch atrapa los errores del còdigo
//no agregar dependencias ni etiquetas
@RequiredArgsConstructor


public class UsuarioUseCase {
//Guardar,eliminar, buscar (van a ser el caso de uso y sera la logica de negocio)
    // Que se hizo en la interfaces

    //no se puede contectar la BD en la infraestructura
    private final UsuarioGateway usuarioGateway;
    private final EncrypterGateway encrypterGateway;

    public Usuario guardarUsuario(Usuario usuario) {

        //si da error, en los logs aparece ese mensaje
        if (usuario.getEmail() == null && usuario.getPassword() == null) {
            //Arrojar excepciones
            throw new NullPointerException("Ojo con eso manito - guardarUsuario");
        }
        usuario.setPassword(encrypterGateway.encrypt(usuario.getPassword()));
        return usuarioGateway.guardar(usuario);
//        Forma 2
//        String cpasswordEncrypt = encrypterGateway.encrypt(usuario.getPassword());
//        usuario.setPassword(cpasswordEncrypt);


    }

    public void eliminarPorIdUsuario(Long id){
        try{
            usuarioGateway.eliminarPorID(id);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
    }

    public Usuario buscarPorIdUsuario(Long id){
        try {
            return usuarioGateway.buscarPorID(id);
        }catch(Exception e){
            System.out.println(e.getMessage());
            //instanciar objeto. Tipo objeto. Tipo Usuario

            //FORMA 1 DE RETORNAR
            Usuario usuarioVacio = new Usuario();
            return usuarioVacio;

            //FORMA 2 DE RETORNAR
            //return new Usuario();

        }
    }

    public Usuario actualizarUsuario(Usuario usuario) {
        if(usuario.getId() == null) {//se hace por si no encuentra el usuario en la BD
            throw new IllegalArgumentException("El id es obligatorio para actualizar");
    }
    usuario.setPassword(encrypterGateway.encrypt(usuario.getPassword()));
    return usuarioGateway.actualizarUsuario(usuario);
    }



    public Usuario buscarPorEmailUsuario(String email) {
        try {
            return usuarioGateway.buscarPorEmail(email);
        }catch(Exception e){
            throw new IllegalArgumentException("No existe usuario con el email " + email);
        }
    }

    public Usuario login(String email, String password) {
        Usuario usuario = buscarPorEmailUsuario(email);
        if (!encrypterGateway.checkPass(password, usuario.getPassword())) {
            throw new IllegalArgumentException("Contraseña incorrecta");
        }
        return usuario;
    }


}

