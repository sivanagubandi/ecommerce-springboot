# Railway staging deployment

The verified Docker image is suitable for staging, not yet production. Do not enable public access until the outstanding framework and security review is complete.

1. Sign in at https://railway.com/ with GitHub. Check trial eligibility, actual credits and spending limits. Do not enable paid billing without approval.
2. Create a project, add a MySQL service named MySQL, and connect the GitHub repository as a separate application service. Select fix/stage-1-war-build for staging. Disable automatic deployments if you want manual control. Railway reads railway.toml and builds Dockerfile.
3. Set application service variables (reference syntax assumes service name MySQL):
   - DB_URL = jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?sslMode=REQUIRED
   - DB_USERNAME = ${{MySQL.MYSQLUSER}}
   - DB_PASSWORD = ${{MySQL.MYSQLPASSWORD}}
   - DB_POOL_MAX_SIZE = 3
   - DB_POOL_MIN_IDLE = 0
   - JAVA_TOOL_OPTIONS = -XX:MaxRAMPercentage=50.0
   - HIBERNATE_DDL_AUTO = update (fresh staging database only)
   - SERVER_FORWARD_HEADERS_STRATEGY = framework
   - SERVER_SERVLET_SESSION_COOKIE_SECURE = true
   - SERVER_SERVLET_SESSION_COOKIE_HTTP_ONLY = true
   - SERVER_SERVLET_SESSION_COOKIE_SAME_SITE = lax
   Railway supplies PORT. Verify database TLS support; for production use VERIFY_IDENTITY with a trusted CA and matching hostname. Do not expose the database TCP proxy. The template account may be root; provision a dedicated schema-scoped application user before public deployment and replace the username/password references accordingly.
4. Check build and deployment logs and /login health check. Keep the application private until security review is complete. For a controlled HTTPS demo after review, generate a domain in Networking and verify login, registration, admin authorization, product management, cart and logout. Use synthetic data only. No payment or order fulfillment exists.
5. Register a demo account and have a trusted database operator promote it to ROLE_ADMIN if necessary. Never import old default accounts. Add sample products through the admin UI.
6. Set a compute usage hard limit in the workspace; reaching it stops services. Monitor memory, storage and costs. The 512 MB free service cap may be insufficient; JVM tuning is a starting point, not a verified memory guarantee. Session carts disappear on restart. Back up the database before changes.

Rollback: use Railway deployment rollback, and restore database backup separately if schema changes require it. Do not assume application rollback reverses schema changes.

CI passed on the previous repair commit; Railway deployment, TLS, memory and browser flows are not yet verified. Spring Boot 2.6.4 is outdated and must be upgraded before public production use.
