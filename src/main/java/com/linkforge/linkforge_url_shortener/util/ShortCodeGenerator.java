package com.linkforge.linkforge_url_shortener.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class ShortCodeGenerator {

    private final SecureRandom secureRandom = new SecureRandom();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH=7;
    public String generate(){
        StringBuilder  shortCode = new StringBuilder(CODE_LENGTH);

        for(int i=0;i<CODE_LENGTH;i++){
            int randemIndex=secureRandom.nextInt(CHARACTERS.length());
            shortCode.append(CHARACTERS.charAt(randemIndex));
        }
        return shortCode.toString();
    }
}
