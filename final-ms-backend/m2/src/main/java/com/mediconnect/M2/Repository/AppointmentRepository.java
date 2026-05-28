package com.mediconnect.M2.Repository;

import com.mediconnect.M2.Models.Appointment;
import com.mediconnect.M2.Models.VisitNature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {


    // 2️⃣ FIXED: Entity field is 'bookedBy' (Long), not a User object
    List<Appointment> findByBookedBy(Long bookedById);

    // 4️⃣ Checks if a slot is booked (Spring Data traverses 'doctor' -> 'id' automatically)
    boolean existsByDoctorIdAndAppointmentDateAndTimeSlot(Long doctorId, LocalDate appointmentDate, String timeSlot);

    List<Appointment> findByDoctorId(Long doctorId);

    // --- ANALYTICS / UTILITY QUERIES ---

    // FIXED: 'a.doctor' is an Object, ':doctorId' is a Long. Use 'a.doctor.id'
    @Query("SELECT DISTINCT a.patient FROM Appointment a WHERE a.doctor.id = :doctorId")
    List<Long> findDistinctPatientIdsByDoctorId(@Param("doctorId") Long doctorId);

    long countByVisitNature(VisitNature visitNature);

    // 2. PIE CHART: Appointment Distribution
    @Query("SELECT new map(CAST(a.mode AS string) as key, COUNT(a) as value) " +
            "FROM Appointment a " +
            "GROUP BY a.mode")
    List<Map<String, Object>> countByModeGroup();

    // 3. LINE GRAPH: Monthly Readmissions
    @Query(value = "SELECT MONTHNAME(appointment_date) as month, COUNT(*) as count " +
            "FROM appointments " +
            "WHERE visit_nature = 'FOLLOW_UP' " +
            "AND appointment_date >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "GROUP BY MONTH(appointment_date), MONTHNAME(appointment_date) " +
            "ORDER BY MONTH(appointment_date)", nativeQuery = true)
    List<Map<String, Object>> getMonthlyReadmissions();

    // Reports: Date Ranges
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.appointmentDate BETWEEN :start AND :end")
    long countByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.visitNature = 'FOLLOW_UP' AND a.appointmentDate BETWEEN :start AND :end")
    long countFollowUpsByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);
}