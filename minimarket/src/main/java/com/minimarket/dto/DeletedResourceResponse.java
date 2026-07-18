package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta entregada cuando un recurso fue eliminado correctamente.")
public class DeletedResourceResponse {

    @Schema(description = "Mensaje legible para confirmar la eliminacion.", example = "Producto eliminado correctamente")
    private String mensaje;

    public DeletedResourceResponse() {
    }

    public DeletedResourceResponse(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
