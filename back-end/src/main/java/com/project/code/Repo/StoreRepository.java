package com.project.code.Repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.code.Model.Store;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long>{
    
    List<Store> findBySubName(String pname);

}
