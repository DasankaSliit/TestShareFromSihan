package com.medistore.medistore.service;

import com.medistore.medistore.dto.RegisterRequest;
import com.medistore.medistore.exception.NotFoundException;
import com.medistore.medistore.model.Role;
import com.medistore.medistore.model.Staff;
import com.medistore.medistore.model.User;
import com.medistore.medistore.repository.StaffRepository;
import com.medistore.medistore.repository.UserRepository;
import com.medistore.medistore.staff.dto.CreateStaffRequest;
import com.medistore.medistore.staff.dto.StaffResponse;
import com.medistore.medistore.staff.dto.UiCreateStaffRequest;
import com.medistore.medistore.staff.dto.UpdateStaffRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
public class StaffService {

    private final StaffRepository staffRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public StaffService(StaffRepository staffRepo,
                        UserRepository userRepo,
                        PasswordEncoder encoder) {
        this.staffRepo = staffRepo;
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    // ================= UI entry-points (flexible bodies) =================

    /** Create using a flexible map body coming from the modal. */
    @Transactional
    public StaffResponse createFromUiMap(Map<String, Object> body) {
        UiCreateStaffRequest ui = new UiCreateStaffRequest();
        ui.setFirstName(s(body.get("firstName")));
        ui.setLastName(s(body.get("lastName")));
        ui.setRole(s(body.get("role"))); // "Admin" / "Staff"
        ui.setEmail(s(body.get("email")));
        // accept both "phone" and "mobileNo"
        String phone = sOr(body, "phone", "mobileNo");
        ui.setPhone(phone);
        ui.setStatus(s(body.get("status"))); // "Online" | "Break" | ...
        Boolean active = b(body.get("active"));
        ui.setActive(active != null ? active : true);
        ui.setTaskCode(s(body.get("taskCode")));
        return createFromUi(ui);
    }

    /** Update using a flexible map body coming from the modal. */
    @Transactional
    public StaffResponse updateFromUiMap(Long id, Map<String, Object> body) {
        UpdateStaffRequest req = new UpdateStaffRequest();
        String first = s(body.get("firstName"));
        String last  = s(body.get("lastName"));
        String phone = sOr(body, "phone", "mobileNo");
        String role  = s(body.get("role"));
        String status= s(body.get("status"));
        Boolean active = b(body.get("active"));
        String task   = s(body.get("taskCode"));

        if (StringUtils.hasText(first)) req.setFirstName(first);
        if (StringUtils.hasText(last))  req.setLastName(last);
        if (StringUtils.hasText(phone)) req.setPhone(phone);
        if (StringUtils.hasText(role))  req.setRole(parseRole(role));
        if (StringUtils.hasText(status))req.setStatus(status);
        if (active != null)             req.setActive(active);
        if (task != null)               req.setTaskCode(task);

        return update(id, req);
    }

    // ================= Original UI DTO entry-point =================
    @Transactional
    public StaffResponse createFromUi(UiCreateStaffRequest ui) {
        CreateStaffRequest req = new CreateStaffRequest();
        req.setFirstName(reqSafe(ui.getFirstName()));
        req.setLastName(reqSafe(ui.getLastName()));
        req.setEmail(normalizeEmail(ui.getEmail()));
        req.setPhone(reqSafe(ui.getPhone()));
        req.setRole(parseRole(ui.getRole()));
        req.setStatus(ui.getStatus());
        req.setActive(ui.isActive());
        req.setTaskCode(emptyToNull(ui.getTaskCode()));
        return create(req);
    }

    // ================= Core create/update =================
    @Transactional
    public StaffResponse create(CreateStaffRequest req) {
        String email = normalizeEmail(req.getEmail());
        if (!StringUtils.hasText(email))
            throw new IllegalArgumentException("Email is required");

        // Ensure a User exists for this email. Create a lightweight User if absent.
        Long userId = req.getUserId();
        if (userId == null) {
            User u = userRepo.findByEmailId(email).orElse(null);
            if (u == null) {
                String username = deriveUsername(null, email);
                User nu = new User();
                nu.setUsername(username);
                nu.setFullName(makeFullName(req.getFirstName(), req.getLastName()));
                nu.setEmailId(email);
                nu.setCountry(null);
                nu.setMobileNo(req.getPhone());
                nu.setPassword(encoder.encode("Temp@12345")); // temp password
                nu.setRole(req.getRole() == null ? Role.STAFF : req.getRole());
                u = userRepo.save(nu);
            }
            userId = u.getId();
        }

        if (staffRepo.existsByEmailIgnoreCase(email))
            throw new IllegalArgumentException("A staff member with this email already exists");

        Staff s = new Staff();
        s.setUserId(userId);
        s.setFirstName(reqSafe(req.getFirstName()));
        s.setLastName(reqSafe(req.getLastName()));
        s.setEmail(email);
        s.setPhone(reqSafe(req.getPhone()));
        s.setRole(req.getRole() == null ? Role.STAFF : req.getRole());
        s.setStatus(parseStatus(req.getStatus()));
        s.setActive(req.isActive());
        s.setTaskCode(emptyToNull(req.getTaskCode()));

        return StaffResponse.of(staffRepo.save(s));
    }

    @Transactional
    public StaffResponse update(Long id, UpdateStaffRequest req) {
        Staff s = staffRepo.findById(id).orElseThrow(() -> new NotFoundException("Staff not found"));

        if (StringUtils.hasText(req.getFirstName())) s.setFirstName(req.getFirstName().trim());
        if (StringUtils.hasText(req.getLastName()))  s.setLastName(req.getLastName().trim());
        if (StringUtils.hasText(req.getPhone()))     s.setPhone(req.getPhone().trim());
        if (req.getRole() != null)                   s.setRole(req.getRole());
        if (StringUtils.hasText(req.getStatus()))    s.setStatus(parseStatus(req.getStatus()));
        if (req.getActive() != null)                 s.setActive(req.getActive());
        if (req.getTaskCode() != null)               s.setTaskCode(emptyToNull(req.getTaskCode()));

        return StaffResponse.of(staffRepo.save(s));
    }

    @Transactional
    public StaffResponse setStatus(Long id, String status) {
        Staff s = staffRepo.findById(id).orElseThrow(() -> new NotFoundException("Staff not found"));
        s.setStatus(parseStatus(status));
        return StaffResponse.of(staffRepo.save(s));
    }

    @Transactional
    public void delete(Long id) {
        Staff s = staffRepo.findById(id).orElseThrow(() -> new NotFoundException("Staff not found"));
        staffRepo.delete(s);
    }

    // ================= Queries =================
    @Transactional(readOnly = true)
    public List<StaffResponse> list() {
        return staffRepo.findAll().stream().map(StaffResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public StaffResponse get(Long id) {
        Staff s = staffRepo.findById(id).orElseThrow(() -> new NotFoundException("Staff not found"));
        return StaffResponse.of(s);
    }

    // ================= Helpers =================
    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
    private String deriveUsername(String requested, String email) {
        if (StringUtils.hasText(requested)) return requested.trim();
        if (!StringUtils.hasText(email)) return null;
        int at = email.indexOf('@');
        return at > 0 ? email.substring(0, at) : email;
    }
    private Staff.Status parseStatus(String s) {
        if (!StringUtils.hasText(s)) return Staff.Status.ONLINE;
        String v = s.trim().toUpperCase();
        if (v.startsWith("ONL")) return Staff.Status.ONLINE;
        if (v.startsWith("OFF")) return Staff.Status.OFFLINE;
        if (v.startsWith("BRE")) return Staff.Status.BREAK;
        if (v.startsWith("LEA")) return Staff.Status.LEAVE;
        if (v.startsWith("INA")) return Staff.Status.INACTIVE;
        return Staff.Status.valueOf(v);
    }
    private Role parseRole(String s) {
        if (!StringUtils.hasText(s)) return Role.STAFF;
        String v = s.trim().toUpperCase();
        if (v.startsWith("ADM")) return Role.ADMIN;
        return Role.STAFF;
    }
    private String makeFullName(String f, String l) {
        f = reqSafe(f); l = reqSafe(l);
        return (f + " " + l).trim();
    }
    private String reqSafe(String s) { return s == null ? "" : s.trim(); }
    private String emptyToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    // small mapping helpers for flexible bodies
    private static String s(Object o) { return o == null ? null : o.toString().trim(); }
    private static String sOr(Map<String, Object> m, String a, String b) {
        String v = s(m.get(a));
        return StringUtils.hasText(v) ? v : s(m.get(b));
    }
    private static Boolean b(Object o) {
        if (o == null) return null;
        if (o instanceof Boolean bo) return bo;
        String v = o.toString().trim().toLowerCase();
        if (!StringUtils.hasText(v)) return null;
        return v.equals("true") || v.equals("1") || v.equals("yes") || v.equals("on");
    }
}
