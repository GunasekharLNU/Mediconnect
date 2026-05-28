package com.mediconnect.ehr1.Repository;

import com.mediconnect.ehr1.Models.EhrRecord;
import com.mediconnect.ehr1.Models.EhrRecordType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface EhrRecordRepository extends JpaRepository<EhrRecord, Long> {

    // 1. FIXED: Entity field is 'patient', not 'patientId'
    Optional<EhrRecord> findFirstByPatientOrderByCreatedAtDesc(Long patient);

    // FIXED: Entity field is 'patient'
    Optional<EhrRecord> findFirstByPatientAndEhrRecordTypeOrderByCreatedAtDesc(Long patient, EhrRecordType type);

    // FIXED: Entity field is 'patient'
    List<EhrRecord> findByPatientOrderByCreatedAtDesc(Long patient);

    // 2. KPI CARD: Recovery Rate
    @Query("SELECT CASE WHEN COUNT(e) > 0 " +
            "THEN (COUNT(CASE WHEN e.outcome = 'RECOVERED' THEN 1 END) * 100.0 / COUNT(e)) " +
            "ELSE 0 END " +
            "FROM EhrRecord e")
    Double getRecoveryRate();

    // 3. BAR CHART: Patient Status Distribution
    @Query("SELECT new map(CAST(e.patientStatus AS string) as key, COUNT(e) as value) " +
            "FROM EhrRecord e " +
            "WHERE e.id = (" +
            "    SELECT MAX(sub.id) " +
            "    FROM EhrRecord sub " +
            "    WHERE sub.patient = e.patient" +
            ") " +
            "GROUP BY e.patientStatus")
    List<Map<String, Object>> countByPatientStatusGroup();

    // 4. LINE GRAPH: Monthly Recoveries (Native Query)
    @Query(value = "SELECT MONTHNAME(created_at) as month, COUNT(*) as count " +
            "FROM ehr_records " +
            "WHERE outcome = 'RECOVERED' " +
            "AND created_at >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "GROUP BY MONTH(created_at), MONTHNAME(created_at) " +
            "ORDER BY MONTH(created_at)", nativeQuery = true)
    List<Map<String, Object>> getMonthlyRecoveries();

    @Query(value = "SELECT MONTHNAME(created_at) as month, COUNT(*) as count " +
            "FROM ehr_records " +
            "WHERE patient_status = 'INPATIENT' " +
            "AND created_at >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "GROUP BY MONTH(created_at), MONTHNAME(created_at) " +
            "ORDER BY MONTH(created_at)", nativeQuery = true)
    List<Map<String, Object>> getMonthlyAdmitted();

    @Query(value = "SELECT MONTHNAME(created_at) as month, COUNT(*) as count " +
            "FROM ehr_records " +
            "WHERE patient_status = 'DISCHARGED' " +
            "AND created_at >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "GROUP BY MONTH(created_at), MONTHNAME(created_at) " +
            "ORDER BY MONTH(created_at)", nativeQuery = true)
    List<Map<String, Object>> getMonthlyDischarged();


    // 7. DISEASE/DIAGNOSIS DISTRIBUTION
    @Query(value = "SELECT JSON_UNQUOTE(JSON_EXTRACT(description, '$.diagnosisName')) as disease, " +
            "COUNT(*) as count " +
            "FROM ehr_records " +
            "WHERE ehr_record_type = 'DIAGNOSIS' " +
            "AND created_at >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "AND JSON_EXTRACT(description, '$.diagnosisName') IS NOT NULL " +
            "GROUP BY disease " +
            "ORDER BY count DESC", nativeQuery = true)
    List<Map<String, Object>> getDiagnosisDistribution();

    // 5. REPORT GENERATION (Date Ranges)
    @Query("SELECT COUNT(e) FROM EhrRecord e WHERE e.patientStatus = 'INPATIENT' AND e.createdAt BETWEEN :start AND :end")
    long countAdmittedByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(e) FROM EhrRecord e WHERE e.patientStatus = 'DISCHARGED' AND e.createdAt BETWEEN :start AND :end")
    long countDischargedByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(e) FROM EhrRecord e WHERE e.outcome = 'RECOVERED' AND e.createdAt BETWEEN :start AND :end")
    long countRecoveredByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(e) FROM EhrRecord e WHERE e.createdAt BETWEEN :start AND :end")
    long countTotalByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}