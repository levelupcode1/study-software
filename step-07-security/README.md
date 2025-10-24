# 7단계: 스프링 시큐리티 및 인증/인가

## 🎯 학습 목표

이 단계에서는 스프링 시큐리티를 사용하여 보안을 구현하는 방법을 학습합니다. JWT 토큰 기반 인증, 사용자 권한 관리, 그리고 보안 필터를 다룹니다.

## 📚 학습 내용

### 1. 스프링 시큐리티 기본 설정
- SecurityConfig 설정
- 인증과 인가의 개념
- 보안 필터 체인
- CORS 설정

### 2. JWT 토큰 기반 인증
- JWT 토큰 생성과 검증
- 토큰 기반 인증 구현
- 리프레시 토큰 처리
- 토큰 만료 관리

### 3. 사용자 권한 관리
- Role과 Authority 구분
- 메서드 레벨 보안
- URL 기반 접근 제어
- 동적 권한 관리

### 4. 보안 필터와 인터셉터
- 커스텀 보안 필터 구현
- 요청/응답 인터셉터
- 로깅과 모니터링

## 🛠️ 실습 예제

### 예제 1: SecurityConfig 설정
```kotlin
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val jwtAuthenticationEntryPoint: JwtAuthenticationEntryPoint,
    private val jwtRequestFilter: JwtRequestFilter
) {
    
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }
    
    @Bean
    fun authenticationManager(
        authConfig: AuthenticationConfiguration
    ): AuthenticationManager {
        return authConfig.authenticationManager
    }
    
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http.csrf { it.disable() }
            .authorizeHttpRequests { authz ->
                authz
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/api/public/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/posts/**").permitAll()
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated()
            }
            .exceptionHandling { it.authenticationEntryPoint(jwtAuthenticationEntryPoint) }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter::class.java)
        
        return http.build()
    }
}
```

### 예제 2: JWT 유틸리티 클래스
```kotlin
@Component
class JwtTokenUtil {
    
    @Value("\${jwt.secret}")
    private lateinit var secret: String
    
    @Value("\${jwt.expiration}")
    private var expiration: Long = 0
    
    fun generateToken(userDetails: UserDetails): String {
        val claims: Map<String, Any> = mapOf(
            "sub" to userDetails.username,
            "authorities" to userDetails.authorities.map { it.authority }
        )
        
        return createToken(claims, userDetails.username)
    }
    
    private fun createToken(claims: Map<String, Any>, subject: String): String {
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(subject)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + expiration))
            .signWith(SignatureAlgorithm.HS512, secret)
            .compact()
    }
    
    fun validateToken(token: String, userDetails: UserDetails): Boolean {
        val username = getUsernameFromToken(token)
        return username == userDetails.username && !isTokenExpired(token)
    }
    
    fun getUsernameFromToken(token: String): String {
        return getClaimFromToken(token) { it.subject }
    }
    
    fun getExpirationDateFromToken(token: String): Date {
        return getClaimFromToken(token) { it.expiration }
    }
    
    private fun <T> getClaimFromToken(token: String, claimsResolver: Function<Claims, T>): T {
        val claims = getAllClaimsFromToken(token)
        return claimsResolver.apply(claims)
    }
    
    private fun getAllClaimsFromToken(token: String): Claims {
        return Jwts.parser()
            .setSigningKey(secret)
            .parseClaimsJws(token)
            .body
    }
    
    private fun isTokenExpired(token: String): Boolean {
        val expiration = getExpirationDateFromToken(token)
        return expiration.before(Date())
    }
}
```

### 예제 3: JWT 인증 필터
```kotlin
@Component
class JwtRequestFilter(
    private val userDetailsService: UserDetailsService,
    private val jwtTokenUtil: JwtTokenUtil
) : OncePerRequestFilter() {
    
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            val token = authHeader.substring(7)
            val username = jwtTokenUtil.getUsernameFromToken(token)
            
            if (username != null && SecurityContextHolder.getContext().authentication == null) {
                val userDetails = userDetailsService.loadUserByUsername(username)
                
                if (jwtTokenUtil.validateToken(token, userDetails)) {
                    val authToken = UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.authorities
                    )
                    authToken.details = WebAuthenticationDetailsSource().buildDetails(request)
                    SecurityContextHolder.getContext().authentication = authToken
                }
            }
        }
        
        filterChain.doFilter(request, response)
    }
}
```

### 예제 4: 인증 컨트롤러
```kotlin
@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val jwtTokenUtil: JwtTokenUtil,
    private val userDetailsService: UserDetailsService,
    private val userService: UserService
) {
    
    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginRequest): ResponseEntity<AuthResponse> {
        return try {
            val authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(
                    loginRequest.username,
                    loginRequest.password
                )
            )
            
            val userDetails = authentication.principal as UserDetails
            val token = jwtTokenUtil.generateToken(userDetails)
            
            val response = AuthResponse(
                token = token,
                type = "Bearer",
                username = userDetails.username,
                authorities = userDetails.authorities.map { it.authority }
            )
            
            ResponseEntity.ok(response)
        } catch (e: BadCredentialsException) {
            ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(AuthResponse(error = "Invalid credentials"))
        }
    }
    
    @PostMapping("/register")
    fun register(@RequestBody @Valid registerRequest: RegisterRequest): ResponseEntity<AuthResponse> {
        return try {
            val user = userService.createUser(registerRequest)
            val userDetails = userDetailsService.loadUserByUsername(user.email)
            val token = jwtTokenUtil.generateToken(userDetails)
            
            val response = AuthResponse(
                token = token,
                type = "Bearer",
                username = userDetails.username,
                authorities = userDetails.authorities.map { it.authority }
            )
            
            ResponseEntity.status(HttpStatus.CREATED).body(response)
        } catch (e: EmailAlreadyExistsException) {
            ResponseEntity.status(HttpStatus.CONFLICT)
                .body(AuthResponse(error = "Email already exists"))
        }
    }
    
    @PostMapping("/refresh")
    fun refreshToken(@RequestBody refreshRequest: RefreshTokenRequest): ResponseEntity<AuthResponse> {
        return try {
            val userDetails = userDetailsService.loadUserByUsername(refreshRequest.username)
            val token = jwtTokenUtil.generateToken(userDetails)
            
            val response = AuthResponse(
                token = token,
                type = "Bearer",
                username = userDetails.username,
                authorities = userDetails.authorities.map { it.authority }
            )
            
            ResponseEntity.ok(response)
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(AuthResponse(error = "Invalid refresh token"))
        }
    }
}
```

### 예제 5: 보안이 적용된 컨트롤러
```kotlin
@RestController
@RequestMapping("/api/posts")
class PostController(
    private val postService: PostService
) {
    
    @GetMapping
    fun getAllPosts(): ResponseEntity<List<Post>> {
        val posts = postService.getAllPosts()
        return ResponseEntity.ok(posts)
    }
    
    @GetMapping("/{id}")
    fun getPostById(@PathVariable id: Long): ResponseEntity<Post> {
        val post = postService.getPostById(id)
        return ResponseEntity.ok(post)
    }
    
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    fun createPost(
        @RequestBody @Valid postRequest: CreatePostRequest,
        authentication: Authentication
    ): ResponseEntity<Post> {
        val username = authentication.name
        val post = postService.createPost(postRequest, username)
        return ResponseEntity.status(HttpStatus.CREATED).body(post)
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @postService.isOwner(#id, authentication.name)")
    fun updatePost(
        @PathVariable id: Long,
        @RequestBody @Valid updateRequest: UpdatePostRequest
    ): ResponseEntity<Post> {
        val post = postService.updatePost(id, updateRequest)
        return ResponseEntity.ok(post)
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @postService.isOwner(#id, authentication.name)")
    fun deletePost(@PathVariable id: Long): ResponseEntity<Void> {
        postService.deletePost(id)
        return ResponseEntity.noContent().build()
    }
}
```

## 🚀 실습 프로젝트: JWT 기반 인증 시스템

### 1. 프로젝트 구조
```
step-07-security/
├── src/main/kotlin/com/example/security/
│   ├── SecurityApplication.kt
│   ├── config/
│   │   └── SecurityConfig.kt
│   ├── controller/
│   │   └── AuthController.kt
│   ├── dto/
│   │   ├── LoginRequest.kt
│   │   ├── RegisterRequest.kt
│   │   └── AuthResponse.kt
│   ├── filter/
│   │   └── JwtRequestFilter.kt
│   ├── service/
│   │   └── UserDetailsServiceImpl.kt
│   └── util/
│       └── JwtTokenUtil.kt
```

## 📝 과제

1. **기본 보안 설정**
   - SecurityConfig를 완성해보세요
   - JWT 토큰 기반 인증을 구현해보세요

2. **권한 관리**
   - Role 기반 접근 제어를 구현해보세요
   - 메서드 레벨 보안을 적용해보세요

3. **고급 보안 기능**
   - 리프레시 토큰을 구현해보세요
   - 토큰 블랙리스트를 관리해보세요

## 🔍 학습 체크리스트

- [ ] 스프링 시큐리티의 기본 개념을 이해했는가?
- [ ] JWT 토큰을 생성하고 검증할 수 있는가?
- [ ] 인증과 인가를 구분해서 구현할 수 있는가?
- [ ] 보안 필터를 커스터마이징할 수 있는가?
- [ ] Role과 Authority를 적절히 사용할 수 있는가?
- [ ] 메서드 레벨 보안을 적용할 수 있는가?

## 📖 추가 학습 자료

- [Spring Security 공식 문서](https://docs.spring.io/spring-security/reference/)
- [JWT 공식 사이트](https://jwt.io/)

---

**다음 단계**: 8단계에서는 테스트 작성 방법을 다룹니다.
