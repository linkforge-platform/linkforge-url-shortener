package com.linkforge.linkforge_url_shortener.service;


import com.linkforge.linkforge_url_shortener.dto.response.CreateUrlResponse;
import com.linkforge.linkforge_url_shortener.entity.Url;
import com.linkforge.linkforge_url_shortener.repository.UrlRepository;
import com.linkforge.linkforge_url_shortener.util.ShortCodeGenerator;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;

@Service
public class UrlService {
private static final int MAX_GENERATION_ATTEMPTS=5;
private final UrlRepository urlRepository;
private final ShortCodeGenerator shortCodeGenerator;
    @Value("${app.base-url}")
    private String baseUrl;

public UrlService(UrlRepository urlRepository,ShortCodeGenerator shortCodeGenerator){
    this.urlRepository=urlRepository;
    this.shortCodeGenerator=shortCodeGenerator;
}

@Transactional
public Url createShortUrl(String originalUrl){
    validateUrl(originalUrl);
    String normailzedUrl = originalUrl.trim();
    for(int attempt=1;attempt<=MAX_GENERATION_ATTEMPTS;attempt++) {
        String shortCode = shortCodeGenerator.generate();
        if(!urlRepository.existsByShortCode(shortCode)){
        Url url = new Url();
        url.setOriginalUrl(normailzedUrl);
        url.setShortCode(shortCode);
        return urlRepository.save(url);
        }
    }
    throw new IllegalStateException(
            "Unable to generate a unique short code. please try again."
    );
}

private  void validateUrl(String originalUrl){
    if (originalUrl==null||originalUrl.isBlank()){
        throw new IllegalArgumentException("URL cannot be empty");
    }
    try{
        URI uri = URI.create(originalUrl.trim());
        String scheme = uri.getScheme();
        if(scheme==null||!(scheme.equalsIgnoreCase("http")||scheme.equalsIgnoreCase("https"))||uri.getHost()==null){
            throw new IllegalArgumentException("Only valid HTTP and HTTPS URLs are allowed.");
        }
    }
    catch(IllegalArgumentException exception){
        throw new IllegalArgumentException("Invalid URL: "+originalUrl,exception);
    }
}

public Url getUrlByShortCode(String shortCode){
    return urlRepository.findByShortCode(shortCode).orElseThrow(()->
        new ResourceNotFoundException("URL not found for short code: "+shortCode)
    );
    }


    @Transactional
public void deleteUrl(String shortCode){
    Url url = urlRepository.findByShortCode(shortCode).orElseThrow(
            ()->new ResourceNotFoundException("URL not found for short code: " + shortCode)
    );
    urlRepository.delete(url);
}

  @Transactional(readOnly = true)
public Page<CreateUrlResponse> getAllUrls(Pageable pageable) {
    return urlRepository.findAll(pageable).map(
            url->new CreateUrlResponse(
             url.getId(),
             url.getOriginalUrl(),
             url.getShortCode(),
             baseUrl+"/"+url.getShortCode(),
             url.getCreatedAt(),
             url.getExpiresAt()
            ));
}

}
