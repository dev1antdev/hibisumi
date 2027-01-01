# ADR 06 · Creating accounts

Agreed on 1 January 2027. Answers DEC.02.

The first account on a new server becomes its administrator. Everyone else joins with an invitation link. There is no open signup and no email.

The details below are a proposal. They become final when this file is merged.

- **The first account.** Anyone who opens a new server can create it, so create it before making the server public. Docker Compose opens the port to the same computer only.
- **Who can invite.** An administrator invites a person to the server. The owner of a shared space invites a person to that space. Both links let someone without an account create one.
- **The link.** It works once and expires after 7 days. The person who made it sends it themselves and can cancel it.
