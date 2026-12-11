package edu.campus.maintenance.requests;

import edu.campus.maintenance.accounts.*;
import edu.campus.maintenance.catalog.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentRequests {
    private final RequestStore requests;
    private final UserStore users;
    private final CategoryStore categories;
    public StudentRequests(RequestStore requests, UserStore users, CategoryStore categories) {
        this.requests = requests;
        this.users = users;
        this.categories = categories;
    }
    public List<MaintenanceRequest> list(String email) {
        return requests.findByUserEmailOrderByCreatedAtDesc(email);
    }
    public MaintenanceRequest findOwned(Long id, String email) {
        MaintenanceRequest request = requests.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return checkOwner(request, email);
    }
    @Transactional
    public void create(String email, RequestForm form) {
        CampusUser user = users.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        if (user.getRole() != AccountRole.STUDENT) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Category category = findCategory(form.getCategoryId());
        requests.save(new MaintenanceRequest(user, category, form.getTitle().trim(),
            form.getDescription().trim(), form.getLocation().trim()));
    }
    public MaintenanceRequest editable(Long id, String email) {
        MaintenanceRequest request = findOwned(id, email);
        checkPending(request);
        return request;
    }
    @Transactional
    public void edit(Long id, String email, RequestForm form) {
        MaintenanceRequest request = pendingForUpdate(id, email);
        request.updateDetails(findCategory(form.getCategoryId()), form.getTitle().trim(),
            form.getDescription().trim(), form.getLocation().trim());
    }
    @Transactional
    public void cancel(Long id, String email) {
        MaintenanceRequest request = pendingForUpdate(id, email);
        request.setStatus(RequestStatus.CANCELLED);
    }
    private MaintenanceRequest pendingForUpdate(Long id, String email) {
        MaintenanceRequest request = requests.findForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        checkOwner(request, email);
        checkPending(request);
        return request;
    }
    private MaintenanceRequest checkOwner(MaintenanceRequest request, String email) {
        if (!request.getUser().getEmail().equals(email)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return request;
    }
    private void checkPending(MaintenanceRequest request) {
        if (request.getStatus() != RequestStatus.PENDING)
            throw new IllegalStateException("Only pending requests can be changed.");
    }
    private Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> new IllegalArgumentException("Select a valid category."));
    }
}
