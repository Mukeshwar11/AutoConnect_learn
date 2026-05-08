//package com.autoconnect.repository;
//
//import com.autoconnect.entity.Part;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.Optional;
//
//public interface PartRepository extends JpaRepository<Part, Long> {
//    Optional<Part> findByPartNumber(String partNumber);
//}

package com.autoconnect.repository;

import com.autoconnect.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PartRepository extends JpaRepository<Part, Long> {
    // This asks the DB: "Find the part that matches this partNumber"
    Optional<Part> findByPartNumber(String partNumber);
}