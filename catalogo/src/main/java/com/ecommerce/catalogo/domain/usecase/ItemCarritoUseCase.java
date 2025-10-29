package com.ecommerce.catalogo.domain.usecase;

import com.ecommerce.catalogo.domain.exception.CantidadNegativaException;
import com.ecommerce.catalogo.domain.exception.CantidadNulaException;
import com.ecommerce.catalogo.domain.model.Carrito;
import com.ecommerce.catalogo.domain.model.ItemCarrito;

import java.util.Optional;

public class ItemCarritoUseCase {


    public Carrito agregarOActualizarItem(Carrito carrito, ItemCarrito nuevoItem) {
        Optional<ItemCarrito> existente = carrito.getItems().stream()
                //busca el item que tenga el mismo productoId
                .filter(item -> item.getProductoId().equals(nuevoItem.getProductoId()))
                //devuelve el primero que coincida
                .findFirst();
        //si el producto esta en el carrito actualiza la cantidad sumando la nueva
        if (existente.isPresent()) {
            ItemCarrito item = existente.get();
            item.setCantidad(item.getCantidad() + nuevoItem.getCantidad());
            //se calcula el subtotal
            item.setSubtotal(item.getCantidad() * item.getPrecioUnitario());
        } else {
            //agrega el nuevo producto
            //si no existe calcula el subtotal y agrega la lista
            nuevoItem.setSubtotal(nuevoItem.getCantidad() * nuevoItem.getPrecioUnitario());
            carrito.getItems().add(nuevoItem);
        }
        //recorre los item y suma los subtotales
        double total = carrito.getItems().stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
        carrito.setPrecioTotal(total);

        return carrito;
    }
    //elimina el producto del carrito por el ID
    public Carrito eliminarItem(Carrito carrito, Long productoId) {
        carrito.getItems().removeIf(item -> item.getProductoId().equals(productoId));
        //asegura que el total refleje el nuevo estado del carrito
        double total = carrito.getItems().stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
        carrito.setPrecioTotal(total);

        return carrito;
    }
}
