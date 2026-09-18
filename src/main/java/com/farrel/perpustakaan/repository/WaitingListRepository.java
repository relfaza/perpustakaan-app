package com.farrel.perpustakaan.repository;

import com.farrel.perpustakaan.model.WaitingList;
import java.util.List;

public interface WaitingListRepository {
    void save(WaitingList waitingList);
    List<WaitingList> findByBukuId(int id);
    void delete(int id);
}
