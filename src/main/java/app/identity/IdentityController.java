package app.identity;

import app.identity.Accounts.Account;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Signing in (POST /api/session) and out (DELETE /api/session) are set up in {@link SecurityConfig}. */
@RestController
@RequestMapping("/api")
class IdentityController {

    /** @param account the signed-in account, or null
     *  @param firstAccount true while the server has no accounts */
    record Session(Account account, boolean firstAccount) {}

    record NewAccount(
            @NotBlank(message = "Enter a name.")
            @Size(max = 50, message = "Use at most 50 characters.")
            String name,
            @NotNull(message = "Enter a password.")
            @Size(min = 12, message = "Use at least 12 characters.")
            @Size(max = 200, message = "Use at most 200 characters.")
            String password) {

        NewAccount {
            name = name == null ? null : name.strip();
        }

        @Override
        public String toString() {
            return "NewAccount[name=" + name + "]";
        }
    }

    private final Accounts accounts;

    IdentityController(Accounts accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/session")
    Session session(Principal principal) {
        var account = principal == null ? null : accounts.find(UUID.fromString(principal.getName())).orElse(null);
        return new Session(account, account == null && accounts.none());
    }

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    Account create(@Valid @RequestBody NewAccount request) {
        return accounts.createFirst(request.name(), request.password())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "A new account needs an invitation."));
    }
}
