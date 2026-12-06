package com.linkforge.linkforge_url_shortener.controller;


import com.linkforge.linkforge_url_shortener.dto.request.CreateUrlRequest;
import com.linkforge.linkforge_url_shortener.dto.response.CreateUrlResponse;
import com.linkforge.linkforge_url_shortener.entity.Url;
import com.linkforge.linkforge_url_shortener.service.UrlService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/urls")
public class UrlController {

    @Value("${app.base-url}")
    private String baseUrl;

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping
    public ResponseEntity<CreateUrlResponse> createShortUrl(@Valid @RequestBody  CreateUrlRequest request){
        Url savedUrl = urlService.createShortUrl(request.originalUrl());
        String shortUrl = baseUrl+"/"+savedUrl.getShortCode();
        CreateUrlResponse response = new CreateUrlResponse(
          savedUrl.getId(),
          savedUrl.getOriginalUrl(),
          savedUrl.getShortCode(),
          shortUrl,
          savedUrl.getCreatedAt(),
          savedUrl.getExpiresAt()
        );
        return  ResponseEntity.created(URI.create("/api/v1/urls/"+savedUrl.getShortCode())).body(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<CreateUrlResponse> getUrl(@PathVariable String shortCode){
        Url url = urlService.getUrlByShortCode(shortCode);
        CreateUrlResponse response = new CreateUrlResponse(
                url.getId(),
                url.getOriginalUrl(),
                url.getShortCode(),
                baseUrl + "/" + url.getShortCode(),
                url.getCreatedAt(),
                url.getExpiresAt()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<CreateUrlResponse>> getAllUrls(
           @RequestParam(defaultValue = "0")
                   int page,
           @RequestParam(defaultValue = "10")
                    int size
           ){
         Pageable pageable = PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt"));
        Page<CreateUrlResponse> response = urlService.getAllUrls(pageable);
        return ResponseEntity.ok(response);
    }


    @DeleteMapping("/{shortCode}")
    public ResponseEntity<Void> deleteUrl(@PathVariable String shortCode){
        urlService.deleteUrl(shortCode);
        return ResponseEntity.noContent().build();
    }

}
