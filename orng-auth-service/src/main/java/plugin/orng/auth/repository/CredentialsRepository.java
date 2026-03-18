package plugin.orng.auth.repository;

import java.util.*;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.*;
import org.springframework.stereotype.*;

import plugin.orng.auth.entity.*;

@Repository
public interface CredentialsRepository extends JpaRepository<CredentialEntity, Long> {

    @Query("""
        select c.salt
        from CredentialEntity c
        where c.user.id = :userId
        order by c.createdAt desc
        limit 1
        """)
    Optional<String> findLatestSaltByUserId(@Param("userId") Long userId);

    boolean existsByUserIdAndHash(Long userId, String hash);

}
