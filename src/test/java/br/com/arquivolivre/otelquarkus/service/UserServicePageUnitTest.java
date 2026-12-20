package br.com.arquivolivre.otelquarkus.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.arquivolivre.otelquarkus.model.User;
import br.com.arquivolivre.otelquarkus.model.UserPage;
import br.com.arquivolivre.otelquarkus.repository.UserRepository;
import io.opentelemetry.api.metrics.MeterProvider;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserServicePageUnitTest {

    private UserRepository repository;
    private UserService service;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        when(repository.countUsers()).thenReturn(5L);
        service = new UserService(repository, MeterProvider.noop().get("test"));
    }

    @Test
    void middlePageHasMetadata() {
        List<User> two = List.of(new User("A", "a@x.com", ""), new User("B", "b@x.com", ""));
        when(repository.findPage(0, 2)).thenReturn(two);

        UserPage page = service.getUsersPage(0, 2);

        assertThat(page.items()).hasSize(2);
        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(5L);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    @Test
    void pastEndSkipsQuery() {
        UserPage page = service.getUsersPage(3, 2);
        assertThat(page.items()).isEmpty();
        assertThat(page.totalElements()).isEqualTo(5L);
        verify(repository, never()).findPage(anyInt(), anyInt());
    }

    @Test
    void hugePageDoesNotOverflow() {
        UserPage page = service.getUsersPage(1073741824, 4);
        assertThat(page.items()).isEmpty();
        assertThat(page.totalElements()).isEqualTo(5L);
        verify(repository, never()).findPage(anyInt(), anyInt());
    }

    @Test
    void defaultSizeGivesOnePage() {
        when(repository.findPage(0, 20)).thenReturn(List.of());
        assertThat(service.getUsersPage(0, 20).totalPages()).isEqualTo(1);
    }

    @Test
    void invalidArgumentsRejected() {
        assertThatThrownBy(() -> service.getUsersPage(-1, 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.getUsersPage(0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.getUsersPage(0, 101))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
