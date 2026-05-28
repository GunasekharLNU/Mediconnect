package com.mediconnect.Admin.Repository;

import com.mediconnect.Admin.Models.ReportSchema;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<ReportSchema, String> {

    List<ReportSchema> findAllByOrderByGeneratedDateDesc();
}