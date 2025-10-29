package com.ecommerce.auth.infraestructure.entry_points;

import com.ecommerce.auth.domain.model.Usuario;
import com.ecommerce.auth.domain.model.gateway.UsuarioGateway;
import com.ecommerce.auth.domain.usecase.UsuarioUseCase;
import com.ecommerce.auth.infraestructure.driver_adapter.jpa_repository.UsuarioData;
import com.ecommerce.auth.infraestructure.mapper.MapperUsuario;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController //indica que esta clase es un controlador, y se van a crear APIs que se van a exponer
@RequestMapping("/api/ecommerce/usuario") //parametrizar URLs
@RequiredArgsConstructor //crea constructores
public class UsuarioController {

    //disparador
    //las APIs las consume el front
    //El front va conectado a un botòn
    //el boton consume la api

    private final UsuarioUseCase usuarioUseCase;
    private final MapperUsuario mapperUsuario;

    @PostMapping("/save")
    public ResponseEntity<Usuario> saveUsuario(@RequestBody UsuarioData usuarioData) {
        //responseEntity es un tipo de obj que devuelve un statuscode
        //engloba el usuario y devuelve usuario y metadata
        //da el HttpStatusCode (son codigos que se deben devolver al consumir una API)
        //400 es error del usuario - 500 es error del programador
        //requestbody hace el mapeo. convierte el contenido de la peticion http


        //se debe pasar primero por los casos de uso
        Usuario usuario=mapperUsuario.toUsuario(usuarioData);
        Usuario usuarioValidadoGuardado = usuarioUseCase.guardarUsuario(usuario);


        if (usuarioValidadoGuardado.getId() != null){
            return new ResponseEntity<>(usuarioValidadoGuardado, HttpStatus.OK);
        }
        return new ResponseEntity<>(usuarioValidadoGuardado, HttpStatus.CONFLICT);
    }

    @GetMapping("/{id}")
    //que pase el obj por la URL, y no por un body
    public ResponseEntity<Usuario> findByIdUsuario(@PathVariable Long id){

        Usuario usuarioValidadoEncontrado = usuarioUseCase.buscarPorIdUsuario(id);
        if (usuarioValidadoEncontrado.getId() != null){
            return new ResponseEntity<>(usuarioValidadoEncontrado, HttpStatus.OK);
        }
        return new ResponseEntity<>(usuarioValidadoEncontrado, HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    //que pase el obj por la URL, y no por un body
    public ResponseEntity<String> deleteByIdUsuario(@PathVariable Long id){
        try {
            usuarioUseCase.eliminarPorIdUsuario(id);
            //siempre se debe retornar un HTTP status
            return ResponseEntity.ok().body("Usuario eliminado exitosamente");
        }catch (Exception e){
            return ResponseEntity.notFound().build();
        }

    }

    @PutMapping("/update")
    public ResponseEntity<Usuario> updateUsuario(@RequestBody UsuarioData usuarioData) {
        try {
            Usuario usuario=mapperUsuario.toUsuario(usuarioData);
            Usuario usuarioValidadoActualizado = usuarioUseCase.actualizarUsuario(usuario);
            return new ResponseEntity<>(usuarioValidadoActualizado, HttpStatus.OK);
        } catch (Exception error) {
            //los constructores son para instanciar los objetos
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping ("/login")
    public ResponseEntity<Usuario> login(@RequestBody UsuarioData usuarioData){
        try {
            Usuario usuario = mapperUsuario.toUsuario(usuarioData);
            Usuario usuarioValidadoLogin = usuarioUseCase.login(usuario.getEmail(), usuario.getPassword());
            return ResponseEntity.ok(usuarioValidadoLogin);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
