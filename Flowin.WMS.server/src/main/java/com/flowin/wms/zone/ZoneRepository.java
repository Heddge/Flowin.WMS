package com.flowin.wms.zone;

import com.flowin.wms.rack.Rack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Integer> {
    @Query("select r from Rack r where r.zone.zoneId = :zoneId")
    List<Rack> getRelatedRacks(Integer zoneId);
}
