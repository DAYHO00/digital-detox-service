# OFF LEAGUE

- Keep Android code in `mobile` and server code in `src`.
- Compute calendar boundaries in Asia/Seoul and store server session timestamps in UTC.
- Credit only a verified, completed session. Preserve the per-user active-session constraint and idempotent terminal writes.
- Require group membership for member lists and individual rankings. Respect the user's focus visibility choice.
- Keep Android app and window information on the device. Preserve access to phone calls and an immediate way to end restrictions.
- Report MySQL, Android device, and other checks that were unavailable.
