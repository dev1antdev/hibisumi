# ADR 04 · Time, files and PWA

Use local dates for birthdays and day entries. Store timed events as instants plus the original IANA zone and recurrence rules in wall time. Split durations at local midnight for daily reports. Test Europe/Warsaw clock changes and ambiguous times. Use a single logical session ID across days. Unknown start times count towards totals only.

Installable shell with manifest, icons, explicit update prompt and offline state. Initially cache versioned public assets only. Keep journal, financial responses, attachments and auth endpoints out of shared caches. When offline, show unsaved state, retain the current draft in the open page and allow explicit retry. No offline write queue in release one. Later evaluate per-user offline storage and conflict resolution. Store journal blocks in versioned JSON with migrations, stable attachment references and text export.
