package app.identity;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
class Accounts implements UserDetailsService {

    record Account(UUID id, String name, boolean administrator) {}

    private final JdbcClient jdbc;
    private final PasswordEncoder passwords;
    private final TransactionTemplate transaction;

    Accounts(JdbcClient jdbc, PasswordEncoder passwords, TransactionTemplate transaction) {
        this.jdbc = jdbc;
        this.passwords = passwords;
        this.transaction = transaction;
    }

    boolean none() {
        return jdbc.sql("select not exists (select from identity_account)").query(Boolean.class).single();
    }

    Optional<Account> find(UUID id) {
        return jdbc.sql("select id, name, administrator from identity_account where id = ?")
                .param(id).query(Account.class).optional();
    }

    /** Creates the administrator of a new server. Returns nothing when the server already has an account. */
    Optional<Account> createFirst(String name, String password) {
        if (!none()) return Optional.empty();
        var hash = passwords.encode(password);
        return transaction.execute(status -> {
            // Two people may open a new server at the same moment. The second one waits here and then finds an account.
            jdbc.sql("lock table identity_account in share row exclusive mode").update();
            if (!none()) return Optional.empty();
            return jdbc.sql("""
                            insert into identity_account (name, password_hash, administrator) values (?, ?, true)
                            returning id, name, administrator""")
                    .params(name, hash).query(Account.class).optional();
        });
    }

    /** The session remembers only the account ID, so a changed name or role applies to the next request. */
    @Override
    public UserDetails loadUserByUsername(String name) {
        return jdbc.sql("select id, password_hash from identity_account where lower(name) = lower(?)")
                .param(name.strip())
                .query((row, number) -> User.withUsername(row.getString("id")).password(row.getString("password_hash")).build())
                .optional()
                .orElseThrow(() -> new UsernameNotFoundException("No such account"));
    }
}
