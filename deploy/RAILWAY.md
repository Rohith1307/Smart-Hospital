# Railway Free interview demo

This setup serves the React site and Java API from one `MediCore` service, with MySQL in a second service. The Python Care Guide service is an optional third service. The frontend can later move to Netlify while the API and database remain on Railway.

Use **synthetic demonstration data only**. The Railway database is separate from the database on your computer. This setup does not copy local accounts or records.

Railway's Free plan has a monthly usage allowance and per-service limits. A new account first shows a one-time trial credit. After the trial, switch to the Free plan from Railway's Plans page and redeploy. Do not select Hobby if you want to avoid a paid plan. The full app stops if its Railway usage allowance runs out; the local copy on your computer is independent.

## 1. Create the project and database

1. In Railway, select **New Project → Empty Project**.
2. Add a **MySQL** database service and leave its public access disabled. Name it `MySQL` so the variable references below match.
3. Add a service from the GitHub repository `Rohith1307/Smart-Hospital`, branch `main`. Name this service `MediCore` and leave its root directory at the repository root (`/`). Railway should detect the root `Dockerfile`, which builds the frontend into the Java app.
4. In **MediCore → Settings → Networking**, generate a Railway domain and use target port `8080` if prompted.

## 2. Configure MediCore

In **MediCore → Variables**, add these values. Railway's `${{...}}` syntax creates references to the MySQL service; select the suggested variable in the editor if shown.

```text
DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=${{MySQL.MYSQLUSER}}
DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
JPA_DDL_AUTO=update
JWT_SECRET=<a fresh random string of at least 32 characters>
BOOTSTRAP_ADMIN_EMAIL=<your administrator email>
BOOTSTRAP_ADMIN_PASSWORD=<a unique password of at least 12 characters>
CORS_ALLOWED_ORIGINS=https://${{RAILWAY_PUBLIC_DOMAIN}}
AI_SERVICE_TIMEOUT=3
DB_POOL_MAX_SIZE=3
DB_POOL_MIN_IDLE=0
DB_POOL_IDLE_TIMEOUT_MS=30000
```

Enter your own values for the three angle-bracket placeholders. Keep passwords and keys in Railway Variables; do not send them in chat or commit them. `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` create the first admin only on a fresh database. Restarting does not reset that password.

Deploy the staged changes and check `https://<your-railway-domain>/api/triage/health`. Then open the site and test administrator sign-in and creation of a **test** patient account. Care Guide's suggested questions still work through the Java fallback while the Python service is absent.

## 3. Optional online AI

If usage permits, add a third service from the same GitHub repository. Name it `ai`, set its root directory to `/ai-service`, and leave it private. Railway should detect `ai-service/Dockerfile`. Add these variables to the `ai` service:

```text
GROQ_API_KEY=<a new Groq key>
GROQ_MODEL=openai/gpt-oss-20b
CARE_GUIDE_ONLINE_ENABLED=true
PORT=8000
```

In the `ai` service settings, set the HTTP healthcheck path to `/api/triage/health`. The service listens on port `8000`; setting `PORT=8000` also makes Railway check that port. For an occasional demo, enable Serverless so the AI container can sleep between visits.

Then add these variables to `MediCore` and redeploy it:

```text
AI_SERVICE_URL=http://${{ai.RAILWAY_PRIVATE_DOMAIN}}:8000
AI_SERVICE_TIMEOUT=15
```

Do not publish a domain for MySQL or `ai`. If `ai` is unavailable, the predefined Care Guide replies continue through the Java backend. If the entire Railway allowance is exhausted, the Java backend and MySQL stop too.

## 4. Later: move the frontend to Netlify

Build and publish the `frontend` directory on Netlify with publish directory `dist`. Set `VITE_API_BASE_URL` and `VITE_WS_URL` to `https://<your-railway-domain>` at build time. Add the Netlify site's HTTPS origin to the comma-separated `CORS_ALLOWED_ORIGINS` value on `MediCore`, then redeploy it. The Railway API and MySQL remain where they are.

Before an interview, open the public link, allow sleeping services to wake, and test sign-in, an appointment page, and Care Guide. Check Railway's usage page so the allowance has not run out.
