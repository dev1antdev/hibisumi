# ADR 05 · Signing in

Agreed on 1 January 2027. Answers DEC.01.

People sign in with a name and a password. A password works on any home server. Passkeys need HTTPS, so they come later as an addition and not as a replacement.

The details below are a proposal. They become final when this file is merged.

- **Name.** One name per account, compared without regard to capital letters. No email address is asked for.
- **Password.** At least 12 characters, with no rules about symbols or digits. Only a hash is stored.
- **Session.** Kept in the database, so a restart does not sign anyone out. It ends after 30 days without use.
- **Getting back in.** The server cannot send email, so an administrator creates a link that works once and lets the person set a new password. An administrator who is locked out runs a command on the server that prints such a link.
