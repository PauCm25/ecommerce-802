package com.ecommerce.catalogo.domain.usecase;

import com.ecommerce.catalogo.domain.exception.*;
import com.ecommerce.catalogo.domain.model.Carrito;
import com.ecommerce.catalogo.domain.model.ItemCarrito;
import com.ecommerce.catalogo.domain.model.Producto;
import com.ecommerce.catalogo.domain.model.gateway.CarritoGateway;
import com.ecommerce.catalogo.domain.model.gateway.UsuarioGateway;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class CarritoUseCase {

    private final CarritoGateway carritoGateway;
    private final ProductoUseCase productoUseCase;
    private final UsuarioGateway usuarioGateway;
    private final ItemCarritoUseCase itemCarritoUseCase;

    public Carrito agregarProductoAlCarrito(Long usuarioId, ItemCarrito itemCarrito) {


        if (!usuarioGateway.usuarioExiste(usuarioId)) {
            throw new UsuarioNoEncontradoException("Usuario no encontrado con ID: " + usuarioId);
        }

        Producto producto = productoUseCase.consultarProducto(itemCarrito.getProductoId());

        itemCarrito.setNombreProducto(producto.getNombre());
        itemCarrito.setPrecioUnitario(producto.getPrecio());
        itemCarrito.setSubtotal(producto.getPrecio() * itemCarrito.getCantidad());

        Carrito carrito = carritoGateway.buscarPorUsuarioId(usuarioId);
        if (carrito == null) {
            carrito = new Carrito();
            carrito.setUsuarioId(usuarioId);
            carrito.setItems(new ArrayList<>());
        }

        carrito = itemCarritoUseCase.agregarOActualizarItem(carrito, itemCarrito);
        return carritoGateway.guardar(carrito);
    }

    public Carrito verCarrito(Long usuarioId) {
        return carritoGateway.buscarPorUsuarioId(usuarioId);
    }

    public void vaciarCarrito(Long carritoId) {
        boolean existe = carritoGateway.existsById(carritoId);
        if (!existe) {
            throw new CarritoNoFoundException("No se puede vaciar el carrito porque no existe. ID: " + carritoId);
        }

        carritoGateway.eliminarCarrito(carritoId);
    }

    public Carrito eliminarProductoDelCarrito(Long usuarioId, Long productoId) {
        Carrito carrito = carritoGateway.buscarPorUsuarioId(usuarioId);
        if (carrito == null) {
            throw new CarritoNoFoundException("Carrito no encontrado para el usuario ID: " + usuarioId);
        }

        carrito = itemCarritoUseCase.eliminarItem(carrito, productoId);
        return carritoGateway.guardar(carrito);
    }

    //String porque debe retornar un mensaje textual
    public String venderCarrito(Long usuarioId) {
        Carrito carrito = carritoGateway.buscarPorUsuarioId(usuarioId);
        //valida el carrito, verifica si el usuario tiene un carrito activo
        if(carrito == null) {
            //manda la excepción si el carrito no existe o no se encuentra
            throw new CarritoNoFoundException("No hay carrito activo para el usuario ID: " + usuarioId);
        }

        //extrae los productos que estan dentro del carrito
        List<ItemCarrito> items = carrito.getItems();
        //verifica que el carrito tenga productos
        if (items == null || items.isEmpty()) { //verifica la lista no fue inicializada. (IsEmpty)= verifica si la lista existe pero no tiene elementos
            //carrito sin productos
            throw new CarritoVacioException("El carrito está vacío. No hay productos para comprar.");
        }

        //stream convierte la lista en un flujo
        items.stream()
                //transoforma cada itemcarritto en un producto actualizado, dentro del map (consulta el producto id)
                .map(item -> {
                    // Validación de cantidad nula
                    if (item.getCantidad() == null) {
                        //existe el producto pero el producto no contiene cantidad
                        throw new CantidadNulaException("La cantidad del producto con ID " + item.getProductoId() + " no puede ser nula.");
                    }

                    // Validación de cantidad negativa o cero
                    if (item.getCantidad() <= 0) {
                        //cuando la cantidad de los productos es menor a 0
                        throw new CantidadNegativaException("La cantidad del producto con ID " + item.getProductoId() + " debe ser mayor que cero.");
                    }

                    // Consulta del producto
                    Producto producto = productoUseCase.consultarProducto(item.getProductoId());

                    if (producto == null) {
                        //producto no existe
                        throw new ProductoNoEncontradoException("Producto no encontrado con ID: " + item.getProductoId());
                    }

                    if (producto.getStock() <= 0) {
                        //producto con stock menor a 0
                        throw new ProductoSinStockException("El producto '" + producto.getNombre() + "' no tiene stock disponible.");
                    }

                    if (producto.getStock() < item.getCantidad()) {
                        throw new ProductoStockInsuficienteException("Stock insuficiente para el producto: " + producto.getNombre());
                    }

                    // Actualiza el stock
                    //resta la cantidad comprada al stock actual
                    producto.setStock(producto.getStock() - item.getCantidad());
                    //retorna el producto actualizado
                    return producto;
                })
                .forEach(productoUseCase::actualizarProducto);//aplica la funcion de actualizar el producto y el stcok

        carritoGateway.eliminarCarrito(carrito.getIdCarrito());
        //el carrito ya fue vendido
        return "Compra realizada con éxito. Se vendieron " + items.size() + " productos.";
    }



}
