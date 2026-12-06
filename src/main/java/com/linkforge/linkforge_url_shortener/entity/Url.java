package com.linkforge.linkforge_url_shortener.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "urls",
uniqueConstraints = {
@UniqueConstraint(
        name = "uk_urls_short_code",
        columnNames = "short_code"
)
},
        indexes = {
        @Index(
                name = "idx_urls_created_at",
                columnList = "created_at"
        )
        }
)
public class Url {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "original_url", nullable = false,length = 2048)
    private String originalUrl;

    @Column(name = "short_code", nullable = false,unique = true, length = 20)
    private String shortCode;

    @Column(name = "created_at",nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @Column(name = "click_count",nullable = false)
    private Long clickCount;

    @PrePersist
    protected  void onCreate(){
        if(createdAt==null)
        {
            createdAt=OffsetDateTime.now();
        }
        if (clickCount==null)
        {
            clickCount=0L;
        }
    }
}
