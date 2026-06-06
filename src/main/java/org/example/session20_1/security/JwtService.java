package org.example.session20_1.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.example.session20_1.model.constant.TokenType;
import org.example.session20_1.model.entity.Employee;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JwtService {

	@Value("${jwt.secret}")
	private String jwtSecret;

	@Value("${jwt.access-token-expiration-ms}")
	private long accessTokenExpirationMs;

	@Value("${jwt.refresh-token-expiration-ms}")
	private long refreshTokenExpirationMs;

	public String generateAccessToken(Employee employee) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("tokenType", TokenType.ACCESS.name());
		claims.put("roles", employee.getRoles()
				.stream()
				.map(role -> role.getRoleName())
				.toList());
		return generateToken(claims, employee.getUsername(), accessTokenExpirationMs);
	}

	public String generateRefreshToken(Employee employee) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("tokenType", TokenType.REFRESH.name());
		return generateToken(claims, employee.getUsername(), refreshTokenExpirationMs);
	}

	public String extractUsername(String token) {
		return extractAllClaims(token).getSubject();
	}

	public TokenType extractTokenType(String token) {
		Object tokenType = extractAllClaims(token).get("tokenType");
		return tokenType == null ? null : TokenType.valueOf(tokenType.toString());
	}

	public boolean isTokenValid(String token, String expectedUsername) {
		try {
			return expectedUsername.equals(extractUsername(token)) && !isTokenExpired(token);
		} catch (Exception ex) {
			return false;
		}
	}

	public boolean isTokenExpired(String token) {
		try {
			return extractAllClaims(token).getExpiration().before(new Date());
		} catch (Exception ex) {
			return true;
		}
	}

	private String generateToken(Map<String, Object> extraClaims, String username, long expirationMs) {
		return Jwts.builder()
				.setClaims(extraClaims)
				.setSubject(username)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + expirationMs))
				.signWith(getSigningKey(), SignatureAlgorithm.HS256)
				.compact();
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parserBuilder()
				.setSigningKey(getSigningKey())
				.build()
				.parseClaimsJws(token)
				.getBody();
	}

	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}
}
