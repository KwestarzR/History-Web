package dev.pp.historyweb.api.location;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends JpaRepository<Location, String> {
    Location findByIdUrl(String idUrl);
    boolean existsByIdUrl(String idUrl);
}
