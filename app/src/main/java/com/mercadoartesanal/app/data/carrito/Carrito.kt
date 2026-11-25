package com.mercadoartesanal.app.data.carrito

import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.ProductoDetalle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ItemCarrito(
    val productoId: Long,
    val slug: String,
    val nombre: String,
    val precio: Double,
    val cantidad: Int,
    val imagen: String?,
    val productorId: Long,
    val nombreTaller: String,
    val stock: Int?,
) {
    val subtotal: Double get() = precio * cantidad
}

/**
 * Carrito de compras (las mismas reglas que src/stores/carrito.ts de la web):
 *  - Solo productos de precio fijo.
 *  - Todos los productos deben ser del MISMO taller (la API crea un pedido por taller).
 *  - No se puede pasar del stock.
 * Las funciones regresan null si todo salió bien, o el mensaje de error.
 */
class Carrito {

    private val _items = MutableStateFlow<List<ItemCarrito>>(emptyList())
    val items: StateFlow<List<ItemCarrito>> = _items.asStateFlow()

    fun agregar(producto: ProductoDetalle, cantidad: Int): String? {
        if (producto.modoVenta != ModoVenta.FIJO) {
            return "Este producto es de precio a tratar: consúltalo por WhatsApp."
        }
        if (cantidad < 1) return "La cantidad debe ser al menos 1."

        val actuales = _items.value
        val primero = actuales.firstOrNull()
        if (primero != null && primero.productorId != producto.productor.id) {
            return "Tu carrito tiene productos de \"${primero.nombreTaller}\". Cada compra es con un solo " +
                    "taller: termina esa compra o vacía el carrito para agregar productos de " +
                    "\"${producto.productor.nombreTaller}\"."
        }

        val existente = actuales.find { it.productoId == producto.id }
        val nuevaCantidad = (existente?.cantidad ?: 0) + cantidad
        if (producto.stock != null && nuevaCantidad > producto.stock) {
            return "Solo hay ${producto.stock} disponibles de este producto."
        }

        val imagen = producto.imagenes?.let { lista -> (lista.find { it.esPrincipal } ?: lista.firstOrNull())?.url }
        val item = ItemCarrito(
            productoId = producto.id,
            slug = producto.slug,
            nombre = producto.nombre,
            precio = producto.precio,
            cantidad = nuevaCantidad,
            imagen = imagen,
            productorId = producto.productor.id,
            nombreTaller = producto.productor.nombreTaller,
            stock = producto.stock,
        )
        _items.update { lista ->
            if (existente == null) lista + item
            else lista.map { if (it.productoId == producto.id) item else it }
        }
        return null
    }

    fun cambiarCantidad(productoId: Long, cantidad: Int): String? {
        val item = _items.value.find { it.productoId == productoId } ?: return "El producto no está en el carrito."
        if (cantidad < 1) {
            quitar(productoId)
            return null
        }
        if (item.stock != null && cantidad > item.stock) {
            return "Solo hay ${item.stock} disponibles de este producto."
        }
        _items.update { lista -> lista.map { if (it.productoId == productoId) it.copy(cantidad = cantidad) else it } }
        return null
    }

    fun quitar(productoId: Long) {
        _items.update { lista -> lista.filterNot { it.productoId == productoId } }
    }

    fun vaciar() {
        _items.value = emptyList()
    }
}