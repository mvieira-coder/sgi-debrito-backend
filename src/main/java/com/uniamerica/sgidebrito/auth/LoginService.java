package com.uniamerica.sgidebrito.auth;

import com.uniamerica.sgidebrito.config.JwtServiceGenerator;
import com.uniamerica.sgidebrito.entity.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    @Autowired
    private LoginRepository repository;

    @Autowired
    private JwtServiceGenerator jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    public String logar(Login login) {
        String token = this.gerarToken(login);
        return token;
    }

    public String gerarToken(Login login) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        login.getUsername(),
                        login.getPassword()
                )
        );
        Usuario user = repository.findByLogin(login.getUsername()).get();
        String jwtToken = jwtService.generateToken(user);
        return jwtToken;
    }
}
