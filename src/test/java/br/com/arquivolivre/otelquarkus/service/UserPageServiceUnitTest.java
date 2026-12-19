package br.com.arquivolivre.otelquarkus.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.arquivolivre.otelquarkus.model.User;
import br.com.arquivolivre.otelquarkus.model.UserPage;
import br.com.arquivolivre.otelquarkus.repository.UserRepository;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Sort;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserPageServiceUnitTest {

    @Mock private UserRepository userRepository;
    @Mock private PanacheQuery<User> query;

    @Test
    void firstPage() {
        User u1 = new User("User One", "one@example.com", null);
        User u2 = new User("User Two", "two@example.com", null);
        when(userRepository.count()).thenReturn(5L);
        when(userRepository.findAll(any(Sort.class))).thenReturn(query);
        when(query.page(anyInt(), anyInt())).thenReturn(query);
        when(query.list()).thenReturn(List.of(u1, u2));

        UserPage result = new UserPageService(userRepository).getUsersPage(0, 2);

        assertThat(result.items()).containsExactly(u1, u2);
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isEqualTo(5L);
        assertThat(result.totalPages()).isEqualTo(3L);
    }

    @Test
    void pastLastPageIsEmpty() {
        when(userRepository.count()).thenReturn(5L);

        UserPage result = new UserPageService(userRepository).getUsersPage(3, 2);

        assertThat(result.items()).isEmpty();
        assertThat(result.totalElements()).isEqualTo(5L);
        assertThat(result.totalPages()).isEqualTo(3L);
        verify(userRepository, never()).findAll(any(Sort.class));
    }

    @Test
    void hugePageDoesNotOverflow() {
        when(userRepository.count()).thenReturn(5L);

        UserPage result = new UserPageService(userRepository).getUsersPage(1073741824, 4);

        assertThat(result.items()).isEmpty();
        assertThat(result.totalElements()).isEqualTo(5L);
        verify(userRepository, never()).findAll(any(Sort.class));
    }
}
