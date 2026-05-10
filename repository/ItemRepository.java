package com.university.lost.found.repository;

import com.university.lost.found.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface ItemRepository extends JpaRepository<Item, Long> {

    @Query("SELECT i FROM Item i WHERE " +
           "(:type IS NULL OR i.type = :type) AND " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(:location IS NULL OR LOWER(i.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:userId IS NULL OR i.user.id = :userId) AND " +
           "(:keyword IS NULL OR LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")

    Page<Item> searchItemsAdmin(@Param("type") Item.ItemType type,
                                @Param("status") Item.ItemStatus status,
                                @Param("location") String location,
                                @Param("userId") Long userId,
                                @Param("keyword") String keyword,
                                Pageable pageable);

    @Query("SELECT i FROM Item i WHERE " +
           "(:type IS NULL OR i.type = :type) AND " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(:location IS NULL OR LOWER(i.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:startDate IS NULL OR i.lostDate >= :startDate) AND " +
           "(:endDate IS NULL OR i.lostDate <= :endDate) AND " +
           "(:keyword IS NULL OR LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
           
    List<Item> searchItems(@Param("type") Item.ItemType type,
                           @Param("status") Item.ItemStatus status,
                           @Param("location") String location,
                           @Param("startDate") LocalDate startDate,
                           @Param("endDate") LocalDate endDate,
                           @Param("keyword") String keyword);
    
    List<Item> findByUserId(Long userId);
}
