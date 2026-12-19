package br.com.arquivolivre.otelquarkus.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.arquivolivre.otelquarkus.model.User;
import br.com.arquivolivre.otelquarkus.model.UserPage;
import br.com.arquivolivre.otelquarkus.service.UserService;
import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserResourcePageTest {

    @Mock private UserService userService;

    @InjectMocks private UserResource userResource;

    @Test
    void validPageReturnsOk() {
        User u = new User("John Doe", "john@example.com", "bio");
        u.id = 1L;
        UserPage page = new UserPage(List.of(u), 0, 2, 5, 3);
        when(userService.getUsersPage(0, 2)).thenReturn(page);

        Response response = userResource.getUsersPage(0, 2);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getEntity()).isEqualTo(page);
    }

    @Test
    void pastLastPageReturnsOkWithEmptyItems() {
        UserPage page = new UserPage(Collections.emptyList(), 3, 2, 5, 3);
        when(userService.getUsersPage(3, 2)).thenReturn(page);

        Response response = userResource.getUsersPage(3, 2);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(((UserPage) response.getEntity()).items()).isEmpty();
    }

    @Test
    void negativePageReturnsBadRequest() {
        assertThat(userResource.getUsersPage(-1, 2).getStatus()).isEqualTo(400);
        verify(userService, never()).getUsersPage(-1, 2);
    }

    @Test
    void zeroSizeReturnsBadRequest() {
        assertThat(userResource.getUsersPage(0, 0).getStatus()).isEqualTo(400);
    }

    @Test
    void oversizedReturnsBadRequest() {
        assertThat(userResource.getUsersPage(0, 101).getStatus()).isEqualTo(400);
    }

    @Test
    void maxSizeAccepted() {
        UserPage page = new UserPage(Collections.emptyList(), 0, 100, 0, 0);
        when(userService.getUsersPage(0, 100)).thenReturn(page);
        assertThat(userResource.getUsersPage(0, 100).getStatus()).isEqualTo(200);
    }
}
