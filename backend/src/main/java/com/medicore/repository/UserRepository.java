package com.medicore.repository;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);
    boolean existsByEmail(String email);
    List<User> findByEnabledFalseOrderByCreatedAtAsc();
    @Query("select distinct u from User u join u.roles r where r.name = :roleName "
            + "and u.enabled = true and u.deletedAt is null "
            + "and locate(lower(:query), lower(u.email)) > 0 order by u.email")
    List<User> searchActivePatientsByEmail(Role.RoleName roleName, String query, Pageable pageable);
    @Query("select distinct u from User u join u.roles r where r.name in :roles and "
            + "(lower(u.fullName) like lower(concat('%', :query, '%')) "
            + "or lower(u.email) like lower(concat('%', :query, '%')))")
    Page<User> searchManagedAccounts(List<Role.RoleName> roles, String query, Pageable pageable);
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(Role.RoleName roleName);
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name = :roleName "
            + "AND u.enabled = true AND u.deletedAt IS NULL AND u.restrictedAt IS NULL")
    List<User> findActiveUsersByRoleName(@Param("roleName") Role.RoleName roleName);
}
