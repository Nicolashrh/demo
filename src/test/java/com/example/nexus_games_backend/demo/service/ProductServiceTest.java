package com.example.nexus_games_backend.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.nexus_games_backend.demo.dto.ProductPatchRequest;
import com.example.nexus_games_backend.demo.dto.ProductRequest;
import com.example.nexus_games_backend.demo.model.Product;
import com.example.nexus_games_backend.demo.repository.ProductRepository;

/** Prueba unitaria de la lógica de ProductService: el repositorio está simulado (mock), no se usa base de datos. */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private Product sample() {
        return new Product(1L, "Figura", "Descripción", 15000, "http://imagen.test/1.jpg", "Acción");
    }

    @Test
    void findById_devuelveElProductoCuandoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample()));

        Product result = service.findById(1L);

        assertThat(result.getName()).isEqualTo("Figura");
        assertThat(result.getPrice()).isEqualTo(15000);
    }

    @Test
    void findById_lanzaNotFoundCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.NOT_FOUND);
    }

    @Test
    void create_guardaElProductoConLosDatosDelRequest() {
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(new ProductRequest("Figura", "Descripción", 15000, "http://imagen.test/1.jpg", "Acción"));

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Figura");
        assertThat(captor.getValue().getPrice()).isEqualTo(15000);
        assertThat(captor.getValue().getImage()).isEqualTo("http://imagen.test/1.jpg");
    }

    @Test
    void update_modificaLosCamposDelProductoExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample()));
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.update(1L, new ProductRequest("Nuevo nombre", "Otra descripción", 20000, "http://imagen.test/2.jpg", "Acción"));

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Nuevo nombre");
        assertThat(result.getPrice()).isEqualTo(20000);
    }

    @Test
    void delete_eliminaElProductoExistente() {
        Product product = sample();
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        service.delete(1L);

        verify(repository).delete(product);
    }

    @Test
    void delete_siNoExisteLanzaNotFoundYNoBorraNada() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.NOT_FOUND);
        verify(repository, never()).delete(any(Product.class));
    }

    @Test
    void patch_modificaSoloLosCamposEnviados() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample()));
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.patch(1L, new ProductPatchRequest(null, null, 20000, null, null));

        assertThat(result.getPrice()).isEqualTo(20000);              // el único campo enviado cambia
        assertThat(result.getName()).isEqualTo("Figura");            // el resto queda igual
        assertThat(result.getDescription()).isEqualTo("Descripción");
        assertThat(result.getImage()).isEqualTo("http://imagen.test/1.jpg");
    }
}
