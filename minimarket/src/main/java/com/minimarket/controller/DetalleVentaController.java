package com.minimarket.controller;

import com.minimarket.assembler.DetalleVentaModelAssembler;
import com.minimarket.dto.DeletedResourceResponse;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.service.DetalleVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/detalle-ventas")
@Tag(name = "Detalle ventas", description = "Administracion de los productos incluidos en cada venta")
@SecurityRequirement(name = "bearerAuth")
public class DetalleVentaController {

    private final DetalleVentaService detalleVentaService;
    private final DetalleVentaModelAssembler assembler;

    public DetalleVentaController(DetalleVentaService detalleVentaService, DetalleVentaModelAssembler assembler) {
        this.detalleVentaService = detalleVentaService;
        this.assembler = assembler;
    }

    @GetMapping
    @Operation(summary = "Listar detalles de venta", description = "Obtiene los detalles de venta con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalles recuperados correctamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Sin permisos suficientes", content = @Content)
    })
    public CollectionModel<EntityModel<DetalleVenta>> listarDetalleVentas() {
        List<EntityModel<DetalleVenta>> detalles = detalleVentaService.findAll().stream()
                .map(assembler::toModel)
                .toList();
        return CollectionModel.of(detalles,
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar un detalle de venta", description = "Obtiene un detalle de venta por su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle de venta encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DetalleVenta.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Sin permisos suficientes", content = @Content),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado", content = @Content)
    })
    public ResponseEntity<EntityModel<DetalleVenta>> obtenerDetalleVentaPorId(
            @Parameter(description = "Identificador del detalle de venta", example = "1", required = true)
            @PathVariable Long id) {
        return detalleVentaService.findById(id)
                .map(detalleVenta -> ResponseEntity.ok(assembler.toModel(detalleVenta)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear un detalle de venta", description = "Registra producto, cantidad y precio dentro de una venta.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Detalle creado correctamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DetalleVenta.class))),
            @ApiResponse(responseCode = "400", description = "Datos del detalle no validos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Sin permisos suficientes", content = @Content)
    })
    public ResponseEntity<EntityModel<DetalleVenta>> guardarDetalleVenta(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del detalle de venta",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DetalleVenta.class),
                            examples = @ExampleObject(value = "{\"venta\":{\"id\":1},\"producto\":{\"id\":1},\"cantidad\":2,\"precio\":1490}")))
            @Valid @RequestBody DetalleVenta detalleVenta) {
        EntityModel<DetalleVenta> model = assembler.toModel(detalleVentaService.save(detalleVenta));
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un detalle de venta", description = "Reemplaza los datos del detalle indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle actualizado correctamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DetalleVenta.class))),
            @ApiResponse(responseCode = "400", description = "Datos del detalle no validos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Sin permisos suficientes", content = @Content),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado", content = @Content)
    })
    public ResponseEntity<EntityModel<DetalleVenta>> actualizarDetalleVenta(
            @Parameter(description = "Identificador del detalle de venta", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos completos del detalle de venta",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DetalleVenta.class)))
            @Valid @RequestBody DetalleVenta detalleVenta) {
        if (detalleVentaService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        detalleVenta.setId(id);
        return ResponseEntity.ok(assembler.toModel(detalleVentaService.save(detalleVenta)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un detalle de venta", description = "Elimina el detalle de venta indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle eliminado correctamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DeletedResourceResponse.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Sin permisos suficientes", content = @Content),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado", content = @Content)
    })
    public ResponseEntity<EntityModel<DeletedResourceResponse>> eliminarDetalleVenta(
            @Parameter(description = "Identificador del detalle de venta", example = "1", required = true)
            @PathVariable Long id) {
        if (detalleVentaService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        detalleVentaService.deleteById(id);
        EntityModel<DeletedResourceResponse> model = EntityModel.of(
                new DeletedResourceResponse("Detalle de venta eliminado correctamente"),
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas()).withRel("detalle-ventas"));
        return ResponseEntity.ok(model);
    }
}
