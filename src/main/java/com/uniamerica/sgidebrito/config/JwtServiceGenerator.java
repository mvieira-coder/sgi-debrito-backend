package com.uniamerica.sgidebrito.config;

import com.uniamerica.sgidebrito.entity.Usuario;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.*;

@Service
public class JwtServiceGenerator {
    private final Key chave;
    private final int minutos;

    public JwtServiceGenerator(
            @Value("${app.jwt-secret}") String segredo, @Value("${app.jwt-minutos}") int minutos) {
        this.chave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(segredo));
        this.minutos = minutos;
    }

    public String generateToken(Usuario u) {
        return Jwts.builder()
                .setSubject(u.getLogin())
                .claim("role", u.getPapel().name())
                .claim("versao", u.getVersaoToken())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + minutos * 60000L))
                .signWith(chave, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims ler(String token) {
        return Jwts.parserBuilder().setSigningKey(chave).build().parseClaimsJws(token).getBody();
    }
}
