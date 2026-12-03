package com.flowin.wms.rack;

import com.flowin.wms.shelf.Shelf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RackRepository extends JpaRepository<Rack, Integer> {
    @Query("select sh from Shelf sh where sh.rack.rackId = :rackId")
    List<Shelf> getRelatedShelves(Integer rackId);
}
