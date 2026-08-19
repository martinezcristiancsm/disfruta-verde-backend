package com.gestion.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Base64;
import java.util.List;
import java.util.Map;

/** Integración con la API de edición de imágenes de OpenAI (gpt-image-1). */
@Service
public class OpenAiImageService {

    private final String apiKey;
    private final RestClient restClient;

    public OpenAiImageService(@Value("${openai.api-key:}") String apiKey) {
        this.apiKey = apiKey;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // Las ediciones de imagen con IA pueden tardar bastante más que un request típico.
        factory.setConnectTimeout(15_000);
        factory.setReadTimeout(120_000);
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .requestFactory(factory)
                .build();
    }

    public boolean configurado() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * Envía la imagen base + la instrucción del usuario a OpenAI y devuelve los bytes PNG de la
     * imagen editada.
     */
    public byte[] editarImagen(byte[] imagenBase, String tipoImagenBase, String prompt) {
        if (!configurado()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Falta configurar la clave de OpenAI en el servidor (variable de entorno OPENAI_API_KEY).");
        }

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("image", new ByteArrayResource(imagenBase) {
            @Override
            public String getFilename() {
                return "imagen." + (tipoImagenBase.contains("png") ? "png" : "jpg");
            }
        }).contentType(MediaType.parseMediaType(tipoImagenBase));
        builder.part("prompt", prompt);
        builder.part("model", "gpt-image-1.5");
        builder.part("quality", "medium");

        try {
            Map<String, Object> respuesta = restClient.post()
                    .uri("/images/edits")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(builder.build())
                    .retrieve()
                    .body(Map.class);

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> data = (List<Map<String, Object>>) respuesta.get("data");
            if (data == null || data.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "OpenAI no devolvió ninguna imagen.");
            }
            String b64 = (String) data.get(0).get("b64_json");
            return Base64.getDecoder().decode(b64);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Error al generar la imagen con IA: " + e.getMessage(), e);
        }
    }
}
