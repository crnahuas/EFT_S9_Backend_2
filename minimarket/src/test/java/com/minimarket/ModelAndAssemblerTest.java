package com.minimarket;

import com.minimarket.assembler.CategoriaModelAssembler;
import com.minimarket.assembler.DetalleVentaModelAssembler;
import com.minimarket.assembler.VentaModelAssembler;
import com.minimarket.dto.DeletedResourceResponse;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelAndAssemblerTest {

    @Test
    void deletedResourceResponseExposesMessage() {
        DeletedResourceResponse empty = new DeletedResourceResponse();
        empty.setMensaje("Eliminado");

        DeletedResourceResponse response = new DeletedResourceResponse("Correcto");

        assertEquals("Eliminado", empty.getMensaje());
        assertEquals("Correcto", response.getMensaje());
    }

    @Test
    void categoriaGettersSettersAndAssemblerLinks() {
        Categoria categoria = new Categoria();
        Producto producto = new Producto();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");
        categoria.setProductos(List.of(producto));

        EntityModel<Categoria> model = new CategoriaModelAssembler().toModel(categoria);

        assertEquals(1L, categoria.getId());
        assertEquals("Bebidas", categoria.getNombre());
        assertEquals(1, categoria.getProductos().size());
        assertNotNull(model.getRequiredLink("self"));
        assertNotNull(model.getRequiredLink("categorias"));
        assertNotNull(model.getRequiredLink("actualizar"));
        assertNotNull(model.getRequiredLink("eliminar"));
    }

    @Test
    void rolConstructorsAndAccessorsWork() {
        Usuario usuario = new Usuario();
        Rol rol = new Rol(7L, "ROLE_TEST", Set.of(usuario));

        rol.setId(8L);
        rol.setNombre("ROLE_ADMIN");
        rol.setUsuarios(Set.of(usuario));

        assertEquals(8L, rol.getId());
        assertEquals("ROLE_ADMIN", rol.getNombre());
        assertTrue(rol.getUsuarios().contains(usuario));
    }

    @Test
    void ventaGettersSettersAndAssemblerLinks() {
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        Venta venta = new Venta();
        DetalleVenta detalle = new DetalleVenta();
        Date fecha = new Date();
        venta.setId(3L);
        venta.setUsuario(usuario);
        venta.setFecha(fecha);
        venta.setDetalles(List.of(detalle));

        EntityModel<Venta> model = new VentaModelAssembler().toModel(venta);

        assertEquals(3L, venta.getId());
        assertEquals(usuario, venta.getUsuario());
        assertEquals(fecha, venta.getFecha());
        assertEquals(1, venta.getDetalles().size());
        assertNotNull(model.getRequiredLink("self"));
        assertNotNull(model.getRequiredLink("ventas"));
        assertNotNull(model.getRequiredLink("usuario"));
    }

    @Test
    void detalleVentaGettersSettersAndAssemblerLinks() {
        Usuario usuario = new Usuario();
        usuario.setId(4L);
        Venta venta = new Venta();
        venta.setId(5L);
        venta.setUsuario(usuario);
        Producto producto = new Producto();
        producto.setId(6L);

        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(7L);
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecio(1490.0);

        EntityModel<DetalleVenta> model = new DetalleVentaModelAssembler().toModel(detalle);

        assertEquals(7L, detalle.getId());
        assertEquals(venta, detalle.getVenta());
        assertEquals(producto, detalle.getProducto());
        assertEquals(2, detalle.getCantidad());
        assertEquals(1490.0, detalle.getPrecio());
        assertNotNull(model.getRequiredLink("self"));
        assertNotNull(model.getRequiredLink("detalle-ventas"));
        assertNotNull(model.getRequiredLink("venta"));
        assertNotNull(model.getRequiredLink("producto"));
        assertNotNull(model.getRequiredLink("actualizar"));
        assertNotNull(model.getRequiredLink("eliminar"));
    }
}
