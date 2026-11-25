package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.ComboItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ComboItemRepository extends JpaRepository<ComboItem, Long> {

    @Query("SELECT ci FROM ComboItem ci JOIN FETCH ci.subProduct WHERE ci.combo.id = :comboId")
    List<ComboItem> findByComboId(@Param("comboId") Long comboId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ComboItem ci WHERE ci.combo.id = :comboId")
    void deleteByComboId(@Param("comboId") Long comboId);
}
