package com.mediconnect.Admin.Services;

import com.mediconnect.Admin.Controllers.AppointmentAnalyticsClient;
import com.mediconnect.Admin.Controllers.EhrAnalyticsClient;
import com.mediconnect.Admin.Controllers.PatientClient;
import com.mediconnect.Admin.Models.ReportSchema;
import com.mediconnect.Admin.Repository.ReportRepository;
import com.mediconnect.Admin.dto.AnalyticsResponseDto;
import com.mediconnect.Admin.dto.DashboardDataResponse;
import com.mediconnect.Admin.dto.GenerateRequestDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.*;

@Service
public class AdminDataService {

    // MICROSERVICE CHANGE: Inject Clients, NOT Repositories from other modules
    @Autowired private PatientClient patientClient; // Connects to M1
    @Autowired private AppointmentAnalyticsClient appointmentClient; // Connects to M2
    @Autowired private EhrAnalyticsClient ehrClient; // Connects to M3

    @Autowired
    private ReportRepository reportRepository; // Local Module 5 DB (This is correct)

    // ==========================================================
    // 1. DASHBOARD STATS (Aggregates Data via Network)
    // ==========================================================
    public DashboardDataResponse getFullDashboardStats() {
        DashboardDataResponse dto = new DashboardDataResponse();

        // A. KPI CARDS (Fetch from M1, M2, M3)
        // M1: Total Patients
        try {
            dto.setTotalPatients(patientClient.getTotalPatients());
        } catch (Exception e) {
            dto.setTotalPatients(0L); // Fallback if M1 is down
        }

        // M2: Total Appointments
        dto.setTotalAppointments(appointmentClient.getTotalAppointments());

        // M3: Recovery Rate
        Double recRate = ehrClient.getRecoveryRate();
        dto.setRecoveryRate(recRate != null ? Math.round(recRate * 10.0) / 10.0 : 0.0);

        // M2: Readmission Rate
        long totalAppts = appointmentClient.getTotalAppointments();
        long followUps = appointmentClient.getReadmissionCount();
        double readmissionRate = (totalAppts > 0) ? ((double) followUps / totalAppts) * 100 : 0.0;
        dto.setReadmissionRate(Math.round(readmissionRate * 10.0) / 10.0);

        // B. PIE CHART (Data from M2)
        List<Map<String, Object>> modeRaw = appointmentClient.getModeDistribution();
        Map<String, Long> modeMap = new HashMap<>();
        for (Map<String, Object> row : modeRaw) {
            String key = (String) row.get("key");
            Number value = (Number) row.get("value");
            modeMap.put(key, value.longValue());
        }
        dto.setAppointmentDistribution(modeMap);

        // C. BAR CHART (Data from M3)
        List<Map<String, Object>> statusRaw = ehrClient.getStatusDistribution();
        Map<String, Long> statusMap = new HashMap<>();
        for (Map<String, Object> row : statusRaw) {
            String key = (String) row.get("key");
            Number value = (Number) row.get("value");
            statusMap.put(key, value.longValue());
        }
        dto.setPatientStatusDistribution(statusMap);

        // D. MONTHLY TRENDS (Merge M2 & M3 Data)
        List<Map<String, Object>> readmissionStats = appointmentClient.getMonthlyReadmissions();
        List<Map<String, Object>> recoveryStats = ehrClient.getMonthlyRecoveries();

        dto.setMonthlyTrends(mergeTrends(readmissionStats, recoveryStats));

        return dto;
    }

    // ==========================================================
    // 2. REPORT GENERATION (Uses Date Ranges)
    // ==========================================================
    public void setReport(GenerateRequestDto request){
        ReportSchema reportSchema = new ReportSchema();
        LocalDate start;
        LocalDate end;
        String label;
        LocalDate selected = request.getSelectedDate();

        // 1. CALCULATE DATE RANGE
        switch (request.getFrequency().toUpperCase()) {
            case "DAILY":
                start = selected;
                end = selected;
                label = "Daily Report: " + selected.toString();
                break;

            case "WEEKLY":
                start = selected.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                end = selected.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
                int weekNum = selected.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
                label = "Week " + weekNum + " (" + start + " to " + end + ")";
                break;

            case "MONTHLY":
                start = selected.with(TemporalAdjusters.firstDayOfMonth());
                end = selected.with(TemporalAdjusters.lastDayOfMonth());
                label = "Monthly Report: " + selected.getMonth() + " " + selected.getYear();
                break;

            default:
                throw new IllegalArgumentException("Invalid Frequency");
        }

        // 2. FETCH STATS VIA FEIGN (Pass Date Range to other modules)
        // M2: Appointment Counts
        long totalAppts = appointmentClient.getAppointmentCountsByRange(start, end);
        long followUps = appointmentClient.getFollowUpCountsByRange(start, end);

        // M3: EHR Counts
        long admitted = ehrClient.getAdmittedCount(start, end);
        long discharged = ehrClient.getDischargedCount(start, end);
        long recovered = ehrClient.getRecoveredCount(start, end);
        long totalEhr = ehrClient.getTotalCount(start, end);

        // 3. CALCULATE RATES
        double recRate = (totalEhr > 0) ? ((double) recovered / totalEhr) * 100 : 0.0;
        double readmitRate = (totalAppts > 0) ? ((double) followUps / totalAppts) * 100 : 0.0;

        int randomNum = new Random().nextInt(900) + 100;

        // 4. SAVE TO LOCAL DB
        reportSchema.setId("RPT-" + randomNum);
        reportSchema.setGeneratedDate(LocalDateTime.now());
        reportSchema.setInPatients(Math.toIntExact(admitted));
        reportSchema.setOutPatients(Math.toIntExact(discharged));
        reportSchema.setRateRecovery((int) Math.round(recRate));
        reportSchema.setRateReadmission((int) Math.round(readmitRate));
        reportSchema.setPeriod(label);

        reportRepository.save(reportSchema);
    }

    // ==========================================================
    // 3. ANALYTICS (Advanced Filtering)
    // ==========================================================
    public AnalyticsResponseDto getAnalyticsData(String period, String patientType, String department, String metric){
        List<AnalyticsResponseDto.RecoveryReadmissionTrendDto> recoveryTrend = new ArrayList<>();
        List<AnalyticsResponseDto.InOutTrendDto> inOutTrend = new ArrayList<>();
        List<AnalyticsResponseDto.DiseaseReadmissionTrendDto> diseaseStats = new ArrayList<>();
        List<String> insights = new ArrayList<>();

        try {
            // Determine which months to show based on period filter
            int monthsToShow = getMonthsFromPeriod(period);
            String[] allMonths = {"January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"};
            
            // Get current month index
            int currentMonth = LocalDate.now().getMonthValue() - 1; // 0-indexed
            List<String> filteredMonths = new ArrayList<>();
            
            // Select months based on period (going backwards from current month)
            for (int i = 0; i < monthsToShow; i++) {
                int monthIndex = (currentMonth - i + 12) % 12;
                if (monthIndex < 0) monthIndex += 12;
                filteredMonths.add(0, allMonths[monthIndex]);
            }

            // 1. Recovery vs Readmission Trend (by month)
            // Only show if metric is 'all', 'recovery', or 'readmission'
            if (metric.equals("all") || metric.equals("recovery") || metric.equals("readmission")) {
                List<Map<String, Object>> recoveries = ehrClient.getMonthlyRecoveries();
                List<Map<String, Object>> readmissions = appointmentClient.getMonthlyReadmissions();
                
                for (String month : filteredMonths) {
                    long recoveryCount = recoveries.stream()
                            .filter(m -> month.equalsIgnoreCase((String) m.get("month")))
                            .map(m -> ((Number) m.get("count")).longValue())
                            .findFirst().orElse(0L);

                    long readmissionCount = readmissions.stream()
                            .filter(m -> month.equalsIgnoreCase((String) m.get("month")))
                            .map(m -> ((Number) m.get("count")).longValue())
                            .findFirst().orElse(0L);

                    // Calculate rates (as percentages)
                    double totalEvents = recoveryCount + readmissionCount;
                    double recoveryRate = (totalEvents > 0) ? (recoveryCount * 100.0 / totalEvents) : 0.0;
                    double readmissionRate = (totalEvents > 0) ? (readmissionCount * 100.0 / totalEvents) : 0.0;

                    recoveryTrend.add(new AnalyticsResponseDto.RecoveryReadmissionTrendDto(
                            month, 
                            Math.round(recoveryRate * 10.0) / 10.0, 
                            Math.round(readmissionRate * 10.0) / 10.0
                    ));
                }
            }

            // 2. In vs Out Patient Trend (by month)
            // Apply patientType filter
            List<Map<String, Object>> admitted = ehrClient.getMonthlyAdmitted();
            List<Map<String, Object>> discharged = ehrClient.getMonthlyDischarged();

            for (String month : filteredMonths) {
                int inCount = 0;
                int outCount = 0;
                
                // Apply patientType filter
                if (patientType.equals("all") || patientType.equals("in")) {
                    inCount = admitted.stream()
                            .filter(m -> month.equalsIgnoreCase((String) m.get("month")))
                            .map(m -> ((Number) m.get("count")).intValue())
                            .findFirst().orElse(0);
                }

                if (patientType.equals("all") || patientType.equals("out")) {
                    outCount = discharged.stream()
                            .filter(m -> month.equalsIgnoreCase((String) m.get("month")))
                            .map(m -> ((Number) m.get("count")).intValue())
                            .findFirst().orElse(0);
                }

                inOutTrend.add(new AnalyticsResponseDto.InOutTrendDto(month, inCount, outCount));
            }

            // 3. Disease Readmission Statistics
            // Apply department filter if not 'all'
            List<Map<String, Object>> diagnosisData = ehrClient.getDiagnosisDistribution();
            long totalFollowUps = appointmentClient.getReadmissionCount();
            long totalAppts = appointmentClient.getTotalAppointments();
            
            double overallReadmissionRate = (totalAppts > 0) ? (totalFollowUps * 100.0 / totalAppts) : 0.0;
            
            for (Map<String, Object> row : diagnosisData) {
                String diseaseName = (String) row.get("disease");
                Long count = ((Number) row.get("count")).longValue();
                
                if (diseaseName != null && !diseaseName.isEmpty() && !"null".equals(diseaseName)) {
                    // Apply department filter (check if disease relates to department)
                    if (department.equals("all") || diseaseMatchesDepartment(diseaseName, department)) {
//                        double rate = Math.round(overallReadmissionRate * 10.0) / 10.0;
                        diseaseStats.add(new AnalyticsResponseDto.DiseaseReadmissionTrendDto(diseaseName, count));
                    }
                }
            }
            
            // Limit to top 10 diseases
            if (diseaseStats.size() > 10) {
                diseaseStats = diseaseStats.subList(0, 10);
            }

//            // Add insights about filters applied
//            insights.add("Showing data for " + getPeriodLabel(period));
//            if (!patientType.equals("all")) {
//                insights.add("Filtered by patient type: " + patientType.toUpperCase());
//            }
//            if (!department.equals("all")) {
//                insights.add("Filtered by department: " + department);
//            }
//            if (!metric.equals("all")) {
//                insights.add("Showing only " + metric + " metrics");
//            }

        } catch (Exception e) {
            insights.add("Error fetching analytics: " + e.getMessage());
        }

        return new AnalyticsResponseDto(
                recoveryTrend,
                inOutTrend,
                diseaseStats

        );
    }

    // Helper: Convert period string to number of months
    private int getMonthsFromPeriod(String period) {
        switch (period.toLowerCase()) {
            case "1m": return 1;
            case "3m": return 3;
            case "6m": return 6;
            case "12m": return 12;
            default: return 12;
        }
    }

    // Helper: Get readable period label
    private String getPeriodLabel(String period) {
        switch (period.toLowerCase()) {
            case "1m": return "Last 1 Month";
            case "3m": return "Last 3 Months";
            case "6m": return "Last 6 Months";
            case "12m": return "Last 12 Months";
            default: return "Last 12 Months";
        }
    }

    // Helper: Check if disease relates to department (simple keyword matching)
    private boolean diseaseMatchesDepartment(String disease, String department) {
        String diseaseLower = disease.toLowerCase();
        String deptLower = department.toLowerCase();
        
        // Simple keyword matching - in a real system, you'd have a proper mapping table
        switch (deptLower) {
            case "cardiology":
                return diseaseLower.contains("heart") || diseaseLower.contains("cardio") || 
                       diseaseLower.contains("hypertension") || diseaseLower.contains("arrhythmia");
            case "neurology":
                return diseaseLower.contains("brain") || diseaseLower.contains("neuro") || 
                       diseaseLower.contains("stroke") || diseaseLower.contains("seizure") ||
                       diseaseLower.contains("migraine") || diseaseLower.contains("alzheimer");
            case "gynecology":
                return diseaseLower.contains("gyneco") || diseaseLower.contains("uterine") || 
                       diseaseLower.contains("ovarian") || diseaseLower.contains("pregnancy");
            case "oncology":
                return diseaseLower.contains("cancer") || diseaseLower.contains("tumor") || 
                       diseaseLower.contains("oncology") || diseaseLower.contains("malignant");
            case "psychiatry":
                return diseaseLower.contains("depression") || diseaseLower.contains("anxiety") || 
                       diseaseLower.contains("psychiatric") || diseaseLower.contains("mental");
            case "dermatology":
                return diseaseLower.contains("skin") || diseaseLower.contains("dermat") || 
                       diseaseLower.contains("eczema") || diseaseLower.contains("psoriasis");
            case "orthopedics":
                return diseaseLower.contains("bone") || diseaseLower.contains("fracture") || 
                       diseaseLower.contains("arthritis") || diseaseLower.contains("joint");
            case "pediatrics":
                return diseaseLower.contains("pediatric") || diseaseLower.contains("child") || 
                       diseaseLower.contains("infant");
            case "diagnostics":
                return true; // Diagnostics can apply to all
            default:
                return true; // If unknown department, include all
        }
    }

    // --- Helper: Merge Trends ---
    private List<Map<String, Object>> mergeTrends(List<Map<String, Object>> readmissions, List<Map<String, Object>> recoveries) {
        List<Map<String, Object>> merged = new ArrayList<>();
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};

        for (String month : months) {
            Map<String, Object> point = new HashMap<>();
            point.put("month", month);

            long rCount = readmissions.stream()
                    .filter(m -> month.equalsIgnoreCase((String) m.get("month")))
                    .map(m -> ((Number) m.get("count")).longValue())
                    .findFirst().orElse(0L);
            point.put("readmitted", rCount);

            long recCount = recoveries.stream()
                    .filter(m -> month.equalsIgnoreCase((String) m.get("month")))
                    .map(m -> ((Number) m.get("count")).longValue())
                    .findFirst().orElse(0L);
            point.put("recovered", recCount);

            merged.add(point);
        }
        return merged;
    }

    public List<ReportSchema> getAllReports() {
        return reportRepository.findAllByOrderByGeneratedDateDesc();
    }
}