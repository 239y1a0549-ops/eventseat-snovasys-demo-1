package com.eventseat.security;

import com.eventseat.model.AppUser;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
 private final SecretKey key; private final long expiry;
 public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-minutes}") long expiry){
  this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));this.expiry=expiry;
 }
 public String generate(AppUser user){
  Instant now=Instant.now();
  return Jwts.builder().subject(user.email).claim("uid",user.id).claim("role",user.role.name())
   .issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(expiry*60))).signWith(key).compact();
 }
 public String subject(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}
}
