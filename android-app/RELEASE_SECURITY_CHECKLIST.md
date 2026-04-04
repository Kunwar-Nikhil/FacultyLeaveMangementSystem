# FacultyMS Android Release Security Checklist

Use this checklist before every production release.

## 1. Backend and build configuration
- [ ] Set production `BASE_URL` in `app/build.gradle.kts` release config.
- [ ] Ensure release uses `https://` only.
- [ ] Confirm debug URL (`10.0.2.2`) is not used in release build.

## 2. SSL pinning
- [ ] Generate backend cert public key pin (SHA-256).
- [ ] Set `SSL_PINS` in release `build.gradle.kts` as comma-separated values:
  - Example: `"sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=,sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="`
- [ ] Verify app can call production API with pinning enabled.
- [ ] Verify app blocks traffic when cert pin does not match.

### Pin generation command (run for your backend host)
```bash
echo | openssl s_client -servername api.example.com -connect api.example.com:443 2>/dev/null \
  | openssl x509 -pubkey -noout \
  | openssl pkey -pubin -outform der \
  | openssl dgst -sha256 -binary \
  | openssl base64
```
Prefix output with `sha256/`.

## 3. Auth and role safety
- [ ] Verify admin role is only accepted from backend `isAdmin` response.
- [ ] Verify non-admin users cannot access admin approvals UI or APIs.
- [ ] Verify invalid/expired token forces logout and session clear.

## 4. Local data protection
- [ ] Confirm session/token stored in `EncryptedSharedPreferences`.
- [ ] Confirm `android:allowBackup="false"` and `android:fullBackupContent="false"` remain set.

## 5. Release hardening
- [ ] Build with `release` variant (`minifyEnabled=true`).
- [ ] Keep `HttpLoggingInterceptor` disabled in release.
- [ ] Run lint and address high-severity warnings.
- [ ] Sign APK/AAB with production keystore (securely stored).

## 6. Pre-release verification
- [ ] Test login, signup, apply leave, dashboard, approvals, profile photo update.
- [ ] Test no-network and server-error flows.
- [ ] Test role-based rendering for Faculty, HOD, Dean accounts.
- [ ] Test on at least one low-end and one recent Android device.
