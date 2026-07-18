package com.minimarket;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.CarritoRepository;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.CarritoServiceImpl;
import com.minimarket.service.impl.CategoriaServiceImpl;
import com.minimarket.service.impl.DetalleVentaServiceImpl;
import com.minimarket.service.impl.InventarioServiceImpl;
import com.minimarket.service.impl.ProductoServiceImpl;
import com.minimarket.service.impl.RolServiceImpl;
import com.minimarket.service.impl.UsuarioServiceImpl;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceLayerUnitTest {

    @Test
    void categoriaServiceDelegatesCrudOperations() {
        CategoriaRepository repository = mock(CategoriaRepository.class);
        CategoriaServiceImpl service = new CategoriaServiceImpl();
        ReflectionTestUtils.setField(service, "categoriaRepository", repository);
        Categoria categoria = new Categoria();

        when(repository.findAll()).thenReturn(List.of(categoria));
        when(repository.findById(1L)).thenReturn(Optional.of(categoria));
        when(repository.save(categoria)).thenReturn(categoria);

        assertEquals(1, service.findAll().size());
        assertSame(categoria, service.findById(1L).orElseThrow());
        assertSame(categoria, service.save(categoria));
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void productoServiceDelegatesCrudAndCategoriaSearch() {
        ProductoRepository repository = mock(ProductoRepository.class);
        ProductoServiceImpl service = new ProductoServiceImpl();
        ReflectionTestUtils.setField(service, "productoRepository", repository);
        Producto producto = new Producto();

        when(repository.findAll()).thenReturn(List.of(producto));
        when(repository.findById(1L)).thenReturn(Optional.of(producto));
        when(repository.save(producto)).thenReturn(producto);
        when(repository.findByCategoriaId(2L)).thenReturn(List.of(producto));

        assertEquals(1, service.findAll().size());
        assertSame(producto, service.findById(1L).orElseThrow());
        assertSame(producto, service.save(producto));
        assertEquals(1, service.findByCategoriaId(2L).size());
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void carritoServiceDelegatesCrudAndUsuarioSearch() {
        CarritoRepository repository = mock(CarritoRepository.class);
        CarritoServiceImpl service = new CarritoServiceImpl();
        ReflectionTestUtils.setField(service, "carritoRepository", repository);
        Carrito carrito = new Carrito();

        when(repository.findAll()).thenReturn(List.of(carrito));
        when(repository.findById(1L)).thenReturn(Optional.of(carrito));
        when(repository.save(carrito)).thenReturn(carrito);
        when(repository.findByUsuarioId(3L)).thenReturn(List.of(carrito));

        assertEquals(1, service.findAll().size());
        assertSame(carrito, service.findById(1L).orElseThrow());
        assertSame(carrito, service.save(carrito));
        assertEquals(1, service.findByUsuarioId(3L).size());
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void inventarioServiceDelegatesCrudAndProductoSearch() {
        InventarioRepository repository = mock(InventarioRepository.class);
        InventarioServiceImpl service = new InventarioServiceImpl();
        ReflectionTestUtils.setField(service, "inventarioRepository", repository);
        Inventario inventario = new Inventario();

        when(repository.findAll()).thenReturn(List.of(inventario));
        when(repository.findById(1L)).thenReturn(Optional.of(inventario));
        when(repository.save(inventario)).thenReturn(inventario);
        when(repository.findByProductoId(4L)).thenReturn(List.of(inventario));

        assertEquals(1, service.findAll().size());
        assertSame(inventario, service.findById(1L).orElseThrow());
        assertSame(inventario, service.save(inventario));
        assertEquals(1, service.findByProductoId(4L).size());
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void ventaServiceDelegatesOperationsAndUsuarioSearch() {
        VentaRepository repository = mock(VentaRepository.class);
        VentaServiceImpl service = new VentaServiceImpl();
        ReflectionTestUtils.setField(service, "ventaRepository", repository);
        Venta venta = new Venta();

        when(repository.findAll()).thenReturn(List.of(venta));
        when(repository.findById(1L)).thenReturn(Optional.of(venta));
        when(repository.save(venta)).thenReturn(venta);
        when(repository.findByUsuarioId(5L)).thenReturn(List.of(venta));

        assertEquals(1, service.findAll().size());
        assertSame(venta, service.findById(1L).orElseThrow());
        assertSame(venta, service.save(venta));
        assertEquals(1, service.findByUsuarioId(5L).size());
    }

    @Test
    void detalleVentaServiceDelegatesCrudAndVentaSearch() {
        DetalleVentaRepository repository = mock(DetalleVentaRepository.class);
        DetalleVentaServiceImpl service = new DetalleVentaServiceImpl();
        ReflectionTestUtils.setField(service, "detalleVentaRepository", repository);
        DetalleVenta detalle = new DetalleVenta();

        when(repository.findAll()).thenReturn(List.of(detalle));
        when(repository.findById(1L)).thenReturn(Optional.of(detalle));
        when(repository.save(detalle)).thenReturn(detalle);
        when(repository.findByVentaId(6L)).thenReturn(List.of(detalle));

        assertEquals(1, service.findAll().size());
        assertSame(detalle, service.findById(1L).orElseThrow());
        assertSame(detalle, service.save(detalle));
        assertEquals(1, service.findByVentaId(6L).size());
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void usuarioServiceEncodesPasswordAndDelegatesRepository() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        UsuarioServiceImpl service = new UsuarioServiceImpl(repository, encoder);
        Usuario usuario = new Usuario();
        usuario.setUsername("nuevo");
        usuario.setPassword("plana");

        when(repository.findAll()).thenReturn(List.of(usuario));
        when(repository.findById(1L)).thenReturn(Optional.of(usuario));
        when(repository.findByUsername("nuevo")).thenReturn(Optional.of(usuario));
        when(encoder.encode("plana")).thenReturn("codificada");
        when(repository.save(usuario)).thenReturn(usuario);

        assertEquals(1, service.findAll().size());
        assertSame(usuario, service.findById(1L).orElseThrow());
        assertSame(usuario, service.findByUsername("nuevo").orElseThrow());
        assertSame(usuario, service.save(usuario));
        assertEquals("codificada", usuario.getPassword());
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void rolServiceFindsByName() {
        RolRepository repository = mock(RolRepository.class);
        RolServiceImpl service = new RolServiceImpl();
        ReflectionTestUtils.setField(service, "rolRepository", repository);
        Rol rol = new Rol("ROLE_ADMIN");

        when(repository.findByNombre("ROLE_ADMIN")).thenReturn(Optional.of(rol));

        assertTrue(service.findByNombre("ROLE_ADMIN").isPresent());
    }
}
