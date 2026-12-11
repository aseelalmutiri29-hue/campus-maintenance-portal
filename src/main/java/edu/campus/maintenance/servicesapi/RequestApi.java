package edu.campus.maintenance.servicesapi;

import edu.campus.maintenance.requests.*;
import edu.campus.maintenance.administration.MaintenanceDesk;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/requests")
public class RequestApi {
    private final StudentRequests student;
    private final MaintenanceDesk desk;
    private final RequestStore requests;
    public RequestApi(StudentRequests student, MaintenanceDesk desk, RequestStore requests) {
        this.student = student;
        this.desk = desk;
        this.requests = requests;
    }
    @GetMapping
    public List<RequestSummary> list(Authentication user) {
        List<MaintenanceRequest> list = isAdmin(user) ? desk.search("", null) : student.list(user.getName());
        return list.stream().map(RequestSummary::from).toList();
    }
    @GetMapping("/{id}")
    public RequestSummary detail(@PathVariable Long id, Authentication user) {
        MaintenanceRequest request = isAdmin(user) ? requests.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)) : student.findOwned(id, user.getName());
        return RequestSummary.from(request);
    }
    private boolean isAdmin(Authentication user) {
        return user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
