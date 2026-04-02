# Production Deployment Checklist

This app already works locally. Use this guide when you want to host it live without disturbing your local setup.

## 1. Keep local and production separate

- Local development can continue using `application.properties`
- Production should run with the `prod` profile
- Production-only settings are in:
  - `src/main/resources/application-prod.properties`

## 2. Build the app

From the project folder:

```powershell
mvn clean package
```

The jar will be created under:

- `target/`

## 3. Prepare production environment variables

Use `production-env.example` as your reference.

Required values:

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `APP_ADMIN_USERNAME`
- `APP_ADMIN_PASSWORD_HASH`
- `APP_ADMIN_MFA_SECRET`

Recommended values:

- `APP_MAIL_NOTIFICATIONS_ENABLED`
- `APP_MAIL_NOTIFICATION_TO`
- `SPRING_MAIL_HOST`
- `SPRING_MAIL_PORT`
- `SPRING_MAIL_USERNAME`
- `SPRING_MAIL_PASSWORD`

## 4. Generate a fresh admin password hash

Use your existing helper tool:

```powershell
java -cp target\classes com.datashieldsec.datashieldsec.admin.AdminPasswordTool "YourNewStrongAdminPassword"
```

Copy the generated value into:

- `APP_ADMIN_PASSWORD_HASH`

## 5. Choose a fresh MFA secret

Set a new Base32 secret in:

- `APP_ADMIN_MFA_SECRET`

Do not reuse the local development secret in production.

## 6. Database expectations

Make sure the live MySQL database already exists:

- `datashieldsec_db`

Make sure your production DB user has access to that database.

Because production uses:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

the app will not auto-create missing schema on production startup.

## 7. First production database setup

Before the first live run, create the required tables in one of these ways:

1. Temporarily run with:
   - `SPRING_JPA_HIBERNATE_DDL_AUTO=update`
   for the first deployment only, then switch back to `validate`
2. Or generate/manage schema separately before startup

For this project, option 1 is the easiest first deployment path.

## 8. Run the app in production

Example:

```powershell
java -jar target\datashieldsec-0.0.1-SNAPSHOT.jar
```

Make sure the environment variables are already set before starting it.

## 9. Public vs admin URLs

Public website:

- `/`
- `/services`
- `/expertise`
- `/about`
- `/contact`

Admin:

- `/admin/login`
- `/admin/inquiries`

Do not place admin URLs in the public navigation.

## 10. Recommended live hosting checks

- HTTPS enabled
- Domain mapped correctly
- MySQL reachable from the app host
- Admin login works
- MFA works
- Contact form saves to DB
- Contact email notifications work if enabled
- CSV and Excel exports work
- Logs do not expose secrets

## 11. Recommended after go-live

- Rotate the current local/dev database password if it was ever committed
- Rotate the current local/dev MFA secret if it was ever committed
- Change the admin password again before launch
- Back up the production database regularly

## 12. Safe first deployment path

If you want the safest simple rollout, do this:

1. Host MySQL
2. Set production environment variables
3. First deploy with:
   - `SPRING_JPA_HIBERNATE_DDL_AUTO=update`
4. Confirm tables and app startup
5. Change it back to:
   - `SPRING_JPA_HIBERNATE_DDL_AUTO=validate`
6. Restart the app

This keeps future production startups safer while making the first deploy easier.
