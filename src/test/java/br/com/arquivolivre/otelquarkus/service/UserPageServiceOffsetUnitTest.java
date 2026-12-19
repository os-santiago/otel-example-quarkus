package br.com.arquivolivre.otelquarkus.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.arquivolivre.otelquarkus.repository.UserRepository;
import io.quarkus.panache.common.Sort;
import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserPageServiceOffsetUnitTest {

    @Mock private UserRepository userRepository;

    @Test
    void offsetBeyondIntRangeIsRejected() {
        when(userRepository.count()).thenReturn(5_000_000_000L);

        assertThatThrownBy(() -> new UserPageService(userRepository).getUsersPage(1073741824, 4))
                .isInstanceOf(BadRequestException.class);
        verify(userRepository, never()).findAll(any(Sort.class));
    }
}
