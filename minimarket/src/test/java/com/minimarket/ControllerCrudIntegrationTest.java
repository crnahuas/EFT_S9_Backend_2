package com.minimarket;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ControllerCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Test
    @Transactional
    void categoriaControllerCoversCreateUpdateDeleteAndNotFound() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setNombre("Limpieza");
        categoria = categoriaRepository.save(categoria);

        mockMvc.perform(get("/api/categorias")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(containsString("/api/categorias")));

        mockMvc.perform(post("/api/categorias")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Congelados\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Congelados"))
                .andExpect(jsonPath("$._links.self.href").value(containsString("/api/categorias/")));

        mockMvc.perform(put("/api/categorias/{id}", categoria.getId())
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Limpieza hogar\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Limpieza hogar"));

        mockMvc.perform(put("/api/categorias/{id}", 99999L)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"No existe\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/categorias/{id}", categoria.getId())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Categoria eliminada correctamente"))
                .andExpect(jsonPath("$._links.categorias.href").value(containsString("/api/categorias")));

        mockMvc.perform(delete("/api/categorias/{id}", 99999L)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void ventaControllerCoversListFindCreateAndNotFound() throws Exception {
        Usuario usuario = guardarUsuario("comprador.venta");
        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
        venta = ventaRepository.save(venta);

        mockMvc.perform(get("/api/ventas")
                        .with(user("cajero").roles("CAJERO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(containsString("/api/ventas")));

        mockMvc.perform(get("/api/ventas/{id}", venta.getId())
                        .with(user("cajero").roles("CAJERO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.usuario.href").value(containsString("/api/usuarios/")));

        mockMvc.perform(get("/api/ventas/{id}", 99999L)
                        .with(user("cajero").roles("CAJERO")))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/ventas")
                        .with(user("cajero").roles("CAJERO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":{\"id\":" + usuario.getId() + "},\"fecha\":\"2026-07-16T13:00:00.000+00:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$._links.self.href").value(containsString("/api/ventas/")));
    }

    @Test
    @Transactional
    void detalleVentaControllerCoversCrudAndNotFound() throws Exception {
        Categoria categoria = guardarCategoria("Abarrotes detalle");
        Producto producto = guardarProducto(categoria);
        Usuario usuario = guardarUsuario("comprador.detalle");
        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
        venta = ventaRepository.save(venta);

        DetalleVenta detalle = new DetalleVenta();
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecio(1490.0);
        detalle = detalleVentaRepository.save(detalle);

        String body = "{\"venta\":{\"id\":" + venta.getId() + "},\"producto\":{\"id\":" + producto.getId()
                + "},\"cantidad\":3,\"precio\":1990}";

        mockMvc.perform(get("/api/detalle-ventas")
                        .with(user("cajero").roles("CAJERO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(containsString("/api/detalle-ventas")));

        mockMvc.perform(get("/api/detalle-ventas/{id}", detalle.getId())
                        .with(user("cajero").roles("CAJERO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.venta.href").value(containsString("/api/ventas/")))
                .andExpect(jsonPath("$._links.producto.href").value(containsString("/api/productos/")));

        mockMvc.perform(post("/api/detalle-ventas")
                        .with(user("cajero").roles("CAJERO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cantidad").value(3));

        mockMvc.perform(put("/api/detalle-ventas/{id}", detalle.getId())
                        .with(user("cajero").roles("CAJERO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(1990.0));

        mockMvc.perform(put("/api/detalle-ventas/{id}", 99999L)
                        .with(user("cajero").roles("CAJERO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/detalle-ventas/{id}", detalle.getId())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Detalle de venta eliminado correctamente"));

        mockMvc.perform(delete("/api/detalle-ventas/{id}", 99999L)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    private Categoria guardarCategoria(String nombre) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        return categoriaRepository.save(categoria);
    }

    private Producto guardarProducto(Categoria categoria) {
        Producto producto = new Producto();
        producto.setNombre("Producto " + categoria.getNombre());
        producto.setPrecio(1490.0);
        producto.setStock(20);
        producto.setCategoria(categoria);
        return productoRepository.save(producto);
    }

    private Usuario guardarUsuario(String username) {
        Rol rol = rolRepository.findByNombre("ROLE_CLIENTE")
                .orElseGet(() -> rolRepository.save(new Rol("ROLE_CLIENTE")));
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword("clave123");
        usuario.setRoles(Set.of(rol));
        return usuarioRepository.save(usuario);
    }
}
