package com.uniamerica.sgidebrito.config;

import com.uniamerica.sgidebrito.entity.Usuario;
import com.uniamerica.sgidebrito.repository.UsuarioRepository;

import io.jsonwebtoken.*;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtServiceGenerator jwt;
    private final UsuarioRepository usuarios;

    public JwtAuthenticationFilter(JwtServiceGenerator jwt, UsuarioRepository usuarios) {
        this.jwt = jwt;
        this.usuarios = usuarios;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().equals("/api/login");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwt.ler(header.substring(7));
                Usuario u = usuarios.findByLoginIgnoreCase(claims.getSubject()).orElse(null);
                Number versao = claims.get("versao", Number.class);
                if (u != null
                        && u.isAtivo()
                        && versao != null
                        && versao.longValue() == u.getVersaoToken())
                    SecurityContextHolder.getContext()
                            .setAuthentication(
                                    new UsernamePasswordAuthenticationToken(
                                            u,
                                            null,
                                            List.of(
                                                    new SimpleGrantedAuthority(
                                                            u.getPapel().name()))));
            } catch (JwtException | IllegalArgumentException erro) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(req, res);
    }
}
