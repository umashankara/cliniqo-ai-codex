# SECURITY_RULES.md

# Cliniqo AI — Security Implementation Guide

> How to implement each security layer. Step-by-step patterns, code examples, and configuration.
> For security governance rules (what must/must not do), see **AGENTS.md §12**.
> For the security architecture overview (8 layers), see **ARCHITECTURE.md §14**.

---

## 1. JWT Authentication Implementation

### 1.1 Token Structure

```
Header:  { "alg": "HS256", "typ": "JWT" }
Payload: { "sub": "user-uuid", "clinicId": "clinic-uuid|null", "role": "CLINIC_ADMIN", "iat": ..., "exp": ... }
```

### 1.2 Key Classes

| Class                  | Responsibility                                  |
| ---------------------- | ----------------------------------------------- |
| `JwtTokenProvider`     | Generate, parse, and validate tokens            |
| `JwtAuthenticationFilter` | Extract token from `Authorization` header, authenticate |
| `SecurityConfig`       | Configure filter chain, public/protected paths  |
| `UserDetailsServiceImpl` | Load user by ID from database for Spring Security |

### 1.3 Token Generation

```java
// JwtTokenProvider.java
@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-expiration-ms}")
    private long accessExpirationMs;

    public String generateAccessToken(User user) {
        return Jwts.builder()
            .setSubject(user.getId().toString())
            .claim("clinicId", user.getClinicId() != null ? user.getClinicId().toString() : null)
            .claim("role", user.getRole().name())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + accessExpirationMs))
            .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes()), SignatureAlgorithm.HS256)
            .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(jwtSecret.getBytes()))
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
```

### 1.4 Authentication Filter

```java
// JwtAuthenticationFilter.java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserDetailsService userDetailsService;

    // Constructor injection only

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {
        String token = extractToken(request);
        if (token != null && tokenProvider.validateToken(token)) {
            UUID userId = tokenProvider.getUserIdFromToken(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(userId.toString());
            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
```

### 1.5 Security Filter Chain

```java
// SecurityConfig.java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    // Constructor injection

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())           // REST API — stateless, no CSRF needed
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/login").permitAll()
                .requestMatchers("/api/v1/auth/refresh").permitAll()
                .requestMatchers("/api/v1/webhooks/**").permitAll()  // Signature-verified internally
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
```

### 1.6 Refresh Token Flow

```
1. Client sends POST /api/v1/auth/refresh with { refreshToken }
2. Server validates refresh token exists in DB and is not expired
3. Server generates new access token + new refresh token
4. Server deletes old refresh token from DB (rotation)
5. Server returns new token pair
```

**Important:** Refresh tokens are stored in the `refresh_tokens` table, not in JWT. They are single-use — each refresh rotates the token to prevent replay attacks.

---

## 2. Password Security

### 2.1 BCrypt Hashing

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);  // Cost factor 12
}
```

### 2.2 Password Policy

| Rule                          | Requirement                    |
| ----------------------------- | ------------------------------ |
| Minimum length                | 8 characters                   |
| Must contain                  | 1 uppercase, 1 lowercase, 1 digit |
| Special characters            | Recommended, not required (MVP)|
| Storage                       | BCrypt hash only — never plaintext |
| Comparison                    | `passwordEncoder.matches(raw, hashed)` |

### 2.3 Password Validation DTO

```java
public class ChangePasswordRequest {
    @NotBlank
    private String currentPassword;

    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
             message = "Password must contain uppercase, lowercase, and digit")
    private String newPassword;
}
```

---

## 3. Role-Based Authorization

### 3.1 Method-Level Security

Use `@PreAuthorize` on controller methods:

```java
// Only SUPER_ADMIN can create clinics
@PreAuthorize("hasRole('SUPER_ADMIN')")
@PostMapping("/clinics")
public ResponseEntity<ApiResponse<ClinicResponse>> createClinic(...) { ... }

// CLINIC_ADMIN and RECEPTIONIST can manage appointments
@PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST')")
@PostMapping("/appointments")
public ResponseEntity<ApiResponse<AppointmentResponse>> createAppointment(...) { ... }

// DOCTOR can only view own schedule
@PreAuthorize("hasRole('DOCTOR')")
@GetMapping("/doctors/me/schedule")
public ResponseEntity<ApiResponse<ScheduleResponse>> getMySchedule(...) { ... }
```

### 3.2 Role Hierarchy Reference

```
SUPER_ADMIN  → Platform-wide access, no clinic_id (NULL)
CLINIC_ADMIN → Full access within own clinic
RECEPTIONIST → Appointments, patients, conversations within own clinic
DOCTOR       → Own schedule and appointments within own clinic
```

> Full permission matrix is in **ARCHITECTURE.md §6**.

### 3.3 Custom Security Expressions (If Needed)

For complex checks (e.g., "doctor can only view own appointments"):

```java
@PreAuthorize("hasRole('DOCTOR') and @securityService.isOwnAppointment(#appointmentId, authentication)")
@GetMapping("/appointments/{appointmentId}")
public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointment(
    @PathVariable UUID appointmentId) { ... }
```

---

## 4. Multi-Tenant Data Isolation

### 4.1 Tenant Context (ThreadLocal)

```java
public class TenantContext {
    private static final ThreadLocal<UUID> currentClinicId = new ThreadLocal<>();

    public static void setClinicId(UUID clinicId) {
        currentClinicId.set(clinicId);
    }

    public static UUID getClinicId() {
        return currentClinicId.get();
    }

    public static void clear() {
        currentClinicId.remove();
    }
}
```

### 4.2 Tenant Filter (Set on Every Request)

```java
// TenantFilter.java — runs after JwtAuthenticationFilter
@Component
public class TenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
                TenantContext.setClinicId(principal.getClinicId()); // null for SUPER_ADMIN
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear(); // Always clean up
        }
    }
}
```

### 4.3 Repository Query Pattern

**Every business query must include clinic_id:**

```java
// Correct — tenant-scoped
@Query("SELECT a FROM Appointment a WHERE a.clinicId = :clinicId AND a.status = :status")
List<Appointment> findByClinicIdAndStatus(@Param("clinicId") UUID clinicId,
                                           @Param("status") AppointmentStatus status);

// SUPER_ADMIN exception — cross-tenant query
@Query("SELECT c FROM Clinic c")
Page<Clinic> findAll(Pageable pageable);
```

**Forbidden:**

```java
// NEVER — exposes cross-tenant data
@Query("SELECT a FROM Appointment a WHERE a.status = :status")
List<Appointment> findByStatus(@Param("status") AppointmentStatus status);
```

### 4.4 Service Layer Enforcement

```java
@Service
public class AppointmentService {

    public List<AppointmentResponse> getAppointments(AppointmentFilterRequest filter) {
        UUID clinicId = TenantContext.getClinicId();
        if (clinicId == null) {
            throw new UnauthorizedException("Tenant context not set");
        }
        return appointmentRepository.findByClinicId(clinicId, filter)
            .stream()
            .map(AppointmentMapper::toResponse)
            .toList();
    }
}
```

---

## 5. CORS Configuration

### 5.1 Spring CORS Setup

```java
@Configuration
public class CorsConfig {

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Request-ID"));
        config.setExposedHeaders(List.of("X-Request-ID"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
```

### 5.2 Environment-Specific Origins

| Environment | Allowed Origin             |
| ----------- | -------------------------- |
| Local       | `http://localhost:5173`    |
| Production  | `https://cliniqo.ai`      |

Set via `app.cors.allowed-origins` in profile-specific properties. See **DEPLOYMENT.md §3**.

---

## 6. Input Validation

### 6.1 Request DTO Validation

All incoming requests must use `@Valid` with Jakarta validation annotations:

```java
public class CreateAppointmentRequest {

    @NotNull(message = "Patient ID is required")
    private UUID patientId;

    @NotNull(message = "Doctor ID is required")
    private UUID doctorId;

    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date must be today or in the future")
    private LocalDate appointmentDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
}
```

### 6.2 Controller Usage

```java
@PostMapping("/appointments")
public ResponseEntity<ApiResponse<AppointmentResponse>> create(
    @Valid @RequestBody CreateAppointmentRequest request) {
    // If validation fails, Spring returns 422 automatically
    return ResponseEntity.status(201).body(appointmentService.create(request));
}
```

### 6.3 Global Exception Handler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.status(422).body(
            ApiResponse.error("Validation failed", errors));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(UnauthorizedException ex) {
        return ResponseEntity.status(401).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(ForbiddenException ex) {
        return ResponseEntity.status(403).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(404).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(ConflictException ex) {
        return ResponseEntity.status(409).body(ApiResponse.error(ex.getMessage()));
    }
}
```

---

## 7. WhatsApp Webhook Security

### 7.1 Verification Endpoint (GET)

WhatsApp sends a GET request to verify webhook ownership:

```java
@GetMapping("/webhooks/whatsapp")
public ResponseEntity<String> verify(
        @RequestParam("hub.mode") String mode,
        @RequestParam("hub.verify_token") String token,
        @RequestParam("hub.challenge") String challenge) {

    if ("subscribe".equals(mode) && verifyToken.equals(token)) {
        return ResponseEntity.ok(challenge);
    }
    return ResponseEntity.status(403).body("Verification failed");
}
```

### 7.2 Payload Signature Verification (POST)

Every incoming webhook POST must have its `X-Hub-Signature-256` header validated:

```java
@PostMapping("/webhooks/whatsapp")
public ResponseEntity<String> receive(
        @RequestBody String payload,
        @RequestHeader("X-Hub-Signature-256") String signature) {

    if (!verifySignature(payload, signature)) {
        log.warn("Invalid WhatsApp webhook signature");
        return ResponseEntity.status(401).body("Invalid signature");
    }

    // Process the message asynchronously
    whatsAppService.processIncomingMessage(payload);
    return ResponseEntity.ok("EVENT_RECEIVED");
}

private boolean verifySignature(String payload, String signature) {
    try {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(appSecret.getBytes(), "HmacSHA256"));
        String computed = "sha256=" + Hex.encodeHexString(mac.doFinal(payload.getBytes()));
        return MessageDigest.isEqual(computed.getBytes(), signature.getBytes());
    } catch (Exception e) {
        return false;
    }
}
```

### 7.3 Webhook Security Checklist

- [ ] Verify token matches configured `WHATSAPP_VERIFY_TOKEN`
- [ ] Validate `X-Hub-Signature-256` on every POST
- [ ] Return `200 OK` quickly to avoid timeout (process async)
- [ ] Log failed signature attempts with request metadata
- [ ] Never expose app secret in logs or error messages

---

## 8. AI Output Sanitization

### 8.1 Why Sanitize

AI-generated text goes directly to patients via WhatsApp. Unsanitized output risks:

* **Prompt injection** — malicious content in patient messages manipulating AI
* **Inappropriate content** — AI generating medical advice, offensive language
* **Format errors** — broken formatting in WhatsApp messages

### 8.2 Sanitization Pipeline

```java
@Service
public class AiOutputSanitizer {

    public String sanitize(String aiResponse) {
        String sanitized = aiResponse;

        // 1. Strip any HTML/script tags
        sanitized = Jsoup.clean(sanitized, Safelist.none());

        // 2. Remove any potential system prompt leaks
        sanitized = removeSystemPromptLeaks(sanitized);

        // 3. Truncate to WhatsApp message limit (4096 chars)
        if (sanitized.length() > 4096) {
            sanitized = sanitized.substring(0, 4093) + "...";
        }

        // 4. Validate response is not empty after sanitization
        if (sanitized.isBlank()) {
            return getDefaultFallbackMessage();
        }

        return sanitized;
    }

    private String removeSystemPromptLeaks(String text) {
        // Remove content that looks like system instructions
        return text.replaceAll("(?i)(system prompt|you are an? ai|ignore previous).*", "");
    }

    private String getDefaultFallbackMessage() {
        return "I'm sorry, I couldn't process that. Please contact the clinic directly.";
    }
}
```

### 8.3 AI Confidence Threshold

Only send AI-generated replies when confidence exceeds the threshold:

```java
if (aiResponse.getConfidence() < 0.7) {
    // Low confidence → escalate to receptionist
    conversationService.escalate(conversationId);
    return "I'm connecting you with our receptionist for better assistance.";
}
```

---

## 9. Secret Management

### 9.1 Environment Variable Rules

| Secret               | Variable Name             | Where Set                          |
| -------------------- | ------------------------- | ---------------------------------- |
| Database password    | `DATABASE_PASSWORD`       | `.env` (local), Railway (prod)     |
| JWT signing key      | `JWT_SECRET`              | `.env` (local), Railway (prod)     |
| OpenAI API key       | `OPENAI_API_KEY`          | `.env` (local), Railway (prod)     |
| WhatsApp API token   | `WHATSAPP_API_TOKEN`      | `.env` (local), Railway (prod)     |
| WhatsApp verify token| `WHATSAPP_VERIFY_TOKEN`   | `.env` (local), Railway (prod)     |

### 9.2 Secret Rotation

| Secret         | Rotation Strategy                                    |
| -------------- | ---------------------------------------------------- |
| JWT secret     | Change value, restart backend — existing tokens invalidate |
| Database pass  | Update in Railway/cloud → restart backend            |
| OpenAI key     | Rotate in OpenAI dashboard → update env var → restart|
| WhatsApp token | Rotate via Meta dashboard → update env var → restart |

### 9.3 What to Never Do

* Hardcode secrets in source code or properties files
* Commit `.env` files to Git
* Log secret values (even partially)
* Return secrets in API responses
* Store secrets in frontend code

---

## 10. Request Tracing

### 10.1 Request ID Filter

Every request gets a unique ID for traceability:

```java
@Component
public class RequestIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {
        String requestId = request.getHeader("X-Request-ID");
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }
        MDC.put("requestId", requestId);
        MDC.put("clinicId", TenantContext.getClinicId() != null
            ? TenantContext.getClinicId().toString() : "SYSTEM");
        response.setHeader("X-Request-ID", requestId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}
```

### 10.2 Logging Pattern

```properties
# application.properties
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%X{requestId}] [clinic:%X{clinicId}] %-5level %logger{36} - %msg%n
```

**Log output example:**

```
2026-05-28 14:30:00 [abc-123] [clinic:clinic-uuid] INFO  AppointmentService - Appointment created for patient patient-uuid
```

---

## 11. Common Vulnerability Prevention

### 11.1 SQL Injection

**Prevention:** Use JPA parameterized queries only. Never concatenate user input into queries.

```java
// Safe — parameterized
@Query("SELECT p FROM Patient p WHERE p.name LIKE %:name% AND p.clinicId = :clinicId")
List<Patient> searchByName(@Param("name") String name, @Param("clinicId") UUID clinicId);

// FORBIDDEN — string concatenation
@Query("SELECT p FROM Patient p WHERE p.name LIKE '%" + name + "%'")  // NEVER
```

### 11.2 XSS (Cross-Site Scripting)

**Prevention:** Frontend renders data using React (auto-escapes by default). Backend sanitizes AI output before storage.

```java
// Never use dangerouslySetInnerHTML in React with user/AI content
// Backend: sanitize before saving
String safeName = HtmlUtils.htmlEscape(rawName);
```

### 11.3 CSRF

**Prevention:** Disabled in Spring Security config (stateless JWT — no cookies, no CSRF vector).

### 11.4 Mass Assignment

**Prevention:** Use DTOs for all request bodies. Never bind directly to JPA entities.

```java
// Correct — DTO limits which fields can be set
public AppointmentResponse create(CreateAppointmentRequest dto) {
    Appointment appointment = new Appointment();
    appointment.setPatientId(dto.getPatientId());
    appointment.setDoctorId(dto.getDoctorId());
    // ... only allowed fields
}

// FORBIDDEN — binding request directly to entity
public void create(@RequestBody Appointment appointment) { ... }  // NEVER
```

### 11.5 Broken Access Control

**Prevention:** Combine `@PreAuthorize` role checks with tenant-scoped queries. Never trust client-side role claims — always verify from the JWT on the server.

### 11.6 Sensitive Data Exposure

**Prevention:**
* Never return password hashes in responses
* Never include tokens in error messages
* Use `@JsonIgnore` on sensitive entity fields
* Use DTOs (never expose entities directly)

```java
@Entity
public class User {
    @JsonIgnore  // Safety net — but entities should never be in responses
    private String passwordHash;
}
```

---

## 12. Security Filter Chain Order

Requests pass through filters in this order:

```
Request
  │
  ▼
CorsFilter                  ← CORS headers applied
  │
  ▼
RequestIdFilter             ← Assign/forward X-Request-ID, set MDC
  │
  ▼
JwtAuthenticationFilter     ← Extract + validate JWT, set SecurityContext
  │
  ▼
TenantFilter                ← Extract clinic_id from principal, set TenantContext
  │
  ▼
Spring Security Chain       ← Evaluate permitAll / authenticated / role checks
  │
  ▼
Controller                  ← @PreAuthorize enforced, @Valid on request body
  │
  ▼
Service                     ← TenantContext.getClinicId() for data isolation
  │
  ▼
Repository                  ← Queries always include clinic_id
```

---

## 13. Security Testing Checklist

Use this checklist when implementing or reviewing security features:

### Authentication

- [ ] Login returns access + refresh tokens
- [ ] Invalid credentials return 401 (no details about which field is wrong)
- [ ] Expired tokens return 401
- [ ] Missing `Authorization` header returns 401 on protected endpoints
- [ ] Refresh token rotation works — old token invalidated after use

### Authorization

- [ ] Each endpoint rejects requests from unauthorized roles (return 403)
- [ ] SUPER_ADMIN can access cross-tenant endpoints
- [ ] Non-SUPER_ADMIN cannot access other clinics' data
- [ ] DOCTOR cannot see other doctors' appointments

### Tenant Isolation

- [ ] User from Clinic A cannot see Clinic B data
- [ ] API responses never contain data from other clinics
- [ ] TenantContext is always cleared after request completes

### Input Validation

- [ ] All endpoints reject malformed input with 422
- [ ] SQL injection attempts are harmless (parameterized queries)
- [ ] Oversized payloads are rejected

### Webhook Security

- [ ] Invalid WhatsApp signature returns 401
- [ ] Valid signature allows message processing
- [ ] Verify token mismatch on GET returns 403
