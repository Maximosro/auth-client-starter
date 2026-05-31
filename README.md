# auth-client-starter

Spring Boot starter para autenticación JWT con auth-service. Proporciona filtros, cliente HTTP y auto-configuración lista para usar.

## Requisitos

- Java 21+
- Spring Boot 3.4+
- Spring Security

## Instalación

```xml
<dependency>
    <groupId>com.sro</groupId>
    <artifactId>auth-client-starter</artifactId>
    <version>2.0.0</version>
</dependency>
```

## Configuración

```yaml
auth:
  client:
    public-key: http://localhost:8091/auth/public-key   # URL, classpath: o ruta del archivo .pem
    cookie-name: auth_token                              # default: auth_token
    service-url: http://localhost:8091                   # default: http://localhost:8091
    expiration-tolerance-ms: 5000                        # default: 5000
```

| Property | Default | Descripción |
|----------|---------|-------------|
| `auth.client.public-key` | — | Clave pública RSA para validar JWT (requerido) |
| `auth.client.cookie-name` | `auth_token` | Nombre de la cookie JWT |
| `auth.client.service-url` | `http://localhost:8091` | URL base del auth-service |
| `auth.client.expiration-tolerance-ms` | `5000` | Tolerancia de expiración en ms |

## Beans disponibles

| Bean | Tipo | Cuándo se crea |
|------|------|----------------|
| `jwtTokenProvider` | `JwtTokenProvider` | Siempre |
| `jwtAuthenticationFilter` | `JwtAuthenticationFilter` | Siempre |
| `cookieJwtFilter` | (consumidor) | El consumidor lo instancia |
| `restClientBuilder` | `RestClient.Builder` | Si `RestClient` está en classpath |
| `authServiceClient` | `AuthServiceClient` | Si `RestClient` está en classpath |
| `tokenPropagationInterceptor` | `TokenPropagationInterceptor` | Siempre |

## Uso

### API REST (Bearer token)

El `JwtAuthenticationFilter` se auto-registra si no hay un `SecurityFilterChain` definido. Si defines tu propio `SecurityFilterChain`, añádelo manualmente:

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter) throws Exception {
    http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
    // ...
    return http.build();
}
```

### Aplicación web (cookie JWT)

Instancia `CookieJwtFilter` en tu `SecurityFilterChain`:

```java
@Bean
public CookieJwtFilter cookieJwtFilter(JwtTokenProvider tokenProvider) {
    return new CookieJwtFilter(tokenProvider);           // cookie "auth_token"
    // o new CookieJwtFilter(tokenProvider, "my_cookie"); // cookie personalizada
}

@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http, CookieJwtFilter cookieFilter) throws Exception {
    http.addFilterBefore(cookieFilter, UsernamePasswordAuthenticationFilter.class);
    // ...
    return http.build();
}
```

### Cliente HTTP (login/register)

```java
@Controller
public class AuthController {

    private final AuthServiceClient authClient;

    public AuthController(AuthServiceClient authClient) {
        this.authClient = authClient;
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletResponse response) {
        AuthResponse auth = authClient.login(email, password);
        Cookie cookie = new Cookie("auth_token", auth.token());
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(3600);
        response.addCookie(cookie);
        return "redirect:/";
    }
}
```

### AuthToken (UserDetails)

El filtro inyecta `AuthToken` como principal en el `SecurityContext`, accesible desde cualquier controlador:

```java
@GetMapping("/profile")
public String profile(@AuthenticationPrincipal AuthToken authToken) {
    String email = authToken.getEmail();          // subject del JWT
    List<String> roles = authToken.getRoles();    // ["ROLE_USER", ...]
    String token = authToken.getToken();          // JWT raw
    Date expiration = authToken.getExpiration();
    // ...
}
```

## Migrar de v1.0.0 a v2.0.0

- **`AuthUser` eliminado** → usar `AuthToken`
- **`JwtTokenProvider.validateToken()`** ahora devuelve `AuthToken` (antes `JWTClaimsSet`)
- Ya **no necesitas** declarar `nimbus-jose-jwt` en tu `pom.xml`
- Añadidos `CookieJwtFilter`, `AuthServiceClient` y `AuthResponse`

```diff
- import com.sro.authclient.AuthUser;
+ import com.sro.authclient.AuthToken;

- JWTClaimsSet claims = tokenProvider.validateToken(token);
- String email = claims.getSubject();
- List<GrantedAuthority> authorities = parseRoles(claims);
- AuthUser user = new AuthUser(email, authorities, token);
+ AuthToken authToken = tokenProvider.validateToken(token);
+ // authToken.getEmail(), authToken.getRoles(), authToken.getToken()
```
