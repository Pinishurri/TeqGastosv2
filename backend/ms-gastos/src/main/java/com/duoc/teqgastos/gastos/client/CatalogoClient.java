package com.duoc.teqgastos.gastos.client;

import com.duoc.teqgastos.gastos.dto.CategoriaDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/**
 * Comunicacion entre microservicios: ms-gastos le pregunta a ms-catalogo
 * cual es el tope de una categoria (GET /api/categorias/nombre/{nombre}).
 * Si ms-catalogo no responde, el gasto igual se registra (no se bloquea al tecnico),
 * pero sin validar el tope.
 */
@Component
public class CatalogoClient {

    private static final Logger log = LoggerFactory.getLogger(CatalogoClient.class);

    private final RestClient restClient;

    public CatalogoClient(RestClient.Builder builder, @Value("${catalogo.url}") String catalogoUrl) {
        this.restClient = builder.baseUrl(catalogoUrl).build();
    }

    public Optional<CategoriaDto> obtenerCategoria(String nombre) {
        try {
            CategoriaDto categoria = restClient.get()
                    .uri("/api/categorias/nombre/{nombre}", nombre)
                    .retrieve()
                    .body(CategoriaDto.class);
            return Optional.ofNullable(categoria);
        } catch (RestClientException e) {
            log.warn("No se pudo consultar ms-catalogo por la categoria {}: {}", nombre, e.getMessage());
            return Optional.empty();
        }
    }
}
