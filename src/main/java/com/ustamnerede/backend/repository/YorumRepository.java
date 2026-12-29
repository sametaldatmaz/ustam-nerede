package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.Yorum;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface YorumRepository extends JpaRepository<Yorum, Long> {

    boolean existsByBookingId(Long randevuId);

    @EntityGraph(attributePaths = "customer")
    @Query("select y from Yorum y where y.provider.id = :ustaId order by y.createdAt desc")
    List<Yorum> yorumlar(@Param("ustaId") Long ustaId);

    @Query("""
            select new com.ustamnerede.backend.repository.PuanOzeti(
                coalesce(avg(r.rating), 0.0), count(r))
            from Yorum r
            where r.provider.id = :providerId
            """)
    PuanOzeti puanOzetiHesapla(@Param("providerId") Long ustaId);

    @Query("select r.booking.id from Yorum r where r.booking.id in :bookingIds")
    Set<Long> yorumlananRandevular(@Param("bookingIds") Collection<Long> randevuIdleri);
}
