package org.capstone.repository.jpa;

import jakarta.persistence.LockModeType;
import org.capstone.domain.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :orderId")
    Optional<Order> findByIdForUpdate(@Param("orderId") Long orderId);

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Order> findAllByUserId(Long userId);

    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Order> findWithItemsById(Long id);

    @Query("""
    SELECT DISTINCT o FROM Order o
    JOIN FETCH o.items i
    JOIN FETCH i.product p
    WHERE p.sellerProfile.id = :sellerProfileId
    ORDER BY o.createdAt DESC
""")
    List<Order> findIncomingOrdersBySellerId(@Param("sellerProfileId") Long sellerProfileId);




    boolean existsByUser_Id(Long userId);
}
