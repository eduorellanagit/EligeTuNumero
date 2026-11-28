package com.eligetunumero.web.common.config;

import com.eligetunumero.web.raffle.domain.port.AlmacenamientoR2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

@Component
public class R2Config implements AlmacenamientoR2 {

    private final S3Client s3Client;
    private final String bucket;
    private final String publicBaseUrl;

    public R2Config (
            @Value("${cloudflare.r2.account-id}") String accountId,
            @Value("${cloudflare.r2.access-key}") String accessKeyId,
            @Value("${cloudflare.r2.secret-key}") String secretAccessKey,
            @Value("${cloudflare.r2.bucket-name}") String bucket,
            @Value("${cloudflare.r2.public-url}") String publicBaseUrl
    ) {
        this.bucket = bucket;
        this.publicBaseUrl = publicBaseUrl.endsWith("/")
                ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1)
                : publicBaseUrl;

        S3Configuration serviceConfiguration = S3Configuration.builder()
                .pathStyleAccessEnabled(true)
                .chunkedEncodingEnabled(false)
                .build();

        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create("https://" + accountId + ".r2.cloudflarestorage.com"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
                .region(Region.of("auto"))
                .serviceConfiguration(serviceConfiguration)
                .build();
    }

    @Override
    public String guardar (MultipartFile archivo) {
        String key = "uploads/" + UUID.randomUUID() + extensionPara(archivo.getOriginalFilename());

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .cacheControl("public, max-age=31536000, immutable")
                    .bucket(bucket)
                    .key(key)
                    .contentType(archivo.getContentType())
                    .build();
            s3Client.putObject(request, RequestBody.fromBytes(archivo.getBytes()));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer el archivo", e);
        } catch (S3Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo subir el archivo a R2", e);
        }

        return publicBaseUrl + "/" + key;
    }

    @Override
    public boolean esUrlPropia (String url) {
        return url != null && url.startsWith(publicBaseUrl + "/");
    }

    private static String extensionPara(String tipo) {

        if (tipo == null) return "";

        return switch (tipo.toLowerCase().split(";")[0].trim()) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "application/pdf" -> ".pdf";
            default -> "";
        };
    }

}

