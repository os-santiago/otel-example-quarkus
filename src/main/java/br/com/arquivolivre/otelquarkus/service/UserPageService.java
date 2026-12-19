package br.com.arquivolivre.otelquarkus.service;

import br.com.arquivolivre.otelquarkus.model.User;
import br.com.arquivolivre.otelquarkus.model.UserPage;
import br.com.arquivolivre.otelquarkus.repository.UserRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import java.util.List;

/** Paginated user listing ordered by id ascending. */
@ApplicationScoped
public class UserPageService {

    @Inject UserRepository userRepository;

    public UserPageService() {}

    public UserPageService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserPage getUsersPage(int page, int size) {
        long total = userRepository.count();
        long totalPages = (total + size - 1) / size;
        long offset = (long) page * (long) size;
        if (offset >= total) {
            return new UserPage(List.of(), page, size, total, totalPages);
        }
        if (offset > Integer.MAX_VALUE) {
            throw new BadRequestException("page * size exceeds the supported offset range");
        }
        List<User> items = userRepository.findAll(Sort.ascending("id")).page(page, size).list();
        return new UserPage(items, page, size, total, totalPages);
    }
}
