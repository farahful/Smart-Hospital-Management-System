package service.pharmacy;

import model.clinic.Appointment;
import model.clinic.AppointmentStatus;
import model.clinic.QueueTicket;
import pattern.observer.IQueueObserver;
import service.billing.BillingService;
import service.clinic.AppointmentService;
import service.clinic.QueueManager;
import service.people.DoctorService;
import service.people.PatientService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class DashboardService implements IQueueObserver {

    private static final int UPCOMING_DAYS = 7;

    private final PatientService ps;
    private final AppointmentService as;
    private final QueueManager qm;
    private final BillingService bs;
    private final InventoryService inv;
    private final DoctorService ds;
    private int waitingCount;
    private Runnable refreshListener;    // Java interface called when the queue changes

    public DashboardService(PatientService ps, AppointmentService as, QueueManager qm,
                            BillingService bs, InventoryService inv, DoctorService ds) {
        this.ps = ps;
        this.as = as;
        this.qm = qm;
        this.bs = bs;
        this.inv = inv;
        this.ds = ds;
        this.waitingCount = qm.getWaitingCount();
        qm.addObserver(this);
    }

    public Map<String, Object> getStats() {
        LocalDate today = LocalDate.now();
        Map<String, Object> stats = new LinkedHashMap<>();
        put(stats, "todayPatients", () -> as.getByDate(today).stream()
                .map(Appointment::getPatientId).distinct().count());
        put(stats, "todayAppointments", () -> as.getByDate(today).size());
        put(stats, "waitingCount", () -> waitingCount);
        put(stats, "revenueToday", () -> bs.getRevenue(today, today));
        put(stats, "lowStockCount", () -> inv.getLowStock().size());
        put(stats, "doctorsOnDuty", () -> ds.getAllDoctors().stream()
                .filter(d -> d.isActive() && d.getAvailableDays().contains(today.getDayOfWeek()))
                .count());
        return stats;
    }

    public List<Appointment> getUpcomingAppointments(int limit) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        List<Appointment> upcoming = new ArrayList<>();
        for (int i = 0; i < UPCOMING_DAYS; i++) {
            LocalDate day = today.plusDays(i);
            for (Appointment a : as.getByDate(day)) {
                boolean open = a.getStatus() == AppointmentStatus.SCHEDULED
                        || a.getStatus() == AppointmentStatus.CHECKED_IN;
                boolean notPast = day.isAfter(today) || !a.getTime().isBefore(now);
                if (open && notPast) {
                    upcoming.add(a);
                }
            }
        }
        upcoming.sort(Comparator.comparing(Appointment::getDate).thenComparing(Appointment::getTime));
        return new ArrayList<>(upcoming.subList(0, Math.min(limit, upcoming.size())));
    }

    public void setRefreshListener(Runnable r) {
        this.refreshListener = r;
    }

    @Override
    public void onQueueChanged(String doctorId, List<QueueTicket> waiting) {
        waitingCount = qm.getWaitingCount();    // all doctors, not only this one
        if (refreshListener != null) {
            refreshListener.run();
        }
    }

    // If one value fails to load, only that card shows "-"
    // Supplier<Object> is a functional interface that provides a value when its get() method is called.
    // to try and catch not send a direct value
    private void put(Map<String, Object> stats, String key, Supplier<Object> value) {
        try {
            stats.put(key, value.get());
        } catch (RuntimeException e) {
            stats.put(key, "-");
        }
    }
}
