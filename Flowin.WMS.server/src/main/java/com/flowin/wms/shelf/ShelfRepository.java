package com.flowin.wms.shelf;

import com.flowin.wms.bin.Bin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShelfRepository extends JpaRepository<Shelf, Integer> {
    @Query("select coalesce(sum(lb.count)) from Bin b join LocationBalance lb on b.binId = lb.location.locationId where b.shelf.shelfId = :shelfId")
    public Integer checkCountOfSkusInRelatedBins(Integer shelfId);

    @Query("select b from Bin b where b.shelf.shelfId = :shelfId")
    public List<Bin> getRelatedBins(Integer shelfId);
}
