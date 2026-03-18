package plugin.orng.auth.repository;

import java.time.*;
import java.util.*;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.*;
import org.springframework.stereotype.*;

import plugin.orng.auth.entity.*;

@Repository
public interface TokensRepository extends JpaRepository<TokenEntity, Long> {

    @Query(
        """
                select t
                from tokens t
                where t.refreshJti = :jti
                    and t.expiredAt > :now
            """)
    Optional<TokenEntity> findByRefreshJti(@Param("jti") UUID jti, @Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        """
                update tokens t
                set t.expiredAt = :now
                where t.refreshJti = :jti
            """)
    void softDeleteByRefreshJti(@Param("jti") UUID jti, @Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        """
                update tokens t
                set t.expiredAt = :now
                where t.accessJti = :jti
            """)
    void softDeleteByAccessJti(@Param("jti") UUID jti, @Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        """
                update tokens t
                set t.expiredAt = :now
                where t.user.id = :userId
            """)
    void softDeleteByUserId(@Param("userId") Long userId, @Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        """
                delete from tokens t
                where t.expiredAt < :now
            """)
    int deleteAllExpired(@Param("now") Instant now);

}
