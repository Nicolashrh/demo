package com.example.nexus_games_backend.demo.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

/**
 * Pruebas de integración: levantan toda la aplicación (controladores, seguridad JWT, servicios,
 * repositorios y base H2 en memoria) y llaman a los endpoints como lo haría el frontend.
 */
@SpringBootTest
@ActiveProfiles("dev")
class ApiIntegrationTest {

    private static final String ADMIN_EMAIL = "admin@nexus.cl";
    private static final String ADMIN_PASSWORD = "Admin12345";   // valores por defecto del application.yaml

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Se agrega la cadena de filtros de Spring Security para que el JWT y los roles se apliquen de verdad.
        mockMvc = MockMvcBuilders.webAppContextSetup(context).addFilters(springSecurityFilterChain).build();
    }

    // ---------- helpers ----------

    private String loginAndGetAccessToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"%s"}""".formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
    }

    private String adminToken() throws Exception {
        return loginAndGetAccessToken(ADMIN_EMAIL, ADMIN_PASSWORD);
    }

    /** Registra un usuario común nuevo y devuelve su access token. */
    private String newUserToken() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@test.cl";
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Usuario Test","email":"%s","password":"clave12345"}""".formatted(email)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
    }

    private static final String PRODUCT_JSON = """
            {"name":"Producto de prueba","description":"Descripción","price":5000,"image":"http://imagen.test/p.jpg"}""";

    // ---------- productos: lectura pública ----------

    @Test
    void listarProductos_esPublicoYTraeLinksHateoas() throws Exception {
        mockMvc.perform(get("/api/v1/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.products").isArray())
                .andExpect(jsonPath("$._embedded.products[0].name").exists())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void obtenerProductoInexistente_devuelve404() throws Exception {
        mockMvc.perform(get("/api/v1/products/999999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // ---------- productos: escritura solo ADMIN ----------

    @Test
    void crearProducto_sinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(PRODUCT_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crearProducto_conRolUserDevuelve403() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                .header("Authorization", "Bearer " + newUserToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(PRODUCT_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void crudDeProductos_comoAdmin() throws Exception {
        String token = "Bearer " + adminToken();

        // CREATE
        MvcResult created = mockMvc.perform(post("/api/v1/products")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(PRODUCT_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Producto de prueba"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andReturn();
        long id = ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id")).longValue();

        // READ
        mockMvc.perform(get("/api/v1/products/" + id).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(5000));

        // UPDATE
        mockMvc.perform(put("/api/v1/products/" + id)
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Nombre editado","description":"Otra","price":7000,"image":"http://imagen.test/q.jpg"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nombre editado"))
                .andExpect(jsonPath("$.price").value(7000));

        // PATCH (solo el precio; el nombre se conserva)
        mockMvc.perform(patch("/api/v1/products/" + id)
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"price":9000}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(9000))
                .andExpect(jsonPath("$.name").value("Nombre editado"));

        // DELETE
        mockMvc.perform(delete("/api/v1/products/" + id).header("Authorization", token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/products/" + id).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearProducto_conDatosInvalidosDevuelve400ConMensaje() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                .header("Authorization", "Bearer " + adminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"","description":"x","price":-5,"image":"http://imagen.test/p.jpg"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    // ---------- autenticación ----------

    @Test
    void login_conCredencialesIncorrectasDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"clave-incorrecta"}""".formatted(ADMIN_EMAIL)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registro_conCorreoRepetidoDevuelve409() throws Exception {
        String body = """
                {"name":"Repetido","email":"repetido-%s@test.cl","password":"clave12345"}""".formatted(UUID.randomUUID());
        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void registro_conContrasenaCortaDevuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Ana","email":"corta@test.cl","password":"123"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void me_devuelveElUsuarioDelToken_ySinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void refresh_conRefreshTokenValidoEntregaNuevosTokens_yConUnAccessTokenFalla() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"%s"}""".formatted(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        String json = login.getResponse().getContentAsString();
        String refreshToken = JsonPath.read(json, "$.refreshToken");
        String accessToken = JsonPath.read(json, "$.accessToken");

        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"refreshToken":"%s"}""".formatted(refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());

        // Un access token no puede usarse para renovar
        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"refreshToken":"%s"}""".formatted(accessToken)))
                .andExpect(status().isUnauthorized());
    }

    // ---------- contacto ----------

    @Test
    void enviarContacto_esPublico_yConDatosInvalidosDevuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Ana","email":"ana@test.cl","mensaje":"Hola, tengo una consulta"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());

        mockMvc.perform(post("/api/v1/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Ana","email":"no-es-un-correo","mensaje":"Hola"}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarMensajesDeContacto_soloAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/contact")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/contact").header("Authorization", "Bearer " + newUserToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/contact").header("Authorization", "Bearer " + adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
